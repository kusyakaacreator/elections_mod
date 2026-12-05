# elections_mod 0.6.4 — Stage 1: Executive inauguration timeline

## Calendar rules
- If the first executive-election round does not produce a winner, the runoff starts exactly seven in-game days later. The date is persisted in the world save.
- The executive election result is finalised on election day, but the winner does not take office immediately.
- The president/prime minister is inaugurated one in-game calendar month after the executive election.
- The parliamentary election is scheduled five in-game calendar months after the inauguration (six months after the executive election date).
- The next executive election date is anchored to the inauguration date plus the nation's configured leadership term.
- The pending inauguration date and elected official data are saved in `SavedData`, so pause, time speed changes, world saves, and reconnects do not reset the transition.
- The newly elected party becomes the ruling party at inauguration, not on election night.

## Compatibility
- Calendar save-data version advanced from 14 to 15.
- Older worlds load with no pending inauguration unless one was explicitly saved. Existing saved offices are kept.
- New-life reset clears the pending inauguration state.

## Validation
- Added an executable regression test for month offsets, term anchoring, and end-of-month dates.
- Full Forge build and in-game validation still need to pass in GitHub Actions.
