#!/usr/bin/env python3
# This file is part of MineFantasy Reforged (1.21.1 port). Licensed under GNU GPLv3.
"""
Converts MineFantasy Reforged datapacks (and the data a modpack adds to MineFantasy) from Forge 1.20.1 to
NeoForge 1.21.1.

    python convert_to_1_21_1.py <pack folder or .zip> [-o <output folder>] [--report <file>] [--strict]

The input is never changed: the converted pack is written to a new folder (by default next to the input, named
"<input>-1.21.1"). Pass --in-place only to convert a folder you have a copy of.

What it converts:
  * folder names Minecraft 1.21 renamed (recipes -> recipe, loot_tables -> loot_table, advancements ->
    advancement, tags/items -> tags/item, tags/blocks -> tags/block, ...), Forge's biome modifier and global loot
    modifier folders (forge -> neoforge), and Forge's "forge" tag namespace (tags you add to and tags you use) to the
    common "c" namespace with its 1.21 names;
  * item stacks: {"item", "count", "nbt"} -> {"id", "count", "components"};
  * item NBT -> data components: MineFantasy's materials, quality, maker, explosive parts and crossbow parts, and
    vanilla damage, unbreakable, potion, name, lore, colour, enchantments, custom model data and repair cost;
    any other NBT is kept as minecraft:custom_data and reported;
  * ingredients: forge:partial_nbt / forge:nbt -> neoforge:components, forge:compound / difference / intersection
    -> their neoforge: types, forge tags -> c tags;
  * conditions: "conditions" -> "neoforge:conditions", forge:* condition types -> neoforge:*;
  * loot tables: set_nbt -> set_components (+ set_custom_data), copy_nbt -> copy_components / copy_custom_data,
    item predicates (match_tool) -> the 1.21 item predicate;
  * advancements: icons and item predicates;
  * biome modifiers (forge:add_features / add_spawns / ...) and global loot modifier conditions;
  * pack.mcmeta: pack_format 48 (Minecraft 1.21.1).

Anything it can't convert with certainty is converted as far as it safely can and listed in the report as WARN
(converted, check it) or UNSUPPORTED (left as it was; fix it by hand). Nothing is dropped silently.
"""

import argparse
import json
import os
import re
import shutil
import sys
import tempfile
import zipfile

PACK_FORMAT = 48

# --------------------------------------------------------------------------------------------- report


class Report:

    def __init__(self):
        self.entries = []   # (level, file, message)

    def add(self, level, file, message):
        self.entries.append((level, file, message))

    def info(self, file, message):
        self.add("INFO", file, message)

    def warn(self, file, message):
        self.add("WARN", file, message)

    def unsupported(self, file, message):
        self.add("UNSUPPORTED", file, message)

    def count(self, level):
        return sum(1 for e in self.entries if e[0] == level)

    def text(self, stats):
        lines = ["MineFantasy Reforged datapack conversion report (Forge 1.20.1 -> NeoForge 1.21.1)", ""]
        lines += ["%-24s %d" % (k, v) for k, v in stats.items()]
        lines.append("")
        for level in ("UNSUPPORTED", "WARN", "INFO"):
            items = [e for e in self.entries if e[0] == level]
            lines.append("== %s (%d)" % (level, len(items)))
            for _, file, message in sorted(items, key=lambda e: (e[1], e[2])):
                lines.append("%s: %s" % (file, message))
            lines.append("")
        return "\n".join(lines)


# --------------------------------------------------------------------------------------------- SNBT


class Typed:
    """An SNBT number with its suffix (b, s, l, f, d) or array type, kept so leftovers re-serialize unchanged"""

    def __init__(self, value, kind):
        self.value = value
        self.kind = kind


class SnbtError(ValueError):
    pass


def parse_snbt(text):
    pos = [0]
    s = text

    def ws():
        while pos[0] < len(s) and s[pos[0]] in " \t\r\n":
            pos[0] += 1

    def peek():
        ws()
        return s[pos[0]] if pos[0] < len(s) else ""

    def expect(ch):
        if peek() != ch:
            raise SnbtError("expected %r at %d in %s" % (ch, pos[0], text))
        pos[0] += 1

    def quoted():
        q = s[pos[0]]
        pos[0] += 1
        out = []
        while pos[0] < len(s):
            c = s[pos[0]]
            if c == "\\":
                out.append(s[pos[0] + 1])
                pos[0] += 2
                continue
            if c == q:
                pos[0] += 1
                return "".join(out)
            out.append(c)
            pos[0] += 1
        raise SnbtError("unterminated string in " + text)

    def bare():
        start = pos[0]
        while pos[0] < len(s) and (s[pos[0]].isalnum() or s[pos[0]] in "_-.+"):
            pos[0] += 1
        return s[start:pos[0]]

    def key():
        ws()
        if s[pos[0]] in "\"'":
            return quoted()
        return bare()

    def scalar(token):
        m = re.fullmatch(r"([-+]?(?:\d+\.?\d*|\.\d+)(?:e[-+]?\d+)?)([bslfdBSLFD]?)", token)
        if m:
            num, suffix = m.group(1), m.group(2).lower()
            if suffix in ("f", "d") or (not suffix and re.search(r"[.e]", num)):
                return Typed(float(num), suffix or "d")
            if suffix in ("b", "s", "l"):
                return Typed(int(num), suffix)
            return Typed(int(num), "i")
        if token == "true":
            return Typed(1, "b")
        if token == "false":
            return Typed(0, "b")
        return token

    def value():
        c = peek()
        if c == "{":
            pos[0] += 1
            out = {}
            if peek() == "}":
                pos[0] += 1
                return out
            while True:
                k = key()
                expect(":")
                out[k] = value()
                if peek() == ",":
                    pos[0] += 1
                    continue
                expect("}")
                return out
        if c == "[":
            pos[0] += 1
            ws()
            m = re.match(r"([BIL]);", s[pos[0]:])
            kind = None
            if m:
                kind = m.group(1)
                pos[0] += 2
            out = []
            if peek() == "]":
                pos[0] += 1
                return Typed(out, kind) if kind else out
            while True:
                out.append(value())
                if peek() == ",":
                    pos[0] += 1
                    continue
                expect("]")
                return Typed(out, kind) if kind else out
        if c in "\"'":
            return quoted()
        return scalar(bare())

    result = value()
    if peek():
        raise SnbtError("trailing text in " + text)
    return result


