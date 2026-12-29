# Testing results

Status: I1–I5 run by the user (see table); I8 audit checks are static (tools/audit_integration.py), not in-game. Since
R4 the integrations are verified by the release runs in `docs/TEST_MATRIX.md` (V5, J-jei, P-*); on 1.21.1 by the N4
checkpoint 20261229-022009 and the maintainer's test pack (last row).

Only results that were actually run go here, with who ran them, the mod versions and the date. The port is
developed in an environment that can compile but not launch Minecraft, so in-game results come from the user's
builds.

| Date | Milestone | Setup (mods + versions) | Client / server | What was checked | Result | Run by |
|---|---|---|---|---|---|---|
| 2026-12-02 | I1 | MFR + JEI 15.20.0.130 (dev), and MFR alone (dev_jei=false) | client (dev) | build, start, [compat] config sections written | passed | user |
| 2026-12-02 | I2 | MFR + JEI 15.20.0.130 (dev) | client (dev) | build; rack/box/crate and material recipes in JEI (after fix2) | passed | user |
| 2026-12-02 | I3 | MFR + JEI + Farmer's Delight 1.20.1-1.3.4 (dev) | client (dev) | build, start, progression option (cooking pot added in fix1), food tags (fix2) | passed | user |
| 2026-12-02 | I4 | MFR + JEI + FD + LSO 1.20.1-2.4.7 (dev) | client (dev) | start after `[0,)` version ranges | no further crash reported (user moved on to I5) | user |
| 2026-12-02 | I5 | MFR + JEI + FD + LSO + Better Combat 1.9.0 (dev) | client (dev) | build, two-handed pose, kills and weaponry skill gain | passed | user |
| 2026-12-29 | N4 (1.21.1) | release jar + JEI 19.76.1.484 + mezz_config 0.7.1, FD 1.21.1-1.3.4, LSO 1.21.1-2.4.7.2, Better Combat 2.4.0 (+ Player Animator 2.0.4, Cloth Config 15.0.166), each alone and all together; Create 6.0.10; then a test pack with Athena 4.0.6, KubeJS 2101.7.2, JEI | dedicated servers, scripted client, client | verification 20261229-022009 (V5-*, J-jei, P-*); framed glass blocks and panes join; KubeJS scripts load without errors | passed | user |
