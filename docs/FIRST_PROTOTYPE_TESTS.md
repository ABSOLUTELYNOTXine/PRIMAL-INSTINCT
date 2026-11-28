# First prototype — in-game smoke test

This checklist is for the first client build. Audio is not part of this prototype.

## Launch and basic trigger

1. Build with Java 17 using `gradle build`.
2. Launch the development client using `gradle runClient`.
3. Create or enter a surface world and wait for the world to finish loading.
4. Spawn a hostile mob within 50 blocks. A single short internal thought should appear in the HUD.
5. Keep the same mob nearby. Ordinary thoughts must not repeat every scan interval.
6. Move far enough away for the encounter to end, then approach a new hostile mob. A new thought should be possible.

## Visual awareness

1. Put a hostile mob in a well-lit open area.
2. Look directly at its bounding box. Awareness should progress and eventually mark it recognized.
3. Turn away before recognition. Progress should cool down rather than immediately resetting.
4. Repeat in very low light. The player may sense a silhouette, but must not fully recognize it while the light cap is active.
5. Add a nearby light source. Recognition should then be possible.
6. Repeat with Night Vision and Blindness.

## Obstruction and terrain

1. Put an opaque wall between the player and a hostile mob. Looking toward the mob through the wall must not increase awareness.
2. Put a hostile mob under a tree canopy. It should remain a surface candidate; leaves must not be treated as a cave roof.
3. Put a hostile mob deep underground. It should not trigger the surface instinct.
4. Put a hostile mob on a cliff or elevated surface. It should remain eligible.

## Size and compatibility

1. Test ordinary hostiles and modded hostiles with AABBs around 4×4, 8×8, 12×12 and 20×20.
2. For a modded entity that is not recognized through standard hostility, add its entity ID to `additionalThreatEntityTypes` in `config/primal_instinct-client.toml`.
3. Add a passive giant entity ID to `ignoredEntityTypes`. It must not trigger warnings.
4. Verify a large passive herbivore is not treated as hostile merely because its AABB is huge.

## Groups and resets

1. Place three hostile mobs within a 14-block cluster. They should be treated as one group.
2. Place three hostiles far apart. They should not automatically be described as one swarm.
3. Verify the largest hostile group takes priority over ordinary singles.
4. Test death, respawn, dimension change and rejoining a world. Old encounter state must not leak into the new session.

## What to report

For every failure, include:
- the exact test setup and approximate distance;
- time of day and local lighting;
- entity ID and approximate AABB dimensions;
- whether a block or terrain feature was between player and entity;
- latest `latest.log` and crash report, if present.
