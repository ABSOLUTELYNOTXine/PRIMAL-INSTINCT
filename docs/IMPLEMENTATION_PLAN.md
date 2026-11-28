# Implementation plan

## Phase 1 — first playable prototype
- [x] Establish Forge 1.20.1 / Java 17 project and GitHub-hosted Windows build workflow.
- [x] Add configurable 50-block threat scanning and initial surface filtering (terrain-height heuristic).
- [x] Classify hostility separately from AABB scale, supporting all dimensions up to 20 blocks and retaining detection above that.
- [x] Add spatial AABB-to-AABB clustering and initial encounter lifecycle state.
- [x] Add temporary gaze-awareness cache and darkness/visibility caps.
- [x] Add editable JSON-backed thought database with 400 curated seed lines.
- [x] Add animated HUD thought renderer.
- [x] Keep audio out of the first prototype.
- [x] Restore Forge mod metadata and resource pack metadata.
- [ ] Build the current branch on GitHub Actions.
- [ ] Run the client and complete the first in-game smoke test.

## Phase 2 — content and fidelity
- Expand the thought database toward 500–600 lines after in-game repetition testing.
- Add more nuanced foliage visibility and special terrain context only where it can be detected reliably.
- Tune recognition speed, darkness thresholds, HUD placement, fade, easing and critical vibration from in-game feedback.
- Audio remains deferred until explicitly requested.

## Phase 3 — test matrix
- surface hostile, underground hostile, hostile on a cliff, tame wolf, allied mob, giant passive herbivore;
- ordinary hostile and hostile AABBs from 4×4 through 20×20;
- one threat, a clustered group of three, and three distant unrelated threats;
- direct view in daylight, dim light, pitch darkness, Night Vision and Blindness;
- opaque wall, tree trunk, dense foliage and weather;
- threat approaches, rushes, stops, dies, leaves range, becomes recognized, then a new threat arrives;
- player death, respawn, dimension change and world leave/rejoin;
- no duplicate thought spam and no client-only class loading on a dedicated server.

## Current known limitations
- The repository was empty when implementation began. This project structure and code are a new baseline, not a port of an existing mod.
- Minecraft/Forge version was not specified in the original design brief; Forge 1.20.1 / Java 17 is the initial compatibility assumption.
- The current code still needs a successful latest-branch build and actual client testing.
