# MineFantasy Reforged: 1.21.1 NeoForge port plan

Status: N5 closed: `1.21.1-1.0.0` published (tag `v1.21.1-1.0.0`, D-N5-04), 2026-12-29. Further work: the
modernization backlog, and save compatibility across 1.21.1 updates (D-N1-05). Maintainer: KuroNeko87.

## Baseline
The published 1.20.1 port, tag `v1.20.1-1.0.0`
(https://github.com/KuroNeko87/MineFantasyReforged-1.20.1/releases/tag/v1.20.1-1.0.0), is the authoritative baseline.
Its behaviour, tests, datapack formats, integrations, Ponder scenes, documentation and release tooling carry over. The
1.12.2 parity audit is not repeated. A behaviour difference from 1.20.1-1.0.0 needs a reason recorded in the
decision log; "1.12.2 did it differently" alone is not one.

The 1.20.1 repository stays as released and receives only fixes for significant production defects (D-R9-01).

## Targets
The versions of the maintainer's 1.21.1 test pack, so the port is tested against what it will run with:

| Component | Version |
|---|---|
| Minecraft / NeoForge | 1.21.1 / 21.1.269 (requirement `[21.1.206,)`, D-N5-01) |
| Java | 21 |
| Build | NeoForge ModDevGradle (replaces ForgeGradle), Gradle 8.x as ModDevGradle requires |
| JEI | 19.76.1.484 |
| Farmer's Delight | 1.21.1-1.3.4 |
| Legendary Survival Overhaul | 1.21.1-2.4.7.2 (confirmed in the target modpack) |
| Better Combat | 2.4.0 (with Player Animation Lib 2.0.4, Cloth Config 15.0.166) |
| Ponder / Flywheel | bundled as in 1.20.1; versions compatible with Create 6.0.10 |
| Coexistence | Create 6.0.10 (one Ponder and one Flywheel at runtime) |
| Connected textures | Athena 4.0.6, Fusion 1.3.20 (the shipped data gets its first real test) |
| Scripting | KubeJS 2101.7.2 (recipe JSON through datapacks, as in 1.20.1) |

The Legendary Survival Overhaul target is 2.4.7.2, the version in the maintainer's target modpack (D-N1-02). N4
checks MineFantasy's shipped LSO data against that version.

## Milestones
Each ends with a checkpoint run; tests run only at checkpoints (targeted checks in between).

- **N0 setup.** New repository `MineFantasyReforged-1.21.1`, history kept from the 1.20.1 tag; repo-local
  KuroNeko87 identity. Nothing is pushed before N1 builds.
- **N1 toolchain and compile.**
  - ModDevGradle and Java 21; Jar-in-Jar for Ponder and Flywheel; release tasks (`releaseArtifacts`,
    `verifyReleaseJar`, licence headers, reproducible jars) moved over.
  - Code: registries and `ResourceLocation` factories; item NBT moves to data components; networking moves to
    payloads; capabilities and data attachments; recipes move to recipe inputs; events and loot changes.
  - The mod compiles and starts on a dedicated server.
- **N2 data and assets.** The 1.21 folder renames (`recipe`, `loot_table`, `advancement`, `tags/item`, `tags/block`,
  …) and format changes, done by a script; the example datapack, `docs/DATAPACKS.md` and the preflight checks
  updated with it.
- **N3 tests.** The 84 GameTests, the verification harness and `verify-mfr.ps1` (NeoForge server install, Java 21)
  ported. They are the regression baseline: every test that passed on 1.20.1 must pass, or its change is
  decided.
- **N4 integrations.** JEI, Farmer's Delight, Legendary Survival Overhaul, Better Combat and the 23 Ponder scenes on
  their 1.21.1 versions, with V5 and J-jei; Athena/Fusion and KubeJS checked in the maintainer's test pack.
- **N5 release.** Documentation for 1.21.1, then a candidate, one consolidated verification run, the public
  audit, and the release `1.21.1-1.0.0` after the maintainer's authorization.
  Documentation includes: README, PORTING, CONTRIBUTING and `integration/` for 1.21.1 (Better Combat 2.x fallback,
  D-N4-02; connected textures, D-N4-01), and the new-world note for players coming from 1.20.1 (D-N1-05).

## Rules carried over
The approval gates (D-R1-16), the privacy and attribution rules, the release scope freeze before a release
(D-R8-04), and "a test failure is classified before production code changes".
