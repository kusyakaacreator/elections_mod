# Update 0.5.1 — implemented scope and remaining work

## Included in this source update
- Version bumped to 0.5.1.
- Added Israel, Slovenia, Morocco, Egypt, Jordan, Lebanon, Kazakhstan, Kyrgyzstan, Uzbekistan, Mongolia, Portugal, North Macedonia, Montenegro, Denmark, Finland, Sweden, Norway, Ireland, Brazil, Colombia, Venezuela, Argentina, Latvia, Lithuania and Estonia. The old `BALTIC_STATES` enum value is retained only for existing saves and is no longer selectable.
- Added ten male names, ten female names and ten family names for each newly selectable nation.
- Added Arabic ideology pools with the requested Egypt/Jordan restrictions, and the Israeli ideology pool. Israeli national elections also generate candidates from Arab-party ideology options.
- Imported the supplied Arab and Asian portrait pools. Israel keeps the regular male portraits and also gains the Arab male portraits. Commander portrait assets are not edited; `comand*` portraits are removed from ordinary politician/candidate pools.
- Portrait chooser now displays a numbered variant rather than a texture filename. The USA character setup no longer exposes the government-system toggle.
- Added flag textures for all selectable nation entries and displays them in the country selector and creator. These are simplified 96×64 game UI renditions; review them in-game for visual fidelity.
- Calendar ticking now runs from the server tick event and includes a duplicate-tick guard, so the clock and election timers cannot process the same server tick twice. The intended rate remains x1 = one calendar day per 1,200 server ticks (about 60 seconds at 20 TPS); x2–x5 scale proportionally.
- Voting booth explicitly reports that it is locked after a completed election until the next scheduled election.
- Parliamentary result rows now display both vote percentage and integer seat count. Seat allocation uses the largest-remainder method.
- Increased the ruling party's parliamentary weight multiplier from 1.22 to 1.35.

## Not yet implemented in this source update
- Full party leadership elections every three years, including cancellation rules.
- Player-managed deputy/successor selection with ratings, reputation, a 150-day re-selection cooldown and dismissal controls.
- A separate US Congress election cycle and Congressional results. The US role selector has been hidden, but Congress election logic is still pending.
- A full Israel-specific proportional parliamentary ballot with named Arab party organizations and a dedicated results layout. The national election candidate ideology pool now includes Arab-party options as an initial foundation.

These deferred systems need additional saved data, server-authoritative packets, UI, migration and gameplay tests; they are not represented as complete here.

## Verification
- Java 17 standalone data tests are included and checked separately.
- A complete ForgeGradle build and in-game test still need to run in a Java 17/Forge 1.20.1 environment with Gradle/Forge dependencies available.
