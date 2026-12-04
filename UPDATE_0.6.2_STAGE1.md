# Update 0.6.2 — Stage 1

## Included

- Time controller supports pause and x1, x2, x3, x4. The x5 option is removed from the UI and server packet validation. Existing saves with speed 5 are migrated to speed 4.
- The calendar date is frozen while a parliamentary election is active. The parliamentary vote countdown continues independently while the date is frozen.
- New Life resets the shared calendar to 01.01.2000, clears partial-day progress, resets time speed to x1, restores the parliament size to 180 seats, and recalculates the new character's first birthday from 2000.
- Presidential runoff early finish requires 58% support; first-round early finish remains 45%. If the round timer expires first, the current leader wins.

## Not yet included

The remaining 0.6.2 requests are split into later stages: election hub item and re-entry flow; presidential/parliamentary result summaries; PR/news items and notifications; party directory completeness and UI text fitting; ideology display labels; ethnicity-appropriate portraits and revised flags; Belarusian/Ukrainian name pools; religion-dependent party generation; multiplayer tab flags; and further realism in election simulation.

## Verification

Source edits were inspected and the archive contents are checked after packaging. A ForgeGradle build could not be run here because the Gradle 8.8 distribution is not cached and this environment cannot resolve services.gradle.org. Run `./gradlew build` in GitHub Actions with Java 17 to complete verification.
