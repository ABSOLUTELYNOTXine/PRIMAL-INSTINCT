# Current project status

Updated: 2026-11-29

## Active branch
- `dev/initial-implementation`
- Previous base commit: `2f82a1382eb9d2e5f4c83e49d672789534e542ea`
- Minecraft 1.20.1 / Forge 47.4.28 / Java 17
- New implementation from an initially empty repository.

## Added in this pass
- Effective size combines horizontal footprint and capped vertical contribution. Large starts at 1.5, Massive at 3, Colossal at 6, Titanic at 11, and Absurd above 20.
- Luxtructosaurus (`alexscaves:luxtructosaurus`) is a named hostile, underground and rare-reaction exception; normal cave mobs remain excluded.
- AABB translation is tracked every client tick relative to the player's previous sampled position.
- Approach requires several consistent AABB movement samples. Player motion toward a stationary mob does not count.
- Target acquisition and sustained approach can send urgent thoughts.
- Ordinary opening cooldown is 90 seconds; urgent alerts use separate repeat protection.
- Context separates single/pair/swarm, direct/peripheral/outside-view and occluded.
- `open` is estimated from local block-ray openness.
- Thought bank expanded from 400 to 477; false movement/view claims were revised.
- Config migrations update only unchanged old default lines; user customizations are preserved.
- Text hold is now 88 ticks.
- Original seven-frame reaction sticker, adapted from the user's supplied reaction reference without copying the film footage, flashes briefly and dissolves.
- Added `/p force` client preview command with normal, urgent, rare, boss, absurd and size-context categories, plus custom text.
- Added five tall-context thoughts; bundled bank now contains 482 distinct thought messages.
- Rewrote the full thought bank in a fragmentary, first-reaction voice and made escalation selection context-aware.
- Replaced independent per-character vibration with a damped whole-line tremor for urgent thoughts and a distinct double-pulse for escalation.
- Replaced the old reaction strip with a new seven-frame original mascot animation.

## Luxtructosaurus
Alex's Caves registers its hitbox at 6×8.5; it is not >20. The named exception makes it useful for testing cave detection and rare reactions. It must be within this mod's 50-block radius.

## Verification
This branch update still needs a fresh CI build and an in-game test. No runtime behavior is being claimed as verified yet.

## Final voice cleanup
- Removed wording that implied sound detection; weather context is described visually only.
- Removed unmeasured movement claims from static swarm, open-ground and biome contexts.
- Cleaned the last repeated lines. The 482 bundled entries now have 482 distinct texts.
