# Elections Mod 0.6.2 — Stage 7

## Added nations
Mexico, Chile, Peru, Bolivia, Uruguay, Panama, Guatemala, Dominican Republic, Haiti, Jamaica, Suriname, Paraguay, Guyana, Cyprus and Japan.

## Country data
- Added localized nation names in all seven supported language files.
- Added 15 independent name pools with masculine/feminine given names and country surnames.
- Added Asian portrait filtering for Japan and Latino portrait filtering for the new Latin American and South American nations.
- Added 15 96x64 national flag textures.
- Added country-specific political ideology pools used to generate each nation's party and candidate roster.
- Added per-nation election presets: leadership term, parliamentary term, the main elected lower/sole chamber seat count, default government system and seat-allocation model.
- Parliamentary seat totals are now allowed from 40 to 650.
- Parliamentary cycles can run independently of leadership-election cycles after the first in-game parliamentary election; legacy saves without explicit schedule fields inherit the selected nation's profile.

## Electoral model limitations
The in-game parliament models the main lower or sole chamber; upper chambers are not simulated separately. Mixed and majoritarian systems use aggregate vote-share approximations because constituency/district voting is not yet simulated. Presidential/prime-ministerial elections still use the mod's general candidate and runoff flow; country-specific executive-selection procedures are not yet fully modelled.
