# Elections Mod 0.7.4

## Election presentation
- Removed the semi-transparent horizontal row separator from the executive-election list and switched its panel to an opaque background.
- Removed the compact colour swatch next to the parliamentary colour control and the narrow party-colour stripe beside each party row. The chamber seat markers are neutral grey; no tiny party-colour squares remain in the parliament view.

## Names and election simulation
- Added 30 supplemental surnames for Eastern Europe, 30 for Central Europe and 30 for the United States.
- Added 15 male and 15 female first names to each of those regional pools.
- Added ten common Russian surnames, including Медведев, Соловьёв, Назаров and Калинин.
- Candidate incidents now have a single 1.5% roll for the entire executive election, independent of candidate count.
- The initial candidate-appeal formula is less tied to the incumbent party rating; personal appeal and randomized campaign momentum have more weight.
- Party approval shifts monthly. Incumbents face additional government-fatigue risk, while reforms and public statements may also improve approval. Values remain bounded from 0 to 100.
- If nobody registers within the 10-second candidate window, the ballot still begins with NPC candidates. Players can watch the campaign and results without being registered candidates.

## Nation selection and publicity
- Available countries are displayed in alphabetical order using the active locale's translated country names.
- Campaign promises are available from 60 days before the next executive or parliamentary election through the active ballot.
- Public initiatives have their own 120 in-game-day cooldown.
- Debate audience labels use the first initial and surname, for example `М.Николенко`.
- The publicity menu network packet is versioned as protocol 23.

## Validation and exclusions
- Data-only Java compilation passed for the data package and pure Java election/party/publicity helpers.
- Smoke verification: 35 additional names per gender for Russia, Germany and the U.S.; 1.482% observed incident frequency across 200,000 deterministic trials; 60-day pre-election window; 120-day initiative cooldown.
- All seven localisation JSON files parse and contain 1,018 matching keys.
- Full ForgeGradle/JUnit build is unverified because `services.gradle.org` could not be resolved. No JAR is included.
- U.S. state partisan bias, non-neutral region painting and U.S. city-point expansion are in the separate regional add-on repository and are not part of this base-mod source package.
