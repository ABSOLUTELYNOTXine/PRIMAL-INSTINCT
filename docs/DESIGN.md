# Primal Instinct — Design

## Fantasy and boundaries
Primal Instinct simulates a player's instinctive awareness of dangerous creatures. It never exposes coordinates, exact enemy counts, health bars, outlines, through-wall highlights or a directional enemy radar. It should feel like a half-conscious warning, not a tactical briefing. HUD thoughts are the first prototype; audio is deferred.

## Threat search
- Base radius 50 blocks.
- Search loaded entities only; never force-load chunks.
- World scans are periodic; known candidates' AABBs are sampled every client tick.
- Sneaking may extend range and sprinting may reduce it.
- Surface filtering uses terrain height and the complete AABB, not `canSeeSky` alone.
- Deep underground entities are filtered except explicit IDs in the underground allowlist. Only Luxtructosaurus is allowlisted by default.

## Threat classification and scale
Hostility and size are independent. Hostile marker interfaces, active aggression, targeting the player, or explicit registry-ID overrides can establish hostility. Tame creatures, allies and ignored IDs are excluded. Size alone never establishes hostility.

Effective AABB scale uses `sqrt(width × depth)` for horizontal footprint and `min(height × 0.65, horizontal footprint × 2.5)` for capped vertical contribution. Effective size is the larger value. Tiers: ordinary below 1.5, Large 1.5–3, Massive 3–6, Colossal 6–11, Titanic 11–20, Absurd above 20. A 1.25 × 1.25 × 3 creature is Large; a 3 × 3 footprint starts at Massive; an 11 × 11 footprint starts at Titanic. A separate `tall` tag captures narrow, unusually tall bodies. Absurd scale changes presentation only after hostility is established.

## Actual movement and urgent events
Approach is not inferred from the shrinking distance between player and entity. A tracker stores the previous AABB and the player's position at that sample, then measures the entity hitbox's world-space translation toward that previous player position. Multiple aligned samples are required.

When the player walks toward a stationary mob, the mob's AABB does not translate and no approach event occurs. Target acquisition or sustained approach may interrupt the 90-second ordinary cooldown. Per-entity and global urgent repeat protection prevent constant alerts.

## Visual recognition and environment
A player can look at a creature and still fail to recognize it if it is too dark or obscured.
- Geometric LOS and visual recognition remain separate.
- View direction is split into direct, peripheral and outside-view states.
- Lighting, distance, apparent angular size, blindness and Night Vision affect awareness.
- Opaque obstruction prevents awareness progress.
- Darkness permits uncertain or silhouette-level thoughts without forcing recognition.

Context uses day/night, local rain/thunder, player's biome tags, local geometric openness, group shape, scale, behavior, vertical placement, view direction and player state. `open` is estimated with short block rays, not assumed from plains biome membership. Fog wording waits for a reliable fog signal.

## Groups and encounter state
One entity is `single`, two nearby threats are `pair`, three or more in a spatially close cluster are `swarm`. Five or more add `crowded`; angular coverage can add `surrounded`. Group distance is AABB-to-AABB.

One opening thought is allowed per unresolved encounter, subject to 90-second global cooldown. Target acquisition and verified approach can interrupt it. Simultaneous urgency events are merged. Rare reactions occur once per encounter for absurd-scale or configured special entities.

## Client preview command
`/p force` previews a random normal thought. Categories include `urgent`, `escalation`, `rare`, `boss`, `absurd`, `tall`, `large`, `massive`, `colossal`, `titanic` and `all`. `/p force text <message>` previews custom HUD text without changing threat or encounter state.

## Thoughts and rare reactions
Thought JSON uses `requires`, `prefers`, `forbids`, `weight`, `kind` and `revision`. The bundled bank now contains 482 unique lines. Default corrections migrate only when the saved text still equals the old default; customized lines are preserved.

Thoughts must remain short, uncertain and first-person. Do not claim an entity is moving, approaching, following or keeping pace unless code measures it.

Rare reactions are sparse and slightly irreverent. A hostile AABB >20 in any dimension qualifies; named IDs can be added separately. The reaction uses an original animated mascot sticker with a brief subtle flash and fade, not the supplied movie GIF asset. It must not turn the whole mod into a meme feed.

## HUD and performance
Text hold is 88 ticks (4.4 seconds). HUD, gaze and movement tracking are client-side. World scans remain periodic. JSON is parsed on load.


## Thought presentation
Normal thoughts appear as complete fragments, with no vibration. Urgent thoughts receive one brief damped whole-line tremor; escalation receives a heavier double-pulse. Movement wording is reserved for tracked approach/rush/stalking states. The current pass has no audio sensing or audio output.
