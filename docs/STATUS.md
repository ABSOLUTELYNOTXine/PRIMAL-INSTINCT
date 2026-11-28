# Current project status

Updated: 2026-11-28

## Active development branch

- Branch: `dev/initial-implementation`
- Target: Minecraft 1.20.1 / Forge 47.4.28 / Java 17
- The target version is the initial project assumption, not a value taken from an existing source tree (the repository was empty at project start).

## Implemented in the current branch

- Forge mod scaffold, client config and GitHub Actions build workflow on the GitHub-hosted `windows-2022` runner.
- Configurable threat scan with a 50-block base radius, crouch bonus and sprint reduction.
- Surface filtering using the terrain heightmap and the full entity AABB.
- Threat classification separated from size; vanilla hostile marker, active aggression, player targeting, and explicit modded entity type overrides.
- Explicit ignored entity type IDs for safe modded giants and other exceptions.
- AABB scale classification using the largest width/depth/height dimension, including the 20-block titanic tier and larger entities.
- Spatial grouping by distance between bounding boxes; massive-threat priority and encounter escalation when a threat appears or grows into a massive tier.
- Temporary gaze-awareness cache separated from encounter recognition state.
- Visual clarity based on line of sight, local brightness, blindness, Night Vision, Darkness, distance and apparent AABB size.
- JSON thought selector with required/preferred/forbidden tags, fallback selection and recent-history protection.
- 400 distinct bundled English thoughts. New default IDs merge into the user's config JSON while existing text edits are preserved.
- Animated client HUD thought renderer.
- Non-directional dynamic heartbeat placeholder with smooth volume/pitch adjustment and fade-out.

## Verification

- Confirmed successful full Gradle build: commit `08834cff3891080a8c336630f480e5c368f7b7ce` (workflow run 18). That successful build predates the final AABB sizing/grouping, modded entity overrides, config JSON merge, and full-AABB surface-filter refinements.
- The latest code at the time of this status update is not yet verified by a completed build. Latest workflow attempts failed before runner assignment: GitHub reported `runner_id: 0`, an empty runner name, and no job steps. This is a runner allocation failure, not compiler output.
- No in-game test has been performed yet. The test matrix in `IMPLEMENTATION_PLAN.md` remains outstanding.

## Remaining work

1. Get a successful CI build for the latest commit and fix any compiler errors it exposes.
2. Test surface filtering, 20×20 and taller AABBs, modded hostile inclusion/exclusion, recognition in darkness, group selection and encounter reset in a real client.
3. Tune radius, recognition gain/fade, HUD animation and pressure volume from in-game feedback.
4. Replace the vanilla Warden heartbeat placeholder and add a separate low-frequency pressure layer when original audio assets are available.
5. Add fog-specific tags only when a reliable fog signal is available; do not treat ordinary rain or night as fog.
6. Expand beyond 400 thoughts after repetition testing shows which situations need more unique lines.

Do not describe the mod as release-ready until the latest code compiles and the in-game test matrix has been exercised.
