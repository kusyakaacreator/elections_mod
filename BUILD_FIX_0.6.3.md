# Elections Mod 0.6.3 — build fix

This package fixes the four compiler errors shown in GitHub Actions run #53.

## Java compile fixes

- `client/ClientEvents.java`: pass `Component#getString()` to `Font#plainSubstrByWidth`, which accepts a `String` in Minecraft 1.20.1.
- `client/ElectionScreen.java`: render candidate portraits through `GuiGraphics#blit` and `PortraitTextures.location`, matching the project's existing portrait rendering pattern.
- The obsolete `VotingBoothBlock` and `ModBlocks` sources are not included. They were removed rather than restoring a legacy voting booth or adding an obsolete calendar API.

## Important when updating GitHub

Do not only upload the ZIP over the existing repository. GitHub's web upload does not delete old files automatically. Replace the repository working tree with this package, or manually delete all obsolete leftovers before running Actions.

At minimum, remove these stale source files if they still exist:

- `src/main/java/dev/kusyaka/elections_mod/block/VotingBoothBlock.java`
- `src/main/java/dev/kusyaka/elections_mod/registry/ModBlocks.java`
- root-level legacy copies `VotingBoothBlock.java` and `ModBlocks.java`

Also remove old ballot/booth models, blockstates, textures and loot-table files, plus all four old Alex/Steve portrait textures (head and full-body) if they remain in the repository. None of these are part of this package.

## Validation status

- Corrected Java source calls were checked against the project's existing rendering APIs.
- The package contains no references or files for the obsolete voting booth/ballot or Alex/Steve portrait assets under `src/main`.
- Full Forge compilation still needs to run in GitHub Actions. The local environment cannot download Gradle 8.8 because `services.gradle.org` is unreachable, so this package is not claimed as a confirmed successful Forge build.
