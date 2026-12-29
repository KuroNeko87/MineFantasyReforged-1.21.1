# MineFantasy Reforged 1.21.1-1.0.0

The first release of the unofficial MineFantasy Reforged port on Minecraft 1.21.1 NeoForge. It continues the 1.20.1
Forge port (`1.20.1-1.0.0`) with the same gameplay, balance, configuration, integrations and datapack features. This
port is not made, endorsed or supported by TeamMFR.

**Start a new world.** Worlds from the 1.20.1 port are not supported: an old world may load, but MineFantasy's item
data (materials, heat, quality and similar) can be lost. Worlds from 1.12.2 can't be converted either.

## Installation
- Minecraft 1.21.1 and NeoForge 21.1.206 or newer, on Java 21. Built with NeoForge 21.1.269; the candidate run
  starts it on 21.1.206 and 21.1.243 and checks that 21.1.205 refuses it. 21.1.206 is the oldest build the bundled
  Ponder accepts.
- Put `minefantasyreforged-1.21.1-1.0.0.jar` into the `mods` folder of the client and of the server.
- No other mod is required. The optional integrations switch on when those mods are installed: JEI (with its
  library `mezz_config`), Farmer's Delight, Legendary Survival Overhaul, Better Combat and Athena. See the README.

## Files

| File | What it is |
|---|---|
| `minefantasyreforged-1.21.1-1.0.0.jar` | the mod, with Ponder and Flywheel inside |
| `minefantasyreforged-1.21.1-1.0.0-sources.jar` | its source code (GPL-3.0) |
| `minefantasyreforged-1.21.1-1.0.0-example-datapack.zip` | an example datapack. It is not active unless you install it (`docs/DATAPACKS.md`) |
| `SHA256SUMS`, `SHA512SUMS` | checksums of the files above |

The checksums are in `SHA256SUMS` and `SHA512SUMS`. SHA-256 of the jar: `a476e047f7ea19e0f7cea3bc206b8a57649d52bf846d04f695531ec54f50f2fe`.

The published jar was downloaded again and its SHA-256 matches. This release passed the full verification run
20261229-042529 (build, GameTests, dedicated servers, clients,
optional mods, JEI, Ponder, datapacks, reproducible artifacts) and differs from the verified candidate of run
20261229-033348 only in its version; the candidate also passed the NeoForge 21.1.206, 21.1.243 and 21.1.205 checks.

## Coming from 1.20.1
- **Worlds**: start a new world (above).
- **Datapacks** need the 1.21.1 formats: singular folders (`recipe`, `loot_table`, `advancement`, `tags/item`),
  `neoforge:conditions`, item stacks with `id` and `components`, and the `c:` common tags. MineFantasy's own data
  formats are otherwise unchanged. `tools/datapack/convert_to_1_21_1.py` in the source converts a 1.20.1 datapack and
  reports anything it can't convert with certainty; `docs/DATAPACKS.md` shows the changes with examples.
- **Configs** keep their files and settings (`config/minefantasyreforged-common.toml`, `-client.toml`).
- Two small visible changes, both from Minecraft 1.21 itself: vanilla arrows shot from MineFantasy bows take Power,
  Punch and Flame as in vanilla 1.21, and an item renamed in an anvil shows vanilla's rarity colour.

## Integrations
Tested with these versions (verification runs 20261229-022009 to 20261229-042529 and a test pack):

| Mod | Version | Support |
|---|---|---|
| JEI | 19.76.1.484 (with mezz_config) | 15 recipe categories, 998 recipes, as on 1.20.1 |
| Farmer's Delight | 1.21.1-1.3.4 | knives, food tags, optional progression enforcement (off by default) |
| Legendary Survival Overhaul | 1.21.1-2.4.7.2 | temperature, thirst and body-damage data |
| Better Combat | 2.4.0 | weapon animations and ranges; axe and scythe presets for MineFantasy's axes and scythes |
| Athena | 4.0.6 | connected framed glass, blocks and panes |
| KubeJS | 2101.7.2 | loads alongside; MineFantasy recipes are the same JSON as in datapacks |

## Bundled libraries
The jar carries two libraries as separate nested jars through NeoForge's Jar-in-Jar. They are unmodified and not
merged into MineFantasy's code. They show MineFantasy's 23 Ponder scenes (hold W over an item).

| Library | Bundled | Accepted when another mod brings its own | Licence |
|---|---|---|---|
| [Ponder](https://github.com/Creators-of-Create/Ponder) | 1.0.82+mc1.21.1 | `[1.0.82+mc1.21.1,)` | MIT, Copyright (c) 2022 The Create Team |
| [Flywheel](https://github.com/Engine-Room/Flywheel) | 1.0.6 | `[1.0.6,2.0)` | MIT, Copyright (c) 2021-2024 Jozufozu |

The licence texts are in the jar's `META-INF/licenses/` and in the repository's `licenses/`; see also `NOTICE.txt`.
With Create 6.0.10 installed, one Ponder and one Flywheel load and both mods' scenes work.

## Known limitations
The full list is in `integration/18_KNOWN_LIMITATIONS.md`. In short:
- Epic Fight is not supported. What happens if it is installed: `integration/06_EPIC_FIGHT_INTEGRATION.md`.
- Integrations with mods that are not on 1.21.1 (Thaumcraft, Astral Sorcery, ...) are not ported.
- Some 1.12.2 behaviour differs on purpose or by necessity: see `PORTING.md`.
- Untested: the CTM connected-texture data (Athena's is tested), custom MineFantasy recipes from KubeJS or
  CraftTweaker scripts (the recipe JSON they use is tested through datapacks), Legendary Survival Overhaul's values in
  play (they load, but are not tuned).
