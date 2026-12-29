# Material compatibility matrix

Status: completed in I8 (2026-12-02), from the generated tags

## Metals and ores (common tags)

These are how other mods see MineFantasy's materials. Iron, gold and copper are vanilla's own items; MineFantasy's
`bar` (one item, material in its data) can't be in a per-metal tag, so it converts 1:1 to and from ingots instead.

| Metal | `c:ingots/` | `c:storage_blocks/` | `c:ores/` | `c:raw_materials/` |
|---|---|---|---|---|
| adamantium | `adamantium_ingot` | `adamantium_block` | — | — |
| black_steel | `black_steel_ingot` | `black_steel_block` | — | — |
| blue_steel | `blue_steel_ingot` | `blue_steel_block` | — | — |
| bronze | `bronze_ingot` | `bronze_block` | — | — |
| coal | — | — | `coal_rich_ore` | — |
| composite_alloy | `composite_alloy_ingot` | — | — | — |
| encrusted | `encrusted_ingot` | — | — | — |
| ender | `ender_ingot` | `enderforge_block` | — | — |
| ignotumite | `ignotumite_ingot` | `ignotumite_block` | — | — |
| mithium | `mithium_ingot` | `mithium_block` | — | — |
| mithril | `mithril_ingot` | `mithril_block` | — | — |
| obsidian | `obsidian_ingot` | — | — | — |
| pig_iron | `pig_iron_ingot` | `pig_iron_block` | — | — |
| red_steel | `red_steel_ingot` | `red_steel_block` | — | — |
| saltpeter | — | — | `nitre_ore` | — |
| silver | `silver_ingot` | `silver_block` | `silver_ore` | `raw_silver` |
| steel | `steel_ingot` | `steel_block` | — | — |
| sulfur | — | — | `sulfur_ore` | — |
| tin | `tin_ingot` | `tin_block` | `tin_ore` | `raw_tin` |
| tungsten | `tungsten_ingot` | — | `tungsten_ore` | `raw_tungsten` |

Also: `c:ores` holds the six above plus borax, clay, kaolinite and mythic ore (no per-type tag: no common name).
`c:dusts/` coal (coal_dust), salt, saltpeter (nitre), sulfur; `c:gems/diamond_shards`; `c:coal_coke`.

Other integrations: LSO, Better Combat and JEI read no material tags.

## Metallurgy 4: Reforged (M9)

MineFantasy materials for Metallurgy's 33 tool metals, loaded only when a mod with id `metallurgy` is installed
(`assets/minefantasyreforged/materials/metallurgy/metal_types.json`; stats from the 1.12.2 MineFantasy file by
thepigemperor2). Any ingot in the metal's `c:ingots/` tag works at the anvil (ingot to bar, then heated and worked
like any MineFantasy metal); the anvil's craft tier gates the stronger ones. Metals both mods have (tin, bronze,
steel, silver, mithril, black steel) stay MineFantasy's own materials, which already take any ingot in the tag, so
Metallurgy's ingots work for those too. Metallurgy's non-tool metals (zinc, manganese, osmium, lutetium, alduorite,
infuscolium, lemurite, meutoite, rubracium) get no material, as in 1.12.2.

| Metal | Tier | Craft tier | Melting point | Ingredient |
|---|---|---|---|---|
| brass | 1 | 1 | 1800 | `#c:ingots/brass` |
| electrum | 2 | 2 | 1100 | `#c:ingots/electrum` |
| ignatius | 2 | 2 | 2500 | `#c:ingots/ignatius` |
| prometheum | 2 | 2 | 1000 | `#c:ingots/prometheum` |
| shadow_iron | 2 | 2 | 2000 | `#c:ingots/shadow_iron` |
| angmallen | 3 | 3 | 1200 | `#c:ingots/angmallen` |
| deep_iron | 3 | 3 | 1200 | `#c:ingots/deep_iron` |
| hepatizon | 3 | 3 | 1800 | `#c:ingots/hepatizon` |
| oureclase | 3 | 3 | 1400 | `#c:ingots/oureclase` |
| platinum | 3 | 3 | 1500 | `#c:ingots/platinum` |
| shadow_steel | 3 | 3 | 1800 | `#c:ingots/shadow_steel` |
| ceruclase | 4 | 4 | 1300 | `#c:ingots/ceruclase` |
| damascus_steel | 4 | 4 | 1800 | `#c:ingots/damascus_steel` |
| desichalkos | 4 | 4 | 2500 | `#c:ingots/desichalkos` |
| krik | 4 | 4 | 1750 | `#c:ingots/krik` |
| midasium | 4 | 4 | 2100 | `#c:ingots/midasium` |
| vyroxeres | 4 | 4 | 1200 | `#c:ingots/vyroxeres` |
| amordrine | 5 | 5 | 1500 | `#c:ingots/amordrine` |
| astral_silver | 5 | 5 | 2200 | `#c:ingots/astral_silver` |
| carmot | 5 | 5 | 1500 | `#c:ingots/carmot` |
| haderoth | 5 | 5 | 1400 | `#c:ingots/haderoth` |
| inolashite | 5 | 5 | 1700 | `#c:ingots/inolashite` |
| kalendrite | 5 | 5 | 2200 | `#c:ingots/kalendrite` |
| quicksilver | 5 | 5 | 1800 | `#c:ingots/quicksilver` |
| celenegil | 6 | 6 | 1600 | `#c:ingots/celenegil` |
| orichalcum | 6 | 6 | 1600 | `#c:ingots/orichalcum` |
| vulcanite | 6 | 6 | 3000 | `#c:ingots/vulcanite` |
| adamantine | 7 | 7 | 2300 | `#c:ingots/adamantine` |
| atlarus | 7 | 7 | 1200 | `#c:ingots/atlarus` |
| eximite | 7 | 7 | 3000 | `#c:ingots/eximite` |
| sanguinite | 7 | 7 | 2500 | `#c:ingots/sanguinite` |
| etherium | 8 | 8 | 1600 | `#c:ingots/etherium` |
| tartarite | 8 | 8 | 3000 | `#c:ingots/tartarite` |

## Farmer's Delight (I3)

| MineFantasy item | Shared tag | FD uses it in | Notes |
|---|---|---|---|
| bar (iron), bar (gold) | via 1:1 crafting to `minecraft:iron_ingot` / `gold_ingot` | all FD iron/gold recipes | existing MineFantasy behaviour |
| tin, bronze, steel, ... ingots | `c:ingots/<metal>` | nothing in FD | existing |
| horse_raw, wolf_raw, generic_meat_uncooked | `c:raw_meat` | dog food | added I3 |
| dough | `c:dough`, `c:dough/wheat` | raw pasta, dumplings | added I3 |
| berries, berries_juicy | `c:berries`, `c:fruits` | 3 FD recipes; Delight add-ons | added I3-fix2 |
| jug_milk | `c:milk` | FD milk recipes (jug returned) | added I3-fix2 |
| flour | `c:flour`, `c:flour/wheat` | (other mods) | added I3-fix2 |
| salt | `c:salt`, `c:dusts/salt` | (other mods) | added I3-fix2 |
| cheese_slice | `c:cheese` | (Delight add-ons) | added I3-fix2 |
| breadroll | `c:bread` | sandwiches, burgers | added I3-fix2 |
| knives (4) | `c:tools/knives`, `farmersdelight:tools/knives` | cutting board, straw, slicing | added I3 |
