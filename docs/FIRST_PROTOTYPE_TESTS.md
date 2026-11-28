# In-game test matrix

Audio remains out of scope.

## Ordinary warning and cooldown
1. Spawn a hostile within 50 blocks. One opening thought should appear.
2. Keep it nearby; the thought must not repeat at each scan.
3. Trigger a second ordinary encounter within 90 seconds; no normal opening should appear.
4. Trigger a new encounter after the cooldown; a thought should be possible.

## Urgent events
1. Let a hostile acquire the player as target. An urgent thought should bypass ordinary cooldown.
2. Test a hostile that moves toward the player without first targeting them.
3. Walk toward a stationary mob. No approach thought should appear.
4. Stand still and let the mob approach. A warning should appear after consistent AABB samples.
5. Let several hostiles target the player together; they should be merged into one alert.
6. Let the threat stop, wait for re-arm, then reacquire.

## Luxtructosaurus
1. Install a compatible Alex's Caves version.
2. Summon `alexscaves:luxtructosaurus` or awaken it with an Ominous Catalyst on an active Volcanic Core at a Primordial Caves volcano.
3. Keep it within 50 blocks.
4. Confirm it is detected despite the normal underground filter.
5. Confirm one rare thought and sticker appear once per encounter.
6. Confirm ordinary deep-cave mobs remain ignored.
7. Its registered dimensions are 6×8.5, so the named exception (not >20 scale) triggers the reaction.

## Absurd-size entity
1. Test a hostile whose actual AABB has any dimension >20.
2. Confirm absurd-scale rare reaction.
3. Test a passive giant of the same size; size alone must not trigger it.

## Movement
1. Walk toward a stationary mob; do not generate approach.
2. Stand still and let a mob approach; it should generate approach after multiple aligned samples.
3. Test side-to-side wandering, knockback, wall collisions, jumping and turning.
4. Ensure the approach tag clears after the entity stops.

## Visual context and HUD
- Test direct, peripheral, outside-view and opaque occlusion.
- Test day, night, torchlight, dark, Night Vision and Blindness.
- Test forest vs actual open space, snow, swamp, desert, rain and thunder.
- Verify text hold is two seconds longer than the first build.
- Verify all sticker frames play and the effect fades completely.
- Never show coordinates, exact entity counts, entity IDs or directional indicators.
- Play for 20 minutes and report repeated or situationally incorrect thoughts.
