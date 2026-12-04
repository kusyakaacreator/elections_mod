# Elections Mod 0.6.2 — Stage 4

## Added
- Added dedicated `News` and `Publicity` items to the mod registry and creative tab.
- Added a separate scrollable news journal with a persistent per-player notification toggle.
- Added chat alerts for new journal entries, capped at three alerts per in-game day.
- Expanded the saved news journal from 40 to 200 entries. News text wraps across as many lines as required.
- Added a dedicated publicity menu with 50 daily actions and 30 pre-election actions.
- Daily publicity is available before the 60-day election campaign window and has a 60-day cooldown.
- Pre-election publicity is available during the final 60 days before the election and has a 20-day cooldown (up to three uses in the window).
- Publicity outcomes can raise or lower approval; values are clamped to 0–100 and synced to the player's party rating.
- Publicity outcomes are added to the news journal.
- Removed the old twice-yearly random PR prompt and its random ±3 approval effect. The separate election-platform prompt remains.
- Removed the News tab from the Parties item; news are now opened with the News item.

## Validation
- Added unit tests for action counts and the positive/negative outcome ranges.
- JSON locale files and item model JSON files were parsed successfully.
- Full Gradle/Forge compilation could not be run in this environment because Gradle 8.8 is not cached and `services.gradle.org` is unreachable.