def to_snbt(v):
    if isinstance(v, dict):
        return "{" + ",".join("%s:%s" % (k if re.fullmatch(r"[A-Za-z0-9_.+-]+", k) else json.dumps(k), to_snbt(x))
                              for k, x in v.items()) + "}"
    if isinstance(v, list):
        return "[" + ",".join(to_snbt(x) for x in v) + "]"
    if isinstance(v, Typed):
        if isinstance(v.value, list):
            return "[%s;%s]" % (v.kind, ",".join(to_snbt(x) for x in v.value))
        if v.kind == "i":
            return str(v.value)
        return "%s%s" % (v.value, v.kind)
    return json.dumps(v)


def plain(v):
    """SNBT value -> JSON value"""
    if isinstance(v, dict):
        return {k: plain(x) for k, x in v.items()}
    if isinstance(v, list):
        return [plain(x) for x in v]
    if isinstance(v, Typed):
        return plain(v.value) if isinstance(v.value, list) else v.value
    return v


def as_bool(v):
    return bool(plain(v))


# --------------------------------------------------------------------------------------------- tags

# Forge 1.20.1 tag -> NeoForge 1.21.1 common tag, where the name changed. Any other forge:<path> becomes c:<path>.
FORGE_TAGS = {
    "leather": "leathers", "string": "strings", "stone": "stones", "cobblestone": "cobblestones",
    "glass": "glass_blocks", "glass_panes": "glass_panes", "sand": "sands", "gravel": "gravels",
    "netherrack": "netherracks", "obsidian": "obsidians", "end_stones": "end_stones", "sandstone": "sandstone_blocks",
    "feathers": "feathers", "gunpowder": "gunpowders", "bones": "bones", "slimeballs": "slime_balls",
    "eggs": "eggs", "ender_pearls": "ender_pearls", "heads": "heads", "mushrooms": "mushrooms",
    "chests": "chests", "chests/wooden": "chests/wooden", "barrels": "barrels", "barrels/wooden": "barrels/wooden",
    "fence_gates": "fence_gates", "fence_gates/wooden": "fence_gates/wooden", "fences": "fences",
    "fences/wooden": "fences/wooden", "shears": "tools/shear", "tools/shears": "tools/shear",
    "tools/knives": "tools/knife", "tools/swords": "tools/melee_weapon", "tools/bows": "tools/bow",
    "tools/crossbows": "tools/crossbow", "tools/tridents": "tools/spear", "tools/fishing_rods": "tools/fishing_rod",
    "tools/shields": "tools/shield", "crops/wheat": "crops/wheat", "seeds/wheat": "seeds/wheat",
    "rods/wooden": "rods/wooden", "rods/blaze": "rods/blaze", "buckets/water": "buckets/water",
    "bookshelves": "bookshelves", "dyes": "dyes", "enchanting_fuels": "enchanting_fuels",
    "dough": "foods/dough", "dough/wheat": "foods/dough/wheat", "fruits": "foods/fruit", "milk": "drinks/milk",
    "milk/milk": "drinks/milk", "cooked_meats": "foods/cooked_meat", "raw_meats": "foods/raw_meat",
    "cooked_meat": "foods/cooked_meat", "raw_meat": "foods/raw_meat",
    "vegetables": "foods/vegetable", "cooked_fishes": "foods/cooked_fish", "raw_fishes": "foods/raw_fish",
    "berries": "foods/berry", "bread": "foods/bread", "cookies": "foods/cookie",
}
# Mapped to the NeoForge 1.21 food and drink tags, but other mods' 1.21 versions may fill other tags: reported
REVIEW_FORGE_TAGS = {"dough", "dough/wheat", "fruits", "milk", "milk/milk", "flour", "flour/wheat"}
# Tags that exist in 1.20.1 Forge but whose 1.21 equivalent isn't certain: converted by the general rule and reported
UNCERTAIN_FORGE_TAGS = {"dough", "flour", "tools", "armors", "milk", "cooked_meats", "raw_meats", "vegetables",
                        "fruits", "salad_ingredients", "cabbage", "tomatoes", "onions", "rice", "pasta", "grain"}


def map_tag(tag, rep, file):
    """forge:<path> -> c:<path>; other namespaces unchanged"""
    hashed = tag.startswith("#")
    t = tag[1:] if hashed else tag
    if not t.startswith("forge:"):
        return tag
    path = t[len("forge:"):]
    new = "c:" + FORGE_TAGS.get(path, path)
    head = path.split("/")[0]
    if path in REVIEW_FORGE_TAGS or path not in FORGE_TAGS and (head in UNCERTAIN_FORGE_TAGS or path in UNCERTAIN_FORGE_TAGS):
        rep.warn(file, "tag #%s became #%s by the general rule; check that the mods you use fill that tag" % (t, new))
    return ("#" if hashed else "") + new


