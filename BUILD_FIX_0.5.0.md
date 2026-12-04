# Build Fix — elections_mod 0.5.0

This archive fixes the two compiler errors reported by GitHub Actions run #28 (commit 8d7a2e6):

1. `WorldCalendar.ensurePoliticalRoster` now converts Minecraft's `RandomSource` to a seeded `java.util.Random` by passing `player.getRandom().nextLong()`. This matches the existing `generatePoliticalRoster(..., Random)` method signature.
2. `CommonEvents.onPlayerLogin` now passes the player's saved portrait as the final argument to the `WorldSyncS2CPacket` compatibility constructor, matching the packet signature in `ModNetwork`.

The four Java test classes are included under their correct `src/test/java/dev/kusyaka/elections_mod/...` package paths.

Project version: `0.5.0` (the previous starting point was `0.1.0`).

The changes address the errors shown in Actions run #28. A new GitHub Actions run is still required to confirm the full Forge build.
