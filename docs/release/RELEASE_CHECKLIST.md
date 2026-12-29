# Release checklist: MineFantasy Reforged 1.21.1

Items marked **KuroNeko87** are the maintainer's actions; nothing is pushed, tagged or published automatically. The
1.20.1 checklist (release `1.20.1-1.0.0`) is in the 1.20.1 repository and in this repository's history.

## Repository (N0)
- [x] New repository `MineFantasyReforged-1.21.1`, history kept from the tag `v1.20.1-1.0.0`; repo-local KuroNeko87
      noreply identity.
- [ ] **KuroNeko87**: create the GitHub repository (Settings → Emails: "Keep my email addresses private" and "Block
      command line pushes that expose my email" stay enabled).
- [ ] Privacy audit of the tree and of every commit to be pushed: 0 findings.
- [ ] **KuroNeko87**: approve the push, then add the remote and push `main` (no tag yet).

## Documentation (N5)
- [x] README, PORTING (1.21.1 section), CONTRIBUTING, CHANGELOG, NOTICE, SECURITY, issue forms and `integration/` for
      1.21.1, including the new-world note (D-N1-05) and the 1.21.1 datapack formats (`docs/DATAPACKS.md`).
- [x] NeoForge requirement settled: `[21.1.206,)` (D-N5-01); `verifyReleaseJar` checks it against the bundled
      libraries' own floors.
- [x] Release notes drafted (`docs/release/RELEASE_NOTES.md`).

## Candidate 1.21.1-1.0.0-rc.1
- [ ] `mod_version=1.21.1-1.0.0-rc.1`; CHANGELOG section dated.
- [ ] Full verification run (`tools/verify/verify-mfr.ps1 -AcceptMinecraftEula -ExtraNeoForgeVersions 21.1.206,21.1.243,21.1.205`):
      offline checks, clean build, GameTests, servers, scripted client, integrations (V5-*, J-jei), Ponder (P-*),
      release artifacts built twice and byte-identical, and the NeoForge range (R-neoforge-*: 21.1.206 and 21.1.243
      start, 21.1.205 is refused).
- [ ] Production jar in a clean client instance (CS-install): new world, research book, a stone forge lit, its Ponder
      scene, rejoin; example datapack against the production jar (D-example).
- [ ] Release notes, known limitations, installation, integration and datapack documentation current.

## Final 1.21.1-1.0.0 (needs approval)
- [ ] `mod_version=1.21.1-1.0.0`.
- [ ] F-version: only version strings differ from the last candidate (`-CandidateJar`).
- [ ] `build/release` files archived in `verification/<run>/`: jar, sources jar, example datapack, SHA256SUMS,
      SHA512SUMS.
- [ ] Privacy audit of the repository: 0 findings.
- [ ] **KuroNeko87**: push `main`; tag `v1.21.1-1.0.0`; GitHub release with the jar, sources jar, example datapack, both
      checksum files and the release notes.
- [ ] Published jar downloaded again; SHA-256 equals the validated artifact (F-publish).
