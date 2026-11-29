# AI_START_HERE — Primal Instinct

## Project identity
- Mod ID: `primal_instinct`
- Target: Minecraft 1.20.1, Forge 47.x, Java 17.
- This is a new implementation, not a port.

## First steps
1. Read this file and `docs/DESIGN.md`, `docs/IMPLEMENTATION_PLAN.md`, `docs/STATUS.md`.
2. Inspect actual code and data before describing behavior.
3. Preserve instinctive, ambiguous threat awareness. Never turn it into an enemy radar.
4. Do not infer functionality from names alone.
5. Keep changes scoped; update docs when behavior changes.

## Core constraints
- HUD thoughts only. Audio is out of scope until requested.
- Never show coordinates, exact enemy counts, health bars, outlines, through-wall highlights or directional enemy radar.
- Base scan radius: 50 blocks. Candidate detection does not guarantee a warning.
- Hostility and physical size are independent; passive giants are not threats by size alone.
- Effective size combines horizontal footprint `sqrt(width × depth)` with capped vertical contribution `min(height × 0.65, horizontal × 2.5)`. Tiers: Large 1.5+, Massive 3+, Colossal 6+, Titanic 11+, Absurd >20. A 1.25 × 1.25 × 3 entity is Large and separately tagged `tall`.
- Deep underground entities are normally excluded. The only default underground exception is Alex's Caves Luxtructosaurus (`alexscaves:luxtructosaurus`).
- Luxtructosaurus is separately allowlisted for rare reaction testing. Its registered 6×8.5 AABB is not >20.
- Visual recognition depends on lighting, view direction, distance, apparent size, blindness, Night Vision and obstruction.
- Awareness cache is temporary gaze/progress tracking; encounter state is separate.
- Ordinary opening thoughts have a 90-second global cooldown. Target acquisition and sustained AABB-based approach can interrupt it with repeat protection.
- Known candidates are refreshed and their AABBs are tracked each client tick; world discovery remains periodic. Player motion toward a stationary mob must not count as entity approach.
- Encounter memory survives 10 seconds without candidates. Per-entity urgent state rearms after 3 seconds inactive; an independent 1-second global urgent throttle prevents bursts.
- `/p force` is a client-only preview command. Categories include `normal`, `urgent`, `rare`, `boss`, `absurd` and size contexts; `/p force text <message>` previews custom wording without changing encounter state.
- Thought JSON is editable. New IDs merge; default migrations update only unchanged old lines and preserve user edits.
- Ellipses are deliberate hesitation, not decoration: most bundled thoughts begin or end with `...` so the line feels incomplete or internally interrupted. Escalation text uses a continuous, low-amplitude sway while visible; urgent text keeps its brief damped tremor.

## Architecture
Keep scanning/classification, movement tracking, encounter state, awareness, context/selection/data and HUD separate. Client-only presentation must not leak into dedicated-server code. Never force-load chunks.

## Build
- Forge 1.20.1 / Java 17.
- GitHub-hosted Windows 2022 runners only.
- Do not claim a build or in-game test passed without evidence.
