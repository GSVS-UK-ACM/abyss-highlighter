# Current handover

Updated: 2026-12-11. Task: AHR-M5-001, DONE for release preparation and draft submission.

Version 1.0.1 is verified from public main, preserving its newer README, development reference, screenshots and icon. The startup fix and 12 tracking regressions match the previously accepted local implementation, allowing for checkout line endings. Both version declarations are updated.

Owner acceptance was completed on RuneLite 1.13.8. The release build, all 16 tests and package checks now pass against the current Plugin Hub target, 1.13.10. A fresh in-game test on 1.13.10 is not claimed. See the [release record](releases/1.0.1.md) for the source checkpoint, evidence, gaps and recovery path.

Delivery: source branch published, [source draft PR #2](https://github.com/GSVS-UK-ACM/abyss-highlighter/pull/2) and [Plugin Hub draft PR #22246](https://github.com/runelite/plugin-hub/pull/22246) open. The marker PR pins the immutable release commit. Its checks tab is the authority for current upstream packaging status. Neither PR is merged; users still receive the old release until upstream acceptance and rollout.

Next action: confirm packaging checks on the final pin and review the drafts with the owner. Do not merge either PR without further instruction. The original development working tree and unrelated Hub README edits are preserved.
