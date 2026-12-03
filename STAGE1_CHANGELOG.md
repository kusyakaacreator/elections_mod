# elections_mod — Stage 1

This stage concentrates on the existing election, PR-decision, and calendar foundations.

## Included

- A player who entered the election as a candidate is blocked from casting a voter ballot in that election and its runoff. Candidate participation is saved with world election data, and the client UI now receives the same blocked-voter state.
- PR prompts now select one of 50 proposals on the server. The proposal ID is sent to the client and validated when accepted, preventing a client from accepting a different proposal than the one shown.
- PR offers have explicit **Accept** and **Decline** actions. Declining does not change the rating.
- At most one PR offer is queued at a time. The prompt is marked as sent before dispatch and is reopened after reconnect if it was left unresolved.
- Time controls now include pause and x1–x5. x1 advances one calendar day per real minute; x5 advances five calendar days per real minute. Pausing also freezes the election invitation countdown and active election timer.
- Existing world data remains readable: older speed values are retained, and missing speed data defaults to x1.
- Added the 50 PR ideas and related UI messages in Russian, English, and French.

## Verification status

- Localization JSON parses successfully; all three shipped languages contain all 50 PR ideas and the required buttons/messages.
- The existing `VoteMathTest` passes.
- Full Forge/Gradle compilation could not be run in this environment because Gradle 8.8 is not cached and `services.gradle.org` is unreachable. The source was checked for Java syntax diagnostics, but API/type compilation still needs a local Forge build.
