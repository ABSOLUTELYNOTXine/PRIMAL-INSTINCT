# AI_START_HERE — Primal Instinct

## Project identity
- Mod: Primal Instinct
- Mod ID: `primal_instinct`
- Initial target: Minecraft 1.20.1, Forge 47.x, Java 17.
- This target is an explicit working assumption based on the owner's established Forge development environment. Do not silently port to Fabric, NeoForge, another Minecraft version, or another Java version.

## First steps for every contributor
1. Read this file.
2. Read `docs/DESIGN.md` and `docs/IMPLEMENTATION_PLAN.md`.
3. Inspect the actual code and resources before making claims about behavior.
4. Preserve the core design: instinctive, ambiguous threat awareness; never turn this into an enemy radar.
5. Do not infer behavior from class, field, registry, or variable names. Verify runtime logic and resources.
6. Keep changes scoped. Avoid unrelated refactors and generated comment clutter.
7. Update the docs when an implemented behavior or design decision changes.

## Core gameplay constraints
- The first prototype uses HUD thoughts only. Audio is intentionally out of scope until requested.
- The player must never receive exact coordinates, exact enemy counts, health bars, outlines, or through-wall highlights.
- Base scan radius: 50 blocks. Radius is a broad candidate search, not a promise that every candidate produces a warning.
- Threat classification must distinguish hostility from physical size. A huge passive herbivore is not hostile merely because its bounding box is enormous.
- Large threats are classified from their actual bounding box, supporting dimensions up to 20 blocks.
- Underground mobs should not trigger the surface instinct. Do not use `canSeeSky` as the only surface test.
- Geometric line of sight is not the same as visual recognition. Lighting, blindness, distance, apparent size, and obstruction must affect visual clarity.
- The awareness cache is temporary gaze/progress tracking only. It may be cleared when no tracking is needed. Encounter state and already-recognized entity state are separate.
- Avoid repeated text spam. One opening thought per encounter, with rare escalation thoughts only when the situation materially changes.
- Thought data belongs in an editable JSON file under the game's config directory, seeded from the bundled defaults.

## Architecture expectations
Keep scanning/classification, encounter state, awareness, thought selection/data, and HUD rendering as separate responsibilities. Client-only presentation and gaze tracking must not leak into dedicated-server code. Scan loaded entities only; never force chunk loads.

## Build and verification
- Build target: Forge 1.20.1 / Java 17.
- CI must use GitHub-hosted runners, not self-hosted infrastructure.
- Do not claim a build passed unless a workflow or local Gradle build actually passed.
- Document any compile/runtime limitation honestly.

## Ownership and approval
The repository owner makes final design decisions. Suggestions are welcome, but do not silently introduce major mechanics that conflict with the design document.