def map_tag_values(values, rep, file):
    out = []
    for v in values:
        if isinstance(v, str) and v.startswith("#"):
            out.append(map_tag(v, rep, file))
        elif isinstance(v, dict) and isinstance(v.get("id"), str) and v["id"].startswith("#"):
            v = dict(v)
            v["id"] = map_tag(v["id"], rep, file)
            out.append(v)
        else:
            out.append(v)
    return out


# --------------------------------------------------------------------------------------------- NBT -> components

MFR = "minefantasyreforged"


def nbt_to_components(nbt, rep, file, where):
    """(components, leftover NBT) for an item's 1.20.1 NBT compound"""
    comps = {}
    left = {}
    for key, value in nbt.items():
        if key == "mf_custom_materials" and isinstance(value, dict):
            mats = {}
            for slot in ("main_material", "haft_material"):
                if slot in value:
                    mats[slot] = plain(value[slot])
            extra = {k: v for k, v in value.items() if k not in ("main_material", "haft_material")}
            if extra:
                left["mf_custom_materials"] = extra
            comps[MFR + ":materials"] = mats
        elif key == "MFCraftQuality":
            comps[MFR + ":quality"] = float(plain(value))
        elif key == "MF_Inferior":
            comps[MFR + ":inferior"] = as_bool(value)
        elif key == "mfr_crafted_by_name":
            comps[MFR + ":crafted_by"] = plain(value)
        elif key in ("casing_type", "filling_type", "fuse_type", "powder_type", "stickyBomb"):
            parts = comps.setdefault(MFR + ":explosive", {})
            name = {"casing_type": "casing", "filling_type": "filling", "fuse_type": "fuse",
                    "powder_type": "powder", "stickyBomb": "sticky"}[key]
            parts[name] = as_bool(value) if name == "sticky" else plain(value)
        elif key == "MF_CrossbowParts" and isinstance(value, dict):
            comps[MFR + ":crossbow_parts"] = {k: plain(v) for k, v in value.items()}
        elif key == "Damage":
            comps["minecraft:damage"] = int(plain(value))
        elif key == "Unbreakable":
            if as_bool(value):
                comps["minecraft:unbreakable"] = {}
        elif key == "Potion":
            comps["minecraft:potion_contents"] = {"potion": plain(value)}
        elif key == "CustomModelData":
            comps["minecraft:custom_model_data"] = int(plain(value))
        elif key == "RepairCost":
            comps["minecraft:repair_cost"] = int(plain(value))
        elif key in ("Enchantments", "StoredEnchantments") and isinstance(value, list):
            levels = {}
            for e in value:
                e = plain(e)
                if isinstance(e, dict) and "id" in e:
                    levels[e["id"] if ":" in e["id"] else "minecraft:" + e["id"]] = int(e.get("lvl", 1))
            comps["minecraft:enchantments" if key == "Enchantments" else "minecraft:stored_enchantments"] = {"levels": levels}
        elif key == "display" and isinstance(value, dict):
            rest = {}
            for dk, dv in value.items():
                if dk == "Name":
                    comps["minecraft:custom_name"] = plain(dv)
                elif dk == "Lore" and isinstance(dv, list):
                    comps["minecraft:lore"] = [plain(x) for x in dv]
                elif dk == "color":
                    comps["minecraft:dyed_color"] = {"rgb": int(plain(dv))}
                else:
                    rest[dk] = dv
            if rest:
                left["display"] = rest
        else:
            left[key] = value
    if left:
        rep.warn(file, "%s: NBT %s has no 1.21 component; kept as minecraft:custom_data" % (where, to_snbt(left)))
    return comps, left


def nbt_value(raw):
    """NBT given as SNBT text or as a JSON object (both were allowed in 1.20.1)"""
    if isinstance(raw, str):
        return parse_snbt(raw)
    if isinstance(raw, dict):
        return raw
    raise SnbtError("NBT is neither text nor an object")


def convert_stack(obj, rep, file, where, id_key="item"):
    """{"item", "count", "nbt"} -> {"id", "count", "components"}; other keys are kept"""
    if isinstance(obj, str):
        return {"id": obj}
    if not isinstance(obj, dict) or id_key not in obj:
        return obj
    out = {}
    for k, v in obj.items():
        if k == id_key:
            out["id"] = v
        elif k == "nbt":
            try:
                comps, left = nbt_to_components(nbt_value(v), rep, file, where)
            except SnbtError as e:
                rep.unsupported(file, "%s: unreadable NBT (%s); left as it was" % (where, e))
                out["nbt"] = v
                continue
            if left:
                comps["minecraft:custom_data"] = to_snbt(left)
            if comps:
                out["components"] = comps
        else:
            out[k] = v
    return out


# --------------------------------------------------------------------------------------------- ingredients

INGREDIENT_TYPES = {"forge:compound": "neoforge:compound", "forge:difference": "neoforge:difference",
                    "forge:intersection": "neoforge:intersection"}


def convert_ingredient(ing, rep, file, where):
    if isinstance(ing, list):
        return [convert_ingredient(x, rep, file, where) for x in ing]
    if not isinstance(ing, dict):
        return ing
    t = ing.get("type")
    if t in ("forge:partial_nbt", "forge:nbt"):
        items = ing.get("items", ing.get("item"))
        try:
            comps, left = nbt_to_components(nbt_value(ing["nbt"]), rep, file, where)
        except (SnbtError, KeyError) as e:
            rep.unsupported(file, "%s: %s ingredient with unreadable NBT (%s); left as it was" % (where, t, e))
            return ing
        if left:
            rep.unsupported(file, "%s: %s ingredient NBT %s has no 1.21 component to match on; left as it was"
                            % (where, t, to_snbt(left)))
            return ing
        out = {"type": "neoforge:components", "items": items, "components": comps}
        if t == "forge:nbt":
            out["strict"] = True
        return out
    if t in INGREDIENT_TYPES:
        out = dict(ing)
        out["type"] = INGREDIENT_TYPES[t]
        for key in ("children", "base", "subtracted"):
            if key in out:
                out[key] = convert_ingredient(out[key], rep, file, where)
        return out
    if isinstance(t, str) and t.startswith("forge:"):
        rep.unsupported(file, "%s: ingredient type %s has no NeoForge 1.21 equivalent; left as it was" % (where, t))
        return ing
    out = dict(ing)
    if isinstance(out.get("tag"), str):
        out["tag"] = map_tag(out["tag"], rep, file)
    for key in ("ingredient", "base", "children"):
        if key in out and t:
            out[key] = convert_ingredient(out[key], rep, file, where)
    return out


