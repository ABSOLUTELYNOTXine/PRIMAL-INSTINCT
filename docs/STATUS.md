# Current project status

Updated: 2026-11-28

## Active development branch

- Branch: `dev/initial-implementation`
- Target: Minecraft 1.20.1 / Forge 47.4.28 / Java 17
- This is a new project scaffold, not a port of an existing codebase.

## First prototype scope

- Client-side scanning of loaded entities within a configurable 50-block base radius.
- Terrain-height surface filter using the full entity AABB.
- Threat classification separated from physical size, with modded include/exclude entity type lists.
- AABB scale tiers based on the largest dimension, including 20-block and larger entities.
- Spatial grouping based on distance between bounding boxes, plus giant-threat priority.
- Temporary gaze-awareness cache separated from encounter recognition state.
- Visual clarity based on view-ray intersection with the entity AABB, block obstruction, local brightness, blindness, Night Vision, Darkness, distance and apparent size.
- Context tags for distance, aggression, approach, weather, biome, vertical position, behind, darkness, silhouettes and occlusion.
- 400 distinct bundled English thoughts, editable in config and merged by ID without overwriting existing text edits.
- Animated HUD thought renderer.
- No audio code or audio playback in the first prototype.

## Verification

- Confirmed successful Gradle build: commit `08834cff3891080a8c336630f480e5c368f7b7ce` (workflow run 18). This predates the final AABB sizing/grouping, modded entity overrides, config JSON merge, restored mod metadata and current view-ray changes.
- Latest branch code has not yet completed a build. The latest GitHub Actions retry for commit `6f97f4406920253a4fbd08c0296f3779955e0af7` failed before runner assignment: GitHub reported `runner_id: 0`, an empty runner name and no job steps. No Java compiler output was produced.
- `src/main/resources/META-INF/mods.toml` and `src/main/resources/pack.mcmeta` are now present in the branch.
- No in-game test has been performed yet. Follow `docs/FIRST_PROTOTYPE_TESTS.md`.

## Remaining work

1. Obtain a successful build for the latest code and fix any compiler errors it exposes.
2. Run the client and verify mod loading and the HUD trigger.
3. Test surface filtering, 20×20 and taller AABBs, modded threat include/exclude, recognition in darkness, groups and encounter reset.
4. Tune radius, recognition gain/fade and HUD animation using in-game feedback.
5. Expand the thought set beyond 400 only after repetition testing identifies missing contexts.

Do not describe the mod as release-ready until the latest code compiles and the in-game test matrix has been exercised.
