# AI_START_HERE — Primal Instinct

## Project identity
- Mod ID: `primal_instinct`
- Target: Minecraft 1.20.1, Forge 47.x, Java 17.
- This is a new implementation, not a port.

## First steps
1. Read this file and `docs/DESIGN.md`, `docs/IMPLEMENTATION_PLAN.md`, `docs/STATUS.md`, and `docs/PERCEPTION_ENGINE.md`.
2. Inspect actual code and data before describing behavior.
3. Preserve instinctive, ambiguous threat awareness. Never turn it into an enemy radar.
4. Do not infer functionality from names alone.
5. Keep changes scoped; update docs when behavior changes.

## Core constraints
- HUD thoughts only. Audio output and sound design are the user's responsibility and remain out of scope.
- Never show coordinates, exact enemy counts, health bars, outlines, through-wall highlights, entity names, distances, directions or a directional enemy radar.
- Base scan radius: 50 blocks. Candidate detection does not guarantee a warning.
- Hostility and physical size are independent; passive giants are not threats by size alone.
- Effective size combines horizontal footprint `sqrt(width × depth)` with capped vertical contribution `min(height × 0.65, horizontal × 2.5)`. Tiers: Large 1.5+, Massive 3+, Colossal 6+, Titanic 11+, Absurd >20.
- Deep underground entities are normally excluded. The only default underground exception is Alex's Caves Luxtructosaurus (`alexscaves:luxtructosaurus`).
- Visual perception uses the active rendered camera, configured FOV, nine AABB sample points, block-ray occlusion, apparent angular size, local brightness and status effects.
- Direct recognition requires sustained camera-center fixation. Camera turning reduces focus gain. Peripheral exposure has separate short memory and does not itself mark an entity recognized.
- If every unresolved candidate is already directly focused, ordinary opening thoughts are held back while the player has time to recognize what is on screen. An unseen or peripheral unresolved candidate does not suppress the reaction.
- Camera direction is a proxy for attention, not literal eye tracking or proof of conscious awareness.
- Awareness updates before encounter decisions every client tick.
- Ordinary opening thoughts have a 90-second global cooldown. Target acquisition and sustained AABB-based approach can interrupt it with repeat protection.
- Player motion toward a stationary mob must not count as entity approach.
- Encounter memory survives 10 seconds without candidates. Per-entity urgent state rearms after 3 seconds inactive; an independent 1-second global urgent throttle prevents bursts.
- `/p force` is a client-only preview command. Categories include `normal`, `urgent`, `escalation`, `rare`, `boss`, `absurd` and `all`; `/p force text <message>` previews custom wording.
- The active thought pool is deliberately small and curated. Thoughts are ambiguous internal impulses, not reports of entity position, distance, movement, quantity, size or behavior.
- `MOVE.` is reserved for the internal `acute` context: a nearby threat has acquired the player or is rushing.
- Old v3 default thoughts are retired on migration. User-edited old entries are preserved in config as `archived_custom` and are not automatically displayed.

## Architecture
Keep scanning/classification, movement tracking, perception memory, encounter state, context/selection/data and HUD separate. Client-only presentation must not leak into dedicated-server code. Never force-load chunks.

## Build
- Forge 1.20.1 / Java 17.
- GitHub-hosted Windows 2022 runners only.
- Do not claim a build or in-game test passed without evidence.