# --------------------------------------------------------------------------------------------- conditions

CONDITION_TYPES = {"forge:mod_loaded", "forge:item_exists", "forge:tag_empty", "forge:not", "forge:and", "forge:or",
                   "forge:true", "forge:false"}


def convert_condition(c, rep, file):
    if not isinstance(c, dict):
        return c
    out = dict(c)
    t = out.get("type")
    if t in CONDITION_TYPES:
        out["type"] = "neoforge:" + t[len("forge:"):]
    elif isinstance(t, str) and t.startswith("forge:"):
        rep.unsupported(file, "condition type %s has no NeoForge 1.21 equivalent; left as it was" % t)
    if "value" in out:
        out["value"] = convert_condition(out["value"], rep, file)
    if "values" in out and isinstance(out["values"], list):
        out["values"] = [convert_condition(v, rep, file) for v in out["values"]]
    if out.get("type") == "neoforge:tag_empty" and isinstance(out.get("tag"), str):
        out["tag"] = map_tag(out["tag"], rep, file)
    return out


def is_condition_list(v):
    return isinstance(v, list) and v and all(isinstance(c, dict) and isinstance(c.get("type"), str) and "condition" not in c
                                             for c in v)


def convert_conditions_key(obj, rep, file):
    """Top-level "conditions" (or "forge:conditions") list of ICondition -> "neoforge:conditions" (key order kept)"""
    if not isinstance(obj, dict):
        return obj
    out = {}
    for k, v in obj.items():
        if k in ("conditions", "forge:conditions") and is_condition_list(v):
            out["neoforge:conditions"] = [convert_condition(c, rep, file) for c in v]
        else:
            out[k] = v
    return out


# --------------------------------------------------------------------------------------------- item predicates

def convert_item_predicate(p, rep, file, where):
    if not isinstance(p, dict):
        return p
    out = {}
    predicates = {}
    for k, v in p.items():
        if k == "tag":
            tag = map_tag("#" + v, rep, file)
            if "items" in p:
                rep.warn(file, "%s: item predicate had both items and tag; only the tag is kept" % where)
            out["items"] = tag
        elif k == "items":
            if "tag" not in p:
                out["items"] = v
        elif k in ("enchantments", "stored_enchantments"):
            predicates["minecraft:" + k] = [
                {("enchantments" if ek == "enchantment" else ek): ev for ek, ev in e.items()} for e in v]
        elif k == "potion":
            predicates["minecraft:potion_contents"] = v
        elif k == "nbt":
            try:
                comps, left = nbt_to_components(nbt_value(v), rep, file, where)
            except SnbtError as e:
                rep.unsupported(file, "%s: unreadable NBT in item predicate (%s); left as it was" % (where, e))
                out[k] = v
                continue
            if comps:
                out["components"] = comps
                rep.warn(file, "%s: item predicate NBT became an exact component match %s (1.20.1 matched NBT partly)"
                         % (where, json.dumps(comps)))
            if left:
                predicates["minecraft:custom_data"] = to_snbt(left)
        else:
            out[k] = v
    if predicates:
        out["predicates"] = predicates
    return out


# --------------------------------------------------------------------------------------------- recipes

COOKING = {"minecraft:smelting", "minecraft:blasting", "minecraft:smoking", "minecraft:campfire_cooking"}
INGREDIENT_KEYS = ("ingredient", "ingredients", "input", "inputs", "catalyst", "pot", "base", "addition", "template", "offhand")
STACK_KEYS = ("result", "burnt", "drop", "output")
KNOWN_MFR = {"anvil", "carpenter", "kitchen_bench", "special", "salvage", "transformation", "alloy", "quern", "roast",
             "tanner", "bloomery", "big_furnace", "blast_furnace", "timber", "syringe"}


def convert_recipe(r, rep, file):
    r = convert_conditions_key(r, rep, file)
    t = r.get("type", "")
    if t == "forge:conditional":
        rep.unsupported(file, "forge:conditional recipes were removed; split them into one file per recipe with "
                              "neoforge:conditions")
        return r
    out = {}
    for k, v in r.items():
        where = "%s %s" % (t, k)
        if k == "key" and isinstance(v, dict):
            out[k] = {kk: convert_ingredient(vv, rep, file, where) for kk, vv in v.items()}
        elif k in INGREDIENT_KEYS:
            out[k] = convert_ingredient(v, rep, file, where)
        elif k == "ratio" and isinstance(v, list):
            out[k] = [dict(e, ingredient=convert_ingredient(e.get("ingredient"), rep, file, where))
                      if isinstance(e, dict) and "ingredient" in e else e for e in v]
        elif k == "consumables" and isinstance(v, list):
            out[k] = [convert_ingredient(e, rep, file, where) for e in v]
        elif k == "outputs" and isinstance(v, list):
            out[k] = [convert_stack(e, rep, file, where) for e in v]
        elif k in STACK_KEYS:
            if t == MFR + ":transformation" and k == "result":
                out[k] = v   # a block id
            elif t in COOKING or t == "minecraft:stonecutting":
                stack = convert_stack(v, rep, file, where)
                if t == "minecraft:stonecutting" and "count" in r and isinstance(stack, dict):
                    stack["count"] = r["count"]
                out[k] = stack
            elif isinstance(v, (dict, str)):
                out[k] = convert_stack(v, rep, file, where) if isinstance(v, dict) else v
            else:
                out[k] = v
        elif k == "costs" and isinstance(v, list):
            out[k] = [convert_transformation_cost(c, rep, file, where) for c in v]
        elif k == "count" and t == "minecraft:stonecutting":
            continue
        else:
            out[k] = v
    if t.startswith(MFR + ":") and t[len(MFR) + 1:] not in KNOWN_MFR:
        rep.warn(file, "unknown MineFantasy recipe type %s: converted by the general rules" % t)
    elif not t.startswith(MFR + ":") and not t.startswith("minecraft:") and t:
        rep.info(file, "recipe type %s belongs to another mod: converted by the general rules; check it against "
                       "that mod's 1.21.1 format" % t)
    return out


