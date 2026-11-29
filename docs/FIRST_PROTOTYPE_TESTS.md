# In-game test matrix

Audio remains out of scope.

## Ordinary warning and cooldown
1. Spawn a hostile within 50 blocks. One opening thought should appear.
2. Keep it nearby; the thought must not repeat at each scan.
3. Trigger a second ordinary encounter within 90 seconds; no normal opening should appear.
4. Trigger a new encounter after the cooldown; a thought should be possible.

## Urgent events
1. Let a hostile acquire the player as target. An urgent thought should bypass the ordinary 90-second cooldown.
2. Confirm target acquisition is noticed on the next client tick for an already tracked candidate, not only at the next world scan.
3. Test a hostile that moves toward the player without first targeting them.
4. Walk toward a stationary mob. No approach thought should appear.
5. Stand still and let the mob approach. A warning should appear after multiple aligned AABB samples.
6. Let several hostiles acquire the player together; they should be merged into one alert.
7. Confirm a new urgent episode rearms only after 60 inactive ticks. Rapid separate events should be coalesced by the 1-second global throttle rather than discarded.
8. Move a threat briefly outside the current scan radius and back within 10 seconds; the same encounter must not immediately generate a duplicate opening or rare reaction.
9. Leave the area empty for more than 10 seconds; the old encounter should eventually expire.

## Grouping
1. Place several threats within a compact 14-block cluster; they should be grouped together.
2. Place threats in a long chain where each neighbor is close but the endpoints are more than 14 blocks apart; the entire chain must not become one swarm.
3. Trigger an urgent event from a farther group member while another member is nearer; the thought should use the initiating entity's behavior and view context.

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
4. Ensure the approach tag clears after the entity stops and urgency rearms only after the configured inactive period.

## Visual context and HUD
- Test direct, peripheral, outside-view and opaque occlusion.
- Test day, night, torchlight, dark, Night Vision and Blindness.
- Test forest vs actual open space, snow, swamp, desert, rain and thunder.
- Verify text hold is two seconds longer than the first build.
- Verify all sticker frames play and the effect fades completely.
- Compare urgent and escalation tremor at 30, 60 and 144 FPS; confirm no frame-stepped jitter and confirm the config toggle disables it.
- Never show coordinates, exact entity counts, entity IDs or directional indicators.
- Play for 20 minutes and report repeated or situationally incorrect thoughts.

## Force-preview command
- `/p force` previews a random normal thought.
- `/p force rare`, `/p force boss`, `/p force absurd` preview rare reactions.
- `/p force urgent` and `/p force escalation` preview their event categories.
- `/p force tall`, `/p force large`, `/p force massive`, `/p force colossal`, `/p force titanic` preview size-context lines.
- `/p force all` can preview any database line.
- `/p force text <message>` previews custom HUD text. These are client-only previews and do not alter encounter state.

## Revised size tiers
1. 1.25 × 1.25 × 3: Large plus the tall context, not Massive.
2. 3 × 3: Massive.
3. 6 × 6: Colossal.
4. 11 × 11: Titanic.
5. Effective size above 20: Absurd rare reaction.
