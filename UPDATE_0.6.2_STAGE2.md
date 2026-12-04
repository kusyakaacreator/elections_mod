# Elections Mod 0.6.2 — Stage 2

## Included
- Added the `elections` item and its item model/texture.
- Added a bottom-sheet election selector with presidential/prime-ministerial, parliamentary, and municipal entries.
- The selector shows the next presidential election date and the current parliamentary status/date.
- Election participation and viewing actions are validated on the server.
- The parliamentary entry reopens an active election or the most recent saved results.
- The parliamentary screen no longer closes itself shortly after the results are finalized; the player closes it manually with Escape.
- Updated the network protocol version to 12 for the added packets.

## Not yet included
- Municipal election gameplay (mayor candidate selection, campaign, vote simulation, and results) is not implemented in this stage. The menu entry is present and informs the player that the system is planned for a later stage.

## Build verification
The Gradle wrapper could not download Gradle 8.8 in the build environment because `services.gradle.org` was unreachable. Source/resource consistency checks were performed, but a full Forge `compileJava`/`build` is not confirmed.
