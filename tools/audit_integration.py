#!/usr/bin/env python3
"""I8: repeatable integration audit. Run from the project root after tools/convert_assets.py:

    python3 tools/audit_integration.py

Checks what can be checked without Minecraft: compat isolation, optional dependencies, no bundled mods, and that the
generated integration data covers every item it should. Prints one line per check and exits 1 if any fails.
In-game behaviour is not covered: see integration/17_TESTING_RESULTS.md."""
import glob
import json
import os
import re
import sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
JAVA = os.path.join(ROOT, "src", "main", "java")
RES = os.path.join(ROOT, "src", "main", "resources")
DATA = os.path.join(RES, "data", "minefantasyreforged")
FOREIGN = r"^import (?:static )?(mezz\.jei|vectorwing|sfiomn|net\.bettercombat|yesman|com\.simibubi|net\.createmod)\."
COMPAT_PKG = {"mezz.jei": "jei", "vectorwing": "farmersdelight", "sfiomn": "lso", "net.bettercombat": "bettercombat",
              "yesman": "epicfight", "com.simibubi": "ponder", "net.createmod": "ponder"}
failed = 0


def check(name, problems):
    global failed
    if problems:
        failed += 1
        print(f"FAIL {name}")
        for p in problems[:20]:
            print(f"     {p}")
    else:
        print(f"ok   {name}")


def java_files():
    for path in glob.glob(os.path.join(JAVA, "**", "*.java"), recursive=True):
        yield os.path.relpath(path, JAVA).replace(os.sep, "/"), open(path, encoding="utf-8").read()


# 1. Only minefantasy/mfr/compat/<mod>/ imports that mod's classes
problems = []
for rel, src in java_files():
    for m in re.finditer(FOREIGN, src, re.M):
        if f"minefantasy/mfr/compat/{COMPAT_PKG[m.group(1)]}/" not in rel:
            problems.append(f"{rel} imports {m.group(1)}")
check("foreign classes only inside compat/<mod>", problems)

# 2. Nothing outside compat/jei touches compat/jei (JEI loads the plugin itself)
check("compat/jei is reached only through JEI", [rel for rel, src in java_files()
                                                if "compat.jei" in src and not rel.startswith("minefantasy/mfr/compat/jei/")])

# 3. Every dependency except NeoForge and Minecraft is optional; Ponder and Flywheel are required exactly when they
#    are bundled (the ${ponder_type} switch of build.gradle), never hard-coded
toml = open(os.path.join(RES, "META-INF", "neoforge.mods.toml"), encoding="utf-8").read()
deps = re.findall(r'modId="([^"]+)"\s*\n\s*type="([^"]+)"', toml)
problems = [f"{mod} type={typ}" for mod, typ in deps
            if mod not in ("neoforge", "minecraft", "ponder", "flywheel") and typ != "optional"]
problems += [f"{mod} type={typ} (expected ${{ponder_type}})" for mod, typ in deps
             if mod in ("ponder", "flywheel") and typ != "${ponder_type}"]
problems += [f"no {mod} dependency" for mod in ("ponder", "flywheel") if mod not in dict(deps)]
check("neoforge.mods.toml dependencies (optional, Ponder/Flywheel follow the bundle switch)", problems)

# 4. Nothing is bundled into the jar except Ponder and Flywheel through Jar-in-Jar (D-R2-07): no shading, no other mod
gradle = open(os.path.join(ROOT, "build.gradle"), encoding="utf-8").read()
bundle_lines = [line.strip() for line in gradle.splitlines() if re.search(r"^\s*(jarJar|shadow|implementation|api)\b", line)]
allowed = ("jarJar(ponderModule)", "jarJar(flywheelModule)")
# Ponder on the development classpath (compile + dev client); classpath only, never jar contents (verifyReleaseJar)
dev_classpath = ('implementation("${ponderModule}:${ponder_version}")',)
check("no bundled mods besides Ponder and Flywheel (Jar-in-Jar only)",
      [line for line in bundle_lines if not line.startswith(allowed + dev_classpath)]
      + [f"missing: {a}" for a in allowed if not any(line.startswith(a) for line in bundle_lines)]
      + (["shadow plugin in build.gradle"] if re.search(r"shadow", gradle, re.I) else []))

