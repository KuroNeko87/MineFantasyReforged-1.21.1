# Ponder integration

Status: **supported** (milestone RP closed 2026-12-28, D-RP-03). MineFantasy has a native integration, with Ponder
and its runtime dependency Flywheel bundled through Jar-in-Jar (D-R2-01, D-R2-07, D-RP-01): on 1.21.1 Ponder
1.0.82+mc1.21.1 and Flywheel 1.0.6 through NeoForge's Jar-in-Jar (1.20.1: Ponder 1.0.92, Forge). There
are 23 scenes (`15_PONDER_COVERAGE_MATRIX.md`). It was verified by the RP checkpoint run 20261228-010800 and the
maintainer's visual review, and on 1.21.1 by the N4 checkpoint 20261229-022009 (23 of 23 scenes, next to Create 6.0.10) (`docs/audits/RP_AUDIT.md`, `docs/audits/RP_VISUAL_REVIEW.md`).

Architecture (decided):
- Every player gets the scenes, without Create or any other mod. Create itself is never bundled or required.
- Ponder and Flywheel travel as separate nested jars (Jar-in-Jar), never merged into MineFantasy's classes. When
  Create or another mod brings its own copy, NeoForge loads one copy that every mod's range allows (not necessarily the
  newest; on 1.20.1 with Create 6.0.8 it kept Create's Flywheel 1.0.5, which works, RP-01).
- Registration through Ponder's own plugin mechanism from client setup; all Ponder code in the client-only package
  `compat.ponder`. Crafting, research, equipment, combat and progression never depend on Ponder.
- A build without the bundled libraries stays possible (`-Pbundle_ponder=false`).
- Licences: Ponder and Flywheel are MIT; their licence texts and notices ship with MineFantasy.

Details, the packaging plan and the scene plan: [`../docs/audits/PONDER_FEASIBILITY.md`](../docs/audits/PONDER_FEASIBILITY.md).
JEI explains what a recipe requires; Ponder will demonstrate how to perform the process.
