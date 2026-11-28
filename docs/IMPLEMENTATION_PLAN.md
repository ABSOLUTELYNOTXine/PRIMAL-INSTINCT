# Implementation plan

## Phase 1 — foundation
- [x] Establish Forge 1.20.1 / Java 17 project and GitHub-hosted Windows build workflow.
- [x] Add configurable 50-block threat scanning and initial surface filtering (terrain-height heuristic).
- [x] Classify hostility separately from AABB scale, supporting all dimensions up to 20 blocks and retaining detection above that.
- [x] Add spatial AABB-to-AABB clustering and initial encounter lifecycle state.
- [x] Add temporary gaze-awareness cache and darkness/visibility caps.
- [x] Add editable JSON-backed thought database with 400 curated seed lines.
- [x] Add animated HUD thought renderer.
- [x] Add non-directional dynamic audio-pressure placeholder instance (original sound assets still pending).
- [ ] Build and inspect CI output.

## Phase 2 — content and fidelity
- [x] Initial 400 distinct lines with coverage for darkness, day/night, weather, terrain/biomes, groups, scale tiers, approach behavior, player condition and rare combinations.
- Expand the thought database toward 500–600 lines after in-game repetition testing.
- Add more nuanced fog/foliage visibility and special biome/terrain context only where it can be detected reliably.
- Replace the temporary vanilla heartbeat source with original audio assets.
- Tune fade, easing, cadence and sound curves in-game.

## Phase 3 — test matrix
- surface hostile, underground hostile, hostile on a cliff, tame wolf, allied mob, giant passive herbivore;
- ordinary hostile and hostile AABBs from 4×4 through 20×20;
- one threat, a clustered group of three, and three distant unrelated threats;
- direct view in daylight, dim light, pitch darkness, Night Vision and Blindness;
- opaque wall, tree trunk, dense foliage and weather;
- threat approaches, rushes, stops, dies, leaves range, becomes recognized, then a new threat arrives;
- no duplicate text spam, no sound direction cue, no client-class crash on dedicated server.

## Current known limitations
- The repository was empty when implementation began. This project structure and code are a new baseline, not a port of an existing mod.
- Minecraft/Forge version was not specified in the design brief; Forge 1.20.1 / Java 17 is the initial compatibility assumption.
- No original sound assets were present; the initial audio implementation uses a vanilla placeholder.
