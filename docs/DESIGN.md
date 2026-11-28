# Primal Instinct — Design

## Fantasy and boundaries

Primal Instinct simulates a player's instinctive awareness of dangerous creatures around them. It does not identify targets precisely. It must never display coordinates, exact enemy counts, health bars, outlines, through-wall highlights, or a directional enemy radar. Its purpose is uncertainty, tension, and a reason to pay attention to the world.

The experience is composed of two channels: brief first-person internal thoughts rendered in the HUD, and an evolving non-directional sound pressure reflecting the severity of nearby unknown threats. The mod should be quiet during ordinary exploration. A warning should feel meaningful, not like a constantly firing detection system.

## Threat search

- Base candidate radius: 50 blocks.
- Search loaded entities only; never force-load chunks.
- Scan on a configurable interval (initial target: 30 ticks).
- Sneaking may gently extend the range; sprinting may reduce it.
- The broad radius only finds candidates. It does not mean all candidates must cause a warning.
- Only surface-level threats count. Use terrain height and full entity bounds, not canSeeSky or feet position alone. Leaves, trees and small overhangs must not accidentally hide ordinary surface creatures from the scanner. Deep cave entities should be ignored.
- Keep the initial implementation efficient: one broad spatial query per scan, then cheap filtering and cached candidates between scans.

## Threat classification and physical scale

Hostility and size are independent. Hostile marker interfaces, active aggression, or actively targeting the player are strong evidence of danger. Tame creatures, the player, allies and explicitly ignored entity types are excluded. Size alone never establishes hostility: a huge passive herbivore remains safe unless it is actually aggressive or the owner explicitly adds its entity type to the threat list.

The client config contains two compatibility lists:
- additionalThreatEntityTypes: entity registry IDs for modded threats that do not expose standard hostility contracts;
- ignoredEntityTypes: entity registry IDs that must be ignored even if they are oversized or otherwise classified as hostile.

Read actual AABBs. Classify from the largest dimension (width, depth or height), supporting entities up to 20×20×20 and retaining detection above that size. A giant hitbox raises threat priority and changes the tone of feedback; size alone does not establish hostility.

Suggested scale tiers:
- ordinary: below 2.5 blocks;
- large: 2.5–4;
- massive: 4–8;
- colossal: 8–12;
- titanic: 12 and above.

## Visual recognition

A player can look directly at a creature and still fail to recognize it if it is too dark or visually obscured.

Keep geometry and recognition separate:
- line of sight determines whether the creature is geometrically visible;
- visual clarity estimates whether the player could distinguish it;
- lighting, distance, apparent angular size, blindness and view alignment affect awareness;
- Night Vision should improve recognition;
- darkness should permit uncertain silhouette-level awareness without forcing recognition;
- a wall or opaque obstruction must prevent progress;
- large visible silhouettes should be easier to notice than small ones at the same distance.

Awareness is a temporary UUID-to-progress cache for gaze tracking. It is safe to clear when there are no candidates requiring tracking. Encounter state and the remembered fact that a creature was already recognized are separate from this cache.

## Grouping and encounter state

Three or more threats only count as a swarm when they are spatially close enough to plausibly form one group. Group distance is measured between entity bounding boxes, so huge entities are grouped by their occupied space rather than only by their center points.

Priority:
1. massive or larger hostile creature;
2. a nearby clustered swarm;
3. a single hostile creature.

Use one opening thought per active unresolved encounter. Do not repeat ordinary thoughts as distance changes. Rare escalation thoughts are allowed when the situation materially changes, for example a much larger threat enters or an existing threat's AABB grows into a massive scale. Once all currently known threats have been visually recognized, stop warnings and audio pressure for those entities. Do not forget that recognition merely because the temporary gaze cache was cleared.

## Situational thought system

Thoughts are data, not hard-coded branches. The editable JSON database should use tags for:
- distance and approach;
- night, darkness, dim light, rain, thunder and fog (fog-specific tagging remains future work until a reliable signal is available);
- forest, open terrain and other surroundings;
- above/below/behind/nearby positioning;
- single threats, clustered groups and surrounded states;
- hostile behavior such as stalking, hunting, approaching and rushing;
- entity scale from large through titanic;
- player states such as vulnerable, sprinting and sneaking;
- perception states such as uncertain, silhouette and recognized.

A thought can require several tags and prefer others. It can also forbid incompatible tags. Selection must have a fallback when no exact combination exists, plus recent-history protection so a small subset does not repeat constantly.

The bundled seed contains 400 curated lines and is expected to grow toward 500–600 after in-game repetition testing. On startup, missing default IDs are merged into the user's config JSON while existing text edits are preserved.

## Audio

Audio should be non-directional. It must not tell the player where to look. Use separate control signals for low background pressure and heartbeat rhythm/intensity. Pressure should grow non-linearly as an unknown threat gets close. Scale and active aggression may influence intensity. Recognition should smoothly reduce that threat's contribution. When multiple threats are present, select a stable dominant pressure contribution rather than rapidly switching sources.

The first code pass uses a vanilla Warden heartbeat placeholder. Original sound assets and a separate low-frequency ambience layer remain future work.

## HUD presentation

Thoughts appear directly in the HUD, not as chat messages or static subtitles. Text enters character-by-character with a small upward settling motion, remains readable, then disperses upward and sideways while fading. Critical warnings may subtly vibrate, but must remain legible. Provide settings for HUD and motion intensity.

## Performance and compatibility

- All gaze tracking, HUD and sound presentation are client-side.
- Do not put client-only classes on common/server initialization paths.
- Scan loaded entities only.
- Avoid per-frame world-wide scans.
- JSON parsing happens on load/reload, not every tick.
- Modded hostile entities should work through common Minecraft hostility/targeting contracts and the explicit entity ID override lists rather than relying on class-name guesses.