# 5. Better Combat file for every MineFantasy weapon
items = open(os.path.join(JAVA, "minefantasy", "mfr", "init", "MFRItems.java"), encoding="utf-8").read()
weapons = re.findall(r'weapon\("([a-z_]+)", WeaponType', items)
check(f"Better Combat attributes for all {len(weapons)} weapons",
      [w for w in weapons if not os.path.isfile(os.path.join(DATA, "weapon_attributes", w + ".json"))])
# ... and for the axes and scythes Better Combat's id fallback gave its axe and scythe on 1.20.1: on 1.21.1 that fallback
# only sees an item's stored attribute component, which MineFantasy's digging tools leave empty (D-N4-02)
tools = re.findall(r'digTool\("([a-z_]+)", DigTool\.(AXE|SCYTHE)\b', items)
preset_problems = []
for tool, kind in tools:
    path = os.path.join(DATA, "weapon_attributes", tool + ".json")
    want = "bettercombat:" + kind.lower()
    if not os.path.isfile(path):
        preset_problems.append(f"{tool}: no file")
    elif json.load(open(path, encoding="utf-8")).get("parent") != want:
        preset_problems.append(f"{tool}: parent is not {want}")
check(f"Better Combat axe/scythe presets for all {len(tools)} digging axes and scythes", preset_problems)

# 6. LSO insulation for every armour piece
lang = json.load(open(os.path.join(RES, "assets", "minefantasyreforged", "lang", "en_us.json"), encoding="utf-8"))
armour = sorted(k.split(".", 2)[2] for k in lang if k.startswith("item.minefantasyreforged.") and k.count(".") == 2
                and re.search(r"_(helmet|chestplate|leggings|boots)$", k))
lso_items = os.path.join(DATA, "legendarysurvivaloverhaul", "temperature", "items")
check(f"LSO insulation for all {len(armour)} armour pieces",
      [a for a in armour if not os.path.isfile(os.path.join(lso_items, a + ".json"))])

# 7. Integration recipes carry their mod condition, so they vanish without the mod
problems = []
for path in glob.glob(os.path.join(DATA, "recipe", "compat", "*", "*.json")):
    mod = os.path.basename(os.path.dirname(path))
    conds = json.dumps(json.load(open(path, encoding="utf-8")).get("neoforge:conditions", []))
    if '"neoforge:mod_loaded"' not in conds or f'"{mod}"' not in conds:
        problems.append(os.path.relpath(path, DATA))
check("compat recipes conditioned on their mod", problems)

# 8. No MineFantasy recipe outputs another mod's item outside recipe/compat
problems = []
for path in glob.glob(os.path.join(DATA, "recipe", "**", "*.json"), recursive=True):
    if os.sep + "compat" + os.sep in path:
        continue
    text = open(path, encoding="utf-8").read()
    for ns in ("farmersdelight", "legendarysurvivaloverhaul", "bettercombat", "epicfight", "create"):
        if f'"{ns}:' in text:
            problems.append(f"{os.path.relpath(path, DATA)} names {ns}")
check("other mods' items only in recipe/compat", problems)

# 9. Tags never require another mod's items (a missing required entry breaks the whole tag)
problems = []
for path in glob.glob(os.path.join(RES, "data", "*", "tags", "**", "*.json"), recursive=True):
    for v in json.load(open(path, encoding="utf-8")).get("values", []):
        ident = v if isinstance(v, str) else v.get("id", "")
        required = True if isinstance(v, str) else v.get("required", True)
        ns = ident.lstrip("#").split(":")[0]
        if required and ns not in ("minecraft", "minefantasyreforged", "forge") and not ident.startswith("#"):
            problems.append(f"{os.path.relpath(path, RES)}: {ident}")
check("tags don't require other mods' items", problems)

sys.exit(1 if failed else 0)
