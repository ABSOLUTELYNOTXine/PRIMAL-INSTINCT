# Current project status

Updated: 2026-11-29

## Active branch
- `dev/initial-implementation`
- Audited base commit: `f47006d951f925855ada47e30ba2aafbfb34bd9c`
- Minecraft 1.20.1 / Forge 47.4.28 / Java 17
- New implementation from an initially empty repository.

## Added in this pass
- Effective size combines horizontal footprint and capped vertical contribution. Large starts at 1.5, Massive at 3, Colossal at 6, Titanic at 11, and Absurd above 20.
- Luxtructosaurus (`alexscaves:luxtructosaurus`) is a named hostile, underground and rare-reaction exception; normal cave mobs remain excluded.
- AABB translation is tracked every client tick relative to the player's previous sampled position.
- Existing candidates are refreshed from live entity state every tick; target acquisition and encounter decisions no longer wait for the 30-tick world scan.
- Approach requires several consistent AABB movement samples. Player motion toward a stationary mob does not count.
- Target acquisition and sustained approach can send urgent thoughts.
- Ordinary opening cooldown is 90 seconds; urgent events are checked every tick, with 60 inactive ticks before per-entity rearm and a separate 1-second global throttle.
- Encounter recognition and rare-reaction memory survive brief gaps of up to 200 ticks; full reset still occurs on player/world change.
- Context separates single/pair/swarm, direct/peripheral/outside-view and occluded. Event context now follows the UUID that triggered the signal rather than always using the nearest group member.
- Group clusters now enforce a 14-block maximum pairwise AABB gap, preventing transitive chains from turning distant mobs into one swarm.
- `open` is estimated from local block-ray openness.
- Thought bank expanded from 400 to 477; false movement/view claims were revised.
- Config migrations update only unchanged old default lines; user customizations are preserved.
- Text hold is now 88 ticks.
- Original seven-frame reaction sticker, adapted from the user's supplied reaction reference without copying the film footage, flashes briefly and dissolves.
- Added `/p force` client preview command with normal, urgent, rare, boss, absurd and size-context categories, plus custom text.
- Added five tall-context thoughts; bundled bank now contains 484 distinct thought messages.
- Rewrote the full thought bank in a fragmentary, first-reaction voice and made escalation selection context-aware.
- Added generic urgent and escalation fallbacks; selector no longer substitutes an ordinary opening line for a different event kind.
- HUD tremor now uses partial-tick timing for smooth interpolation and honors the vibration config toggle.
- Replaced independent per-character vibration with a damped whole-line tremor for urgent thoughts and a distinct double-pulse for escalation.
- Replaced the old reaction strip with a new seven-frame original mascot animation.

## Luxtructosaurus
Alex's Caves registers its hitbox at 6×8.5; it is not >20. The named exception makes it useful for testing cave detection and rare reactions. It must be within this mod's 50-block radius.

## Verification
- The source changes described above are committed in the current implementation branch.
- CI build and in-game testing are pending. No runtime behavior is being claimed as verified yet.

## Final voice cleanup
- Removed wording that implied sound detection; weather context is described visually only.
- Removed unmeasured movement claims from static swarm, open-ground and biome contexts.
- Cleaned the last repeated lines. The 484 bundled entries now have 484 distinct texts.


## Instinct presentation adjustment
- Added leading or trailing ellipses to bundled thought lines that previously had none, making hesitation and incomplete perception part of the text rhythm. Existing authored ellipses were preserved.
- Updated the config migration to apply this punctuation-only style change to unchanged bundled defaults while preserving customized wording.
- Urgent text retains its short damped tremor. Escalation now uses a continuous, slow, low-amplitude horizontal/vertical sway for the full visible duration rather than a brief double-pulse.
- The sway is visual only and uses the existing critical-thought-vibration setting. Audio remains outside the implementation.
- CI and in-game verification for this pass are pending.
