# Primal Instinct — Design

## Fantasy and boundaries
Primal Instinct simulates a player's instinctive awareness of dangerous creatures. It never exposes coordinates, exact enemy counts, health bars, outlines, through-wall highlights or a directional enemy radar. It should feel like a half-conscious warning, not a tactical briefing. HUD thoughts are the first prototype; audio is deferred.

## Threat search
- Base radius is 50 blocks.
- Search loaded entities only; never force-load chunks.
- World discovery scans are periodic. Already tracked candidates are refreshed from their live entity state every client tick, without rescanning the world.
- Sneaking may extend range and sprinting may reduce it.
- Surface filtering uses terrain height and the complete AABB, not `canSeeSky` alone.
- Deep underground entities are filtered except explicit IDs in the underground allowlist. Only Luxtructosaurus is allowlisted by default.

## Threat classification and scale
Hostility and size are independent. Hostile marker interfaces, active aggression, targeting the player, or explicit registry-ID overrides can establish hostility. Tame creatures, allies and ignored IDs are excluded. Size alone never establishes hostility.

Effective AABB scale uses `sqrt(width × depth)` for horizontal footprint and `min(height × 0.65, horizontal footprint × 2.5)` for capped vertical contribution. Effective size is the larger value. Tiers: ordinary below 1.5, Large 1.5–3, Massive 3–6, Colossal 6–11, Titanic 11–20, Absurd above 20. A 1.25 × 1.25 × 3 creature is Large; a 3 × 3 footprint starts at Massive; an 11 × 11 footprint starts at Titanic. A separate `tall` tag captures narrow, unusually tall bodies. Absurd scale changes presentation only after hostility is established.

## Actual movement and urgent events
Approach is not inferred from the shrinking distance between player and entity. A tracker stores the previous AABB and the player's position at that sample, then measures the entity hitbox's world-space translation toward that previous player position. Multiple aligned samples are required.

When the player walks toward a stationary mob, the mob's AABB does not translate and no approach event occurs. Already tracked entities refresh their live target state and AABB every client tick, so target acquisition and sustained approach do not wait for the next world scan. They can interrupt the 90-second ordinary cooldown.

An urgent event is sent once per active episode for each entity. It rearms after 60 inactive ticks (3 seconds). A separate 20-tick (1-second) global throttle coalesces rapid events; an active event remains pending during that short window rather than being marked as delivered. UUID urgency memory survives short scan gaps.

## Visual recognition and environment
A player can look at a creature and still fail to recognize it if it is too dark or obscured.
- Geometric LOS and visual recognition remain separate.
- View direction is split into direct, peripheral and outside-view states.
- Lighting, distance, apparent angular size, blindness and Night Vision affect awareness.
- Opaque obstruction prevents awareness progress.
- Darkness permits uncertain or silhouette-level thoughts without forcing recognition.

Context uses day/night, local rain/thunder, player's biome tags, local geometric openness, group shape, scale, behavior, vertical placement, view direction and player state. `open` is estimated with short block rays, not assumed from plains biome membership. Fog wording waits for a reliable fog signal.

## Groups and encounter state
One entity is `single`, two nearby threats are `pair`, three or more in a spatially close cluster are `swarm`. Five or more add `crowded`; angular coverage can add `surrounded`. Group clustering uses AABB-to-AABB distance and limits the maximum pairwise gap within a cluster to 14 blocks, preventing a chain of nearby creatures from joining distant ends into one swarm.

One opening thought is allowed per unresolved encounter, subject to a 90-second global cooldown. Trigger-specific context follows the UUID that caused an urgent or rare signal, while group tags still describe the surrounding cluster. Encounter recognition, opening state and rare-reaction state survive up to 200 ticks (10 seconds) without tracked threats. A longer absence ends the encounter; changing player or world clears all state.

## Client preview command
`/p force` previews a random normal thought. Categories include `urgent`, `escalation`, `rare`, `boss`, `absurd`, `tall`, `large`, `massive`, `colossal`, `titanic` and `all`. `/p force text <message>` previews custom HUD text without changing threat or encounter state.

## Thoughts and rare reactions
Thought JSON uses `requires`, `prefers`, `forbids`, `weight`, `kind` and `revision`. The bundled bank contains 484 unique lines. Default corrections migrate only when the saved text still equals the old default; customized lines are preserved. Urgent and escalation selection never falls back to an ordinary opening thought. Each event kind has a low-priority generic fallback of its own.

Thoughts must remain short, uncertain and first-person. Do not claim an entity is moving, approaching, following or keeping pace unless code measures it.

Rare reactions are sparse and slightly irreverent. A hostile AABB >20 in any dimension qualifies; named IDs can be added separately. The reaction uses an original animated mascot sticker with a brief subtle flash and fade, not the supplied movie GIF asset. It must not turn the whole mod into a meme feed.

## HUD and performance
Text hold is 88 ticks (4.4 seconds). HUD, gaze and movement tracking are client-side. World scans remain periodic; live refresh and urgency checks operate only on the already tracked candidate list. JSON is parsed on load.

Thoughts use leading or trailing ellipses as intentional hesitation, not as a report of exact events. Normal thoughts remain still. Urgent thoughts receive one brief damped whole-line tremor. Escalation text instead has a continuous, low-amplitude horizontal and vertical sway for its full visible lifetime; it is smooth rather than jittering and respects the critical-thought-vibration config toggle. The current pass has no audio sensing or audio output.
