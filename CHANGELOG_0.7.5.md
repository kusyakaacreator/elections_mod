# Elections Mod 0.7.5

## Nation-selection tabs
- Kept the region-tab column on the left side of the nation picker.
- The picker now exposes All, Europe, Asia, Africa, Middle East, Caribbean, Central America, South America, North America, Oceania and Autonomies (only when an autonomy is selectable).
- Each region tab filters to its own countries and sorts them alphabetically by their localized display name using the active Minecraft language's `Collator`.

## National name pools
- Belarus and Ukraine no longer inherit the Russian base names/surnames. Added dedicated Belarusian and Ukrainian base lists, then merged their own supplemental lists.
- Moved the generic Cyrillic Eastern-European supplemental male/female names and surnames to the Russia-only pool. Country-specific name sets remain for Belarus, Ukraine, Poland, Hungary, Romania, Moldova and other European nations.
- Added further Belarusian and Ukrainian local given names/family names so the pools remain broad and unique after removing Russian inheritance.

## Publicity during elections
- Daily publicity is no longer blocked merely because an election window is active. It remains governed by its own 60-day cooldown.
- The daily tab is marked open in the publicity menu packet all the time; the campaign and promises tabs still follow the 60-day pre-election/active-election window.
- Public initiatives continue to use their independent 120-day cooldown.
- No new saved fields or packet fields were added. Save schema and network protocol remain unchanged from 0.7.4.

## Validation
- Compiled the data package with Java 21.
- `PoliticalDataTest` passed.
- Pure-Java smoke test passed: 102 selectable nations split across the ten region tabs without overlap; daily publicity cooldown behavior verified.
- All seven locale JSON files parse and share identical translation keys.
- Full ForgeGradle/JUnit/in-game validation could not run because the Gradle 8.8 distribution host `services.gradle.org` is unavailable via DNS in this environment. No JAR is included.
