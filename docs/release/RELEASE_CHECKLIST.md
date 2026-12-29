# Release checklist: MineFantasy Reforged 1.21.1

Items marked **KuroNeko87** are the maintainer's actions; nothing is pushed, tagged or published automatically. The
1.20.1 checklist (release `1.20.1-1.0.0`) is in the 1.20.1 repository and in this repository's history.

## Repository (N0)
- [x] New repository `MineFantasyReforged-1.21.1`, history kept from the tag `v1.20.1-1.0.0`; repo-local KuroNeko87
      noreply identity.
- [x] **KuroNeko87**: create the GitHub repository (Settings → Emails: "Keep my email addresses private" and "Block
      command line pushes that expose my email" stay enabled).
- [x] Privacy audit of the tree and of every commit to be pushed: 0 findings (9 commits, all KuroNeko87 noreply; 5173
      files).
- [x] **KuroNeko87**: approve the push, then add the remote and push `main`.

## Documentation (N5)
- [x] README, PORTING (1.21.1 section), CONTRIBUTING, CHANGELOG, NOTICE, SECURITY, issue forms and `integration/` for
      1.21.1, including the new-world note (D-N1-05) and the 1.21.1 datapack formats (`docs/DATAPACKS.md`).
- [x] NeoForge requirement settled: `[21.1.206,)` (D-N5-01); `verifyReleaseJar` checks it against the bundled
      libraries' own floors.
- [x] Release notes drafted (`docs/release/RELEASE_NOTES.md`).

## Candidate (D-N5-03: the verified `1.21.1-1.0.0-dev` build of ccad44fb10; no separate rc build)
- [x] Full verification run 20261229-033348 (`-ExtraNeoForgeVersions 21.1.206,21.1.243,21.1.205`): offline checks,
      clean build, GameTests, servers (example datapack included, D-example), scripted client, integrations (V5-*,
      J-jei), Ponder (P-*), release artifacts built twice and byte-identical, NeoForge range (21.1.206 and 21.1.243
      start, 21.1.205 refused).
- [x] Client check (CS-install): the N4 test pack (new world, JEI, Ponder, Athena, KubeJS) with the same code; only
      documentation and the declared NeoForge range changed since, and the range is covered by R-neoforge-*.
- [x] Release notes, known limitations, installation, integration and datapack documentation current.

## Final 1.21.1-1.0.0 (needs approval)
- [x] `mod_version=1.21.1-1.0.0`; CHANGELOG section final.
- [x] F-version: only version strings differ from the candidate jar of run 20261229-033348 (run 20261229-042529,
      5157 entries).
- [x] `build/release` files archived in `verification/20261229-042529/`: jar, sources jar, example datapack, SHA256SUMS,
      SHA512SUMS (jar SHA-256 `a476e047…50f2fe`), and the full run passed on them.
- [x] Privacy audit of the repository: 0 findings.
- [x] **KuroNeko87**: push `main`; tag `v1.21.1-1.0.0`; GitHub release with the jar, sources jar, example datapack, both
      checksum files and the release notes.
- [x] Published jar downloaded again; SHA-256 equals the validated artifact (F-publish, 2026-12-29).
