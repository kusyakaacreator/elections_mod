# elections_mod — Stage 6: portrait integration and localization pass

## Included

- Imported all 52 PNG portrait files from the supplied `skins.zip` into `assets/elections_mod/textures/gui/portraits/`.
- Normalized every portrait to a 210×210 RGBA PNG, preserving its aspect ratio and centering it on a transparent square so all GUI texture calls use consistent UV dimensions.
- Added `PortraitData`, which selects eligible portraits by gender and the available age groups (30–40 / 50–70), and uses the provided country-specific portraits where the pack supplies them: USA, Russia, and English-speaking countries.
- Added a portrait selector to character creation. Changing nation, gender, or age revalidates the current choice; the randomize action also selects a portrait. The server validates the selected portrait against the character's nation/gender/age pool before saving it.
- Added portrait IDs to player profiles, AI leaders, party leader/deputy/successor records, election candidates, parliamentary results, and the client sync packets. The network protocol version is now 10.
- Added a save migration that supplies valid portraits to older player profiles, AI leaders, parties, and saved candidates which do not yet have a portrait or have an ineligible ID.
- Replaced placeholder faces with the saved portrait in the character creator, election candidate list, parliament election screen, political directory, and player HUD.
- Added a portrait localization label to all seven locale files and completed the remaining German, Spanish, Italian, and Polish legacy UI/news/PR strings. Identical spellings retained are international terms and proper country names.
- Added `PortraitDataTest` and wired it into Gradle `check`.

## Verification

- `PoliticalDataTest` passed (37 nation entries, gender-specific name pools, and 50 party-name endings).
- `PortraitDataTest` passed (gender/country/age eligibility and fallback cases).
- `VoteMathTest` passed.
- `ParliamentMathTest` passed.
- All 52 portrait PNGs were verified and confirmed as 210×210 RGBA resources; every portrait identifier used by `PortraitData` has a matching file.
- All seven locale JSON files parse successfully and contain the same 386 keys.
- A full Forge build and in-game smoke test are still pending. This environment cannot download the configured Gradle 8.8 distribution from `services.gradle.org`, so the mod JAR has not been compiled or verified in Minecraft here.


## Release version

This source package is version `0.5.0`; the version sequence began at `0.1.0`.
