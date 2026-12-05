# elections_mod 0.6.4 — Stage 2: requested feature integration

This stage consolidates the remaining 0.6.4 requests into the source tree after the executive-election timeline and portrait additions.

## Interface
- Compact identity HUD in the upper-left corner, with calendar and election information at the upper-right.
- Two-column publicity picker with paging. `Next` changes pages only; `Done` submits the staged choice.
- Parliamentary results screen uses text-only party rows rather than leader portraits.
- The Parties directory includes `My Party`; the Relations view excludes the player's own party.
- Opposition target and coalition partner are selected independently and submitted as explicit party IDs.

## Character and election flow
- Character creation stores birth day and month, including leap-day validation and migration for legacy profiles.
- Players absent from the latest executive election receive a one-time winner/result notice after login.

## New countries and regional referendums
- Added Ecuador, Honduras, Tunisia, Algeria, Nicaragua, Belize, Costa Rica, El Salvador, South Korea, Philippines, Papua New Guinea, Barbados, Dominica, and Trinidad and Tobago.
- Added independent 1% rolls and a persisted schedule queue for the 11 requested historical referendum scenarios.
- Referendum voting records unity, independence or abstention, with the two simulated electorates tracked separately and player influence applied to the selected side.

## Multiplayer news
- Added periodic generated international headlines for other nations represented by complete player profiles in the same world. News entries are country-tagged and are rendered as domestic / foreign according to the recipient's nation.

## Integration fixes
- Added a backwards-compatible two-argument `ReferendumMath.separatistsWin` overload used by existing callers.
- Corrected the February 29 birthday regression test to match the calendar rule: February 29 falls back to February 28 in non-leap years and returns to February 29 in the next leap year.
- Updated nation-count integration assertions after the 14-country expansion.

## Verification
- All seven locale JSON files parse and have 718 matching keys.
- The current resource tree contains 95 flag textures and 119 portrait textures.
- Targeted pure-Java data / math / calendar tests have been exercised locally.
- Full ForgeGradle compilation and live Minecraft testing remain pending; Gradle 8.8 download is blocked by the current environment's DNS/network access to `services.gradle.org`.