def convert_transformation_cost(c, rep, file, where):
    if not isinstance(c, dict):
        return c
    out = dict(c)
    if "drop" in out:
        out["drop"] = convert_stack(out["drop"], rep, file, where)
    for k in ("ingredient", "item"):
        if k in out and isinstance(out[k], (dict, list)):
            out[k] = convert_ingredient(out[k], rep, file, where)
    return out


# --------------------------------------------------------------------------------------------- loot tables

# MineFantasy blocks whose items keep their material and contents: the block entity hands them over as components
MFR_COPY_SOURCES = {"material": ("mf_custom_materials.main_material", MFR + ":materials")}


def convert_copy_nbt(fn, rep, file):
    ops = fn.get("ops", [])
    source = fn.get("source")
    include = []
    mfr_ok = source == "block_entity" and file_namespace(file) == MFR
    custom_ops = []
    for op in ops:
        src, target = op.get("source"), op.get("target", "")
        if mfr_ok and src in MFR_COPY_SOURCES and target == MFR_COPY_SOURCES[src][0]:
            if MFR_COPY_SOURCES[src][1] not in include:
                include.append(MFR_COPY_SOURCES[src][1])
        elif mfr_ok and target.startswith("BlockEntityTag."):
            if "minecraft:block_entity_data" not in include:
                include.append("minecraft:block_entity_data")
        elif target.startswith("BlockEntityTag."):
            rep.unsupported(file, "copy_nbt into %s: 1.21 keeps block entity data in the minecraft:block_entity_data "
                                  "component, which the block entity has to provide (copy_components); left as it was" % target)
            return [fn]
        else:
            custom_ops.append(op)
    out = []
    if include:
        out.append({"function": "minecraft:copy_components", "source": "block_entity", "include": include})
    if custom_ops:
        rep.warn(file, "copy_nbt became copy_custom_data: the copied NBT now sits in minecraft:custom_data")
        f = {k: v for k, v in fn.items() if k not in ("function", "ops")}
        f["function"] = "minecraft:copy_custom_data"
        f["ops"] = custom_ops
        out.append(f)
    return out


def convert_loot_function(fn, rep, file):
    if not isinstance(fn, dict):
        return [fn]
    f = fn.get("function", "")
    fn = dict(fn)
    if "conditions" in fn:
        fn["conditions"] = [convert_loot_condition(c, rep, file) for c in fn["conditions"]]
    if f in ("minecraft:set_nbt", "set_nbt"):
        try:
            comps, left = nbt_to_components(nbt_value(fn["tag"]), rep, file, "set_nbt")
        except (SnbtError, KeyError) as e:
            rep.unsupported(file, "set_nbt with unreadable NBT (%s); left as it was" % e)
            return [fn]
        rest = {k: v for k, v in fn.items() if k not in ("function", "tag")}
        out = []
        if comps:
            out.append(dict(rest, function="minecraft:set_components", components=comps))
        if left:
            out.append(dict(rest, function="minecraft:set_custom_data", tag=to_snbt(left)))
        return out
    if f in ("minecraft:copy_nbt", "copy_nbt"):
        return convert_copy_nbt(fn, rep, file)
    return [fn]


def convert_loot_condition(c, rep, file):
    if not isinstance(c, dict):
        return c
    c = dict(c)
    cond = c.get("condition")
    if cond == "forge:loot_table_id":
        c["condition"] = "neoforge:loot_table_id"
    elif cond == "forge:can_tool_perform_action":
        c["condition"] = "neoforge:can_item_perform_ability"
        if "action" in c:
            c["ability"] = c.pop("action")
    elif isinstance(cond, str) and cond.startswith("forge:"):
        rep.unsupported(file, "loot condition %s has no NeoForge 1.21 equivalent; left as it was" % cond)
    if cond in ("minecraft:match_tool", "match_tool") and "predicate" in c:
        c["predicate"] = convert_item_predicate(c["predicate"], rep, file, "match_tool")
    if "term" in c:
        c["term"] = convert_loot_condition(c["term"], rep, file)
    if "terms" in c:
        c["terms"] = [convert_loot_condition(x, rep, file) for x in c["terms"]]
    return c


def convert_loot_entry(e, rep, file):
    if not isinstance(e, dict):
        return e
    e = dict(e)
    if "functions" in e:
        e["functions"] = [x for fn in e["functions"] for x in convert_loot_function(fn, rep, file)]
    if "conditions" in e:
        e["conditions"] = [convert_loot_condition(c, rep, file) for c in e["conditions"]]
    if "children" in e:
        e["children"] = [convert_loot_entry(x, rep, file) for x in e["children"]]
    if e.get("type") in ("minecraft:tag", "tag") and isinstance(e.get("name"), str):
        e["name"] = map_tag(e["name"], rep, file)
    return e


