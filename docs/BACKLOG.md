# Backlog

## AHR-M4-001: Populate tracking when enabled in a loaded Abyss

DONE. Implementation and owner live acceptance passed on RuneLite 1.13.8 on 2026-11-30. The accepted source is carried into AHR-M5-001 without further behavior changes. Evidence: [1.0.1 release record](releases/1.0.1.md).

## AHR-M5-001: Publish the 1.0.1 bug fix for Plugin Hub review

DONE for source preparation, verification, publication and draft submission. Base: public `main` at `f4514f2bd4f5773d6c96f2d3e0fdce0bd9deb098`. Branch: `fix/AHR-M5-001-loaded-abyss-1.0.1`. Neither PR is merged and the live Plugin Hub update is not released.

Scope: preserve the newer public docs and artwork, carry the accepted startup fix and tests, set both version fields to 1.0.1, verify the current Plugin Hub API target, publish a source branch and prepare a draft Plugin Hub PR pinned to its immutable commit.

Acceptance: passing build and regressions, unchanged public docs/assets, reviewed package and diff, published source identity, correct single-file Plugin Hub marker change, draft PR checked. Merge and live distribution are separate states.

Verification and recovery: [release record](releases/1.0.1.md).

Reviews: [source draft #2](https://github.com/GSVS-UK-ACM/abyss-highlighter/pull/2), [Plugin Hub draft #22246](https://github.com/runelite/plugin-hub/pull/22246). The Plugin Hub PR checks tab owns the current upstream packaging result. Confirm checks on the final pinned commit before advancing review.
