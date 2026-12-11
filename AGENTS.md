# Project working notes

- Read `docs/HANDOVER.md`, then the relevant backlog and release record before continuing.
- Task prefix: `AHR`. Keep issued IDs stable and preserve unrelated work.
- Rift tracking is seeded once on the client thread at startup, then maintained by object events. Do not scan from the render loop.
- Preserve set deduplication, scene cleanup and shutdown cache cleanup. Obsolete queued startup scans must not restore tracking.
- Use the checked-in Gradle wrapper and keep Java 11 bytecode compatibility. Tracking changes require the regression tests.
- Use an approved repository-specific GSVS Linux runner for compatible CI when configured. Keep workstation checks, upstream Plugin Hub checks and owner live acceptance distinct.
- Keep private logs, credentials, machine paths and generated build output out of Git.
- The owner authorized publication of the 1.0.1 source and preparation of its Plugin Hub PR. Do not infer permission to merge PRs or publish unrelated changes.