def convert_loot_table(t, rep, file):
    t = dict(t)
    for key in ("functions",):
        if key in t:
            t[key] = [x for fn in t[key] for x in convert_loot_function(fn, rep, file)]
    pools = []
    for pool in t.get("pools", []):
        pool = dict(pool)
        pool["entries"] = [convert_loot_entry(e, rep, file) for e in pool.get("entries", [])]
        if "functions" in pool:
            pool["functions"] = [x for fn in pool["functions"] for x in convert_loot_function(fn, rep, file)]
        if "conditions" in pool:
            pool["conditions"] = [convert_loot_condition(c, rep, file) for c in pool["conditions"]]
        pools.append(pool)
    if "pools" in t:
        t["pools"] = pools
    return t


# --------------------------------------------------------------------------------------------- advancements

def convert_advancement(a, rep, file):
    a = convert_conditions_key(a, rep, file)
    a = dict(a)
    display = a.get("display")
    if isinstance(display, dict) and isinstance(display.get("icon"), dict):
        display = dict(display)
        display["icon"] = convert_stack(display["icon"], rep, file, "icon")
        a["display"] = display
    criteria = a.get("criteria")
    if isinstance(criteria, dict):
        new = {}
        for name, crit in criteria.items():
            crit = dict(crit)
            cond = crit.get("conditions")
            if isinstance(cond, dict):
                crit["conditions"] = convert_criterion_conditions(cond, rep, file, name)
            new[name] = crit
        a["criteria"] = new
    return a


def convert_criterion_conditions(cond, rep, file, name):
    out = {}
    for k, v in cond.items():
        where = "criterion %s %s" % (name, k)
        if k == "items" and isinstance(v, list):
            out[k] = [convert_item_predicate(p, rep, file, where) for p in v]
        elif k in ("item", "tool") and isinstance(v, dict):
            out[k] = convert_item_predicate(v, rep, file, where)
        elif k in ("player", "entity", "killer", "victim") and isinstance(v, dict):
            out[k] = convert_entity_predicate(v, rep, file, where)
        else:
            out[k] = v
    return out


def convert_entity_predicate(p, rep, file, where):
    p = dict(p)
    if isinstance(p.get("type"), str) and p["type"].startswith("#"):
        p["type"] = map_tag(p["type"], rep, file)
    eq = p.get("equipment")
    if isinstance(eq, dict):
        p["equipment"] = {slot: convert_item_predicate(ip, rep, file, where) for slot, ip in eq.items()}
    return p


# --------------------------------------------------------------------------------------------- other data

BIOME_MODIFIERS = {"forge:add_features": "neoforge:add_features", "forge:remove_features": "neoforge:remove_features",
                   "forge:add_spawns": "neoforge:add_spawns", "forge:remove_spawns": "neoforge:remove_spawns",
                   "forge:none": "neoforge:none"}


def convert_biome_modifier(m, rep, file):
    m = dict(m)
    t = m.get("type")
    if t in BIOME_MODIFIERS:
        m["type"] = BIOME_MODIFIERS[t]
    elif isinstance(t, str) and t.startswith("forge:"):
        rep.unsupported(file, "biome modifier type %s has no NeoForge 1.21 equivalent; left as it was" % t)
    if isinstance(m.get("biomes"), str):
        m["biomes"] = map_tag(m["biomes"], rep, file)
    return m


def convert_loot_modifier(m, rep, file):
    m = dict(m)
    if isinstance(m.get("conditions"), list):
        m["conditions"] = [convert_loot_condition(c, rep, file) for c in m["conditions"]]
    return m


# MineFantasy data maps: where they keep item stacks and ingredients
MFR_DATA_STACKS = {"random_drops": ("drop",)}
MFR_DATA_INGREDIENTS = {"forge_fuels": ("ingredient",), "heatables": ("ingredient",), "carbon": ("ingredient",),
                        "blast_fuels": ("ingredient",)}
MFR_DATA_TAG_LISTS = {"crafter_tools": ("items",), "damage_ratios": ("items",)}


def convert_mfr_data(kind, d, rep, file):
    d = convert_conditions_key(d, rep, file)
    if not isinstance(d, dict):
        return d
    d = dict(d)
    for k in MFR_DATA_STACKS.get(kind, ()):
        if k in d:
            d[k] = convert_stack(d[k], rep, file, kind + " " + k)
    for k in MFR_DATA_INGREDIENTS.get(kind, ()):
        if k in d:
            d[k] = convert_ingredient(d[k], rep, file, kind + " " + k)
    for k in MFR_DATA_TAG_LISTS.get(kind, ()):
        if isinstance(d.get(k), list):
            d[k] = map_tag_values(d[k], rep, file)
    if kind == "random_drops" and isinstance(d.get("block"), str):
        d["block"] = map_tag(d["block"], rep, file)
    if kind == "materials":
        d = convert_materials(d, rep, file)
    if kind not in MFR_DATA_STACKS and kind not in MFR_DATA_INGREDIENTS and kind not in MFR_DATA_TAG_LISTS \
            and kind not in ("materials", "armour_weights", "food_stats"):
        rep.info(file, "MineFantasy data map %s: only conditions converted" % kind)
    return d


def convert_materials(d, rep, file):
    out = {}
    for k, v in d.items():
        if isinstance(v, list):
            entries = []
            for e in v:
                e = convert_conditions_key(e, rep, file)
                if isinstance(e, dict) and "materialIngredient" in e:
                    e = dict(e, materialIngredient=convert_ingredient(e["materialIngredient"], rep, file, "material"))
                entries.append(e)
            out[k] = entries
        else:
            out[k] = v
    return out


