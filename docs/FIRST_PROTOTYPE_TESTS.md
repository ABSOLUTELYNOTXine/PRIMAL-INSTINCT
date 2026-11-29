# In-game test matrix

Audio remains out of scope. These tests must be performed in the actual client; compilation alone does not verify perception.

## Perception and recognition
1. Put a hostile in front of the player and hold the crosshair on it. Recognition should accumulate over sustained direct focus.
2. Sweep the camera quickly across the same hostile. A brief pass must not count as full recognition.
3. Slowly pan across it. Focus should accumulate more slowly than during a stable hold.
4. Keep the hostile in the peripheral field without centering it. Peripheral exposure may rise, but recognition must not complete.
5. Let a peripheral glimpse happen, then center the hostile. The prior glimpse should modestly accelerate recognition.
6. Hold direct focus on every unresolved candidate from the moment it is detected. The ordinary opening thought should wait while recognition accumulates.
7. Keep looking until recognition completes. The encounter should not emit a redundant opening thought.
8. Look away before recognition completes. An ambiguous opening reaction should then be allowed.
9. Keep one additional candidate unseen while directly focusing another. The unseen candidate should not be hidden by the focus deferral rule.
10. Put the hostile fully behind the camera. It must not be recognized.
11. Put only part of its AABB within the camera frustum. Visibility should be partial, not a binary center-point result.
12. Hide most of the hostile behind a wall, leaving a small part visible. Visibility confidence should be reduced.
13. Fully block the hostile with opaque blocks. No visual recognition should accumulate.
14. Repeat with a small hostile at long range and a large hostile at the same range. Apparent size should affect recognition time.

## Light and effects
- Test daylight, torchlight, low light, deep darkness, Night Vision and Blindness.
- In darkness, a silhouette impression may occur but full recognition should not.
- Blindness must prevent recognition even if the geometry is in view.
- Night Vision should restore visual clarity.

## Urgent events
1. Let a hostile acquire the player as target. An urgent thought should bypass the ordinary 90-second cooldown.
2. Let a hostile approach through sustained AABB translation while the player stands still.
3. Walk toward a stationary mob. No approach event should appear.
4. Test wandering, side-to-side movement, collisions, knockback, jumping and turning.
5. Confirm `MOVE.` is only selected for the internal acute context, not every urgent event.
6. Confirm one active episode does not repeat every scan and that the global throttle coalesces bursts.

## Thought behavior
- Confirm the active bank contains no entity names, locations, directions, distances, counts, scale descriptions or measured movement reports.
- Confirm normal encounters can remain silent.
- Confirm urgent/escalation messages use their own event kinds and never fall back to opening lines.
- Play for 20 minutes and note repetition, incorrect timing and cases where the text explains too much.

## Existing mechanics
- Verify ordinary opening cooldown and 10-second encounter memory.
- Verify 14-block maximum pairwise group spread.
- Verify Luxtructosaurus exception and rare reaction.
- Verify absurd-size reaction only after hostility is established.
- Check HUD timing at 30, 60 and 144 FPS; confirm escalation sway remains smooth and the vibration config disables both motion styles.

## Force-preview command
- `/p force` previews an active opening thought.
- `/p force rare`, `/p force boss`, `/p force absurd` preview rare reactions.
- `/p force urgent` and `/p force escalation` preview event categories.
- `/p force all` previews active thoughts only; archived custom text is excluded.
- `/p force text <message>` previews custom HUD text without changing encounter state.