def convert_knowledge(d, rep, file):
    """MineFantasy research book entries: icons and smelting pages hold item stacks"""
    if not isinstance(d, dict):
        return d
    d = dict(d)
    entries = []
    for e in d.get("entries", []):
        e = dict(e)
        if isinstance(e.get("icon"), dict):
            e["icon"] = convert_stack(e["icon"], rep, file, "icon")
        pages = []
        for p in e.get("pages", []):
            if isinstance(p, dict):
                p = dict(p)
                for k in ("input", "output"):
                    if isinstance(p.get(k), dict):
                        p[k] = convert_stack(p[k], rep, file, "page " + k)
            pages.append(p)
        if "pages" in e:
            e["pages"] = pages
        entries.append(e)
    if "entries" in d:
        d["entries"] = entries
    return d


# --------------------------------------------------------------------------------------------- renamed ids

# Vanilla items and blocks renamed between 1.20.1 and 1.21.1
RENAMED_IDS = {"minecraft:grass": "minecraft:short_grass", "minecraft:scute": "minecraft:turtle_scute"}


def rename_ids(v, rep, file):
    if isinstance(v, str):
        bare = v[1:] if v.startswith("#") else v
        if bare in RENAMED_IDS and not v.startswith("#"):
            rep.info(file, "%s renamed to %s" % (v, RENAMED_IDS[bare]))
            return RENAMED_IDS[bare]
        return v
    if isinstance(v, list):
        return [rename_ids(x, rep, file) for x in v]
    if isinstance(v, dict):
        return {k: rename_ids(x, rep, file) for k, x in v.items()}
    return v


# --------------------------------------------------------------------------------------------- worldgen

# Int and float providers lost their "value" wrapper in 1.20.5: {"type": "minecraft:uniform", "value": {"min_inclusive":
# 1, ...}} -> {"type": "minecraft:uniform", "min_inclusive": 1, ...}
WRAPPED_PROVIDERS = {"minecraft:uniform", "minecraft:biased_to_bottom", "minecraft:clamped", "minecraft:clamped_normal",
                     "minecraft:weighted_list", "minecraft:trapezoid"}


def convert_worldgen(v):
    if isinstance(v, list):
        return [convert_worldgen(x) for x in v]
    if not isinstance(v, dict):
        return v
    if v.get("type") in WRAPPED_PROVIDERS and isinstance(v.get("value"), dict) and len(v) == 2:
        inner = {k: convert_worldgen(x) for k, x in v["value"].items()}
        return dict({"type": v["type"]}, **inner)
    return {k: convert_worldgen(x) for k, x in v.items()}


# --------------------------------------------------------------------------------------------- paths

DATA_FOLDERS = {"recipes": "recipe", "loot_tables": "loot_table", "advancements": "advancement",
                "structures": "structure", "predicates": "predicate", "item_modifiers": "item_modifier",
                "functions": "function"}
TAG_FOLDERS = {"items": "item", "blocks": "block", "entity_types": "entity_type", "fluids": "fluid",
               "game_events": "game_event", "functions": "function"}


def file_namespace(rel):
    parts = rel.replace("\\", "/").split("/")
    return parts[1] if len(parts) > 1 and parts[0] in ("data", "assets") else ""


def new_path(rel, rep):
    """New relative path, and the kind of JSON in it"""
    p = rel.replace("\\", "/").split("/")
    if len(p) < 3 or p[0] != "data":
        if len(p) >= 4 and p[0] == "assets" and p[2] == "knowledge":
            return rel, "knowledge"
        if len(p) >= 4 and p[0] == "assets" and p[2] == "materials":
            return rel, "mfr:materials"
        return rel, None
    ns, folder = p[1], p[2]
    rest = p[3:]
    if ns == "forge" and folder == "loot_modifiers":
        return "/".join(["data", "neoforge", "loot_modifiers"] + rest), "glm_list"
    if folder == "forge" and rest and rest[0] in ("biome_modifier", "structure_modifier"):
        return "/".join(["data", ns, "neoforge"] + rest), "biome_modifier"
    if folder == "tags" and rest:
        kind = TAG_FOLDERS.get(rest[0], rest[0])
        tail = rest[1:]
        if ns == "forge":
            name = "/".join(tail)
            if name.endswith(".json"):
                name = name[:-5]
            mapped = map_tag("forge:" + name, rep, rel)[len("c:"):]
            return "/".join(["data", "c", "tags", kind, mapped + ".json"]), "tag"
        return "/".join(["data", ns, "tags", kind] + tail), "tag"
    if folder in DATA_FOLDERS:
        kind = {"recipes": "recipe", "loot_tables": "loot_table", "advancements": "advancement"}.get(folder)
        return "/".join(["data", ns, DATA_FOLDERS[folder]] + rest), kind
    if folder in ("recipe", "loot_table", "advancement"):
        return rel, folder
    if folder == "loot_modifiers":
        return rel, "loot_modifier"
    if folder == MFR and rest:
        return rel, "mfr:" + rest[0]
    if folder in ("worldgen", "dimension", "dimension_type"):
        return rel, "worldgen"
    return rel, None


def convert_json(kind, data, rep, rel):
    if kind == "recipe":
        return convert_recipe(data, rep, rel)
    if kind == "loot_table":
        return convert_loot_table(data, rep, rel)
    if kind == "advancement":
        return convert_advancement(data, rep, rel)
    if kind == "tag":
        if isinstance(data, dict) and isinstance(data.get("values"), list):
            data = dict(data, values=map_tag_values(data["values"], rep, rel))
        return data
    if kind == "biome_modifier":
        return convert_biome_modifier(data, rep, rel)
    if kind == "loot_modifier":
        return convert_loot_modifier(data, rep, rel)
    if kind == "knowledge":
        return convert_knowledge(data, rep, rel)
    if kind == "worldgen":
        return convert_worldgen(data)
    if kind and kind.startswith("mfr:"):
        return convert_mfr_data(kind[4:], data, rep, rel)
    return data


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")


def convert_tree(src, dst, rep):
    stats = {"files": 0, "json converted": 0, "json unchanged": 0, "moved": 0, "copied": 0}
    written = {}
    for root, _, files in os.walk(src):
        for name in sorted(files):
            full = os.path.join(root, name)
            rel = os.path.relpath(full, src).replace("\\", "/")
            stats["files"] += 1
            if rel == "pack.mcmeta":
                with open(full, encoding="utf-8") as f:
                    meta = json.load(f)
                meta.setdefault("pack", {})
                old = meta["pack"].get("pack_format")
                meta["pack"]["pack_format"] = PACK_FORMAT
                meta["pack"].pop("forge:data_pack_format", None)
                meta["pack"].pop("forge:resource_pack_format", None)
                write_json(os.path.join(dst, rel), meta)
                rep.info(rel, "pack_format %s -> %d" % (old, PACK_FORMAT))
                continue
            target, kind = new_path(rel, rep)
            if target != rel:
                stats["moved"] += 1
            out = os.path.join(dst, target)
            if name.endswith(".json") and kind:
                try:
                    with open(full, encoding="utf-8") as f:
                        data = json.load(f)
                except ValueError as e:
                    rep.unsupported(rel, "not valid JSON (%s); copied as it was" % e)
                    os.makedirs(os.path.dirname(out), exist_ok=True)
                    shutil.copyfile(full, out)
                    continue
                new = convert_json(kind, data, rep, rel)
                if rel.startswith("data/"):
                    new = rename_ids(new, rep, rel)
                if target in written and kind == "tag":
                    # two forge tags mapped onto one c tag: merge their values
                    with open(out, encoding="utf-8") as f:
                        prev = json.load(f)
                    vals = prev.get("values", []) + [v for v in new.get("values", []) if v not in prev.get("values", [])]
                    new = dict(prev, values=vals, replace=prev.get("replace", False) or new.get("replace", False))
                    rep.warn(rel, "merged into %s with %s" % (target, written[target]))
                elif target in written:
                    rep.unsupported(rel, "maps onto %s, already written from %s; this file was not written"
                                    % (target, written[target]))
                    continue
                written[target] = rel
                stats["json converted" if new != data or target != rel else "json unchanged"] += 1
                write_json(out, new)
            else:
                os.makedirs(os.path.dirname(out), exist_ok=True)
                shutil.copyfile(full, out)
                stats["copied"] += 1
                if name.endswith(".json") and rel.startswith("data/") and "/legendarysurvivaloverhaul/" in rel:
                    rep.info(rel, "integration data for Legendary Survival Overhaul: copied; check it against that mod")
    return stats


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__.split("\n\n")[1].strip(),
                                 formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("input", help="datapack folder or .zip (or a folder holding data/ and assets/)")
    ap.add_argument("-o", "--output", help="output folder (default: <input>-1.21.1)")
    ap.add_argument("--in-place", action="store_true", help="convert the input folder itself (keep a copy!)")
    ap.add_argument("--report", help="report file (default: <output>/conversion-report.txt)")
    ap.add_argument("--strict", action="store_true", help="exit with status 2 if anything is UNSUPPORTED")
    args = ap.parse_args(argv)

    src = os.path.abspath(args.input)
    tmp = None
    if src.lower().endswith(".zip"):
        tmp = tempfile.mkdtemp(prefix="mfr-convert-")
        with zipfile.ZipFile(src) as z:
            z.extractall(tmp)
        entries = os.listdir(tmp)
        src_tree = os.path.join(tmp, entries[0]) if len(entries) == 1 and os.path.isdir(os.path.join(tmp, entries[0])) \
            and not os.path.exists(os.path.join(tmp, "pack.mcmeta")) else tmp
    else:
        src_tree = src
    if not os.path.isdir(src_tree):
        ap.error("no such folder: " + src)
    if args.in_place:
        if tmp:
            ap.error("--in-place needs a folder, not a zip")
        dst = tempfile.mkdtemp(prefix="mfr-convert-out-")
    else:
        base = src[:-4] if src.lower().endswith(".zip") else src.rstrip("/\\")
        dst = os.path.abspath(args.output or base + "-1.21.1")
        if os.path.exists(dst) and os.listdir(dst):
            ap.error("output folder is not empty: " + dst)
    rep = Report()
    stats = convert_tree(src_tree, dst, rep)
    if args.in_place:
        shutil.rmtree(src_tree)
        shutil.copytree(dst, src_tree)
        shutil.rmtree(dst)
        dst = src_tree
    stats["WARN"] = rep.count("WARN")
    stats["UNSUPPORTED"] = rep.count("UNSUPPORTED")
    report = args.report or os.path.join(dst, "conversion-report.txt")
    with open(report, "w", encoding="utf-8", newline="\n") as f:
        f.write(rep.text(stats))
    if tmp:
        shutil.rmtree(tmp, ignore_errors=True)
    print("Converted %s -> %s" % (args.input, dst))
    for k, v in stats.items():
        print("  %-16s %d" % (k, v))
    print("Report: " + report)
    return 2 if args.strict and stats["UNSUPPORTED"] else 0


if __name__ == "__main__":
    sys.exit(main())
