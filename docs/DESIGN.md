# Primal Instinct — Design

## Fantasy and boundaries
Primal Instinct is an instinctive warning system, not an enemy scanner. Its output should feel like an involuntary reaction that arrives before the player has fully understood why. It must not explain the danger, identify a target, or give tactical information.

The implementation scope is perception logic, event timing, memory and HUD presentation. Audio is entirely user-authored and out of scope.

Never expose coordinates, exact counts, entity IDs or names, health bars, outlines, through-wall highlights, distances, directions or enemy-radar behavior.

## Threat search and classification
- Base radius is 50 blocks.
- Search loaded entities only; never force-load chunks.
- World discovery scans are periodic. Already tracked candidates refresh from live entity state every client tick.
- Surface filtering uses terrain height and the complete AABB, not `canSeeSky` alone.
- Deep underground entities are filtered except explicit IDs in the underground allowlist.
- Hostility and size are independent. Hostile markers, active aggression, targeting the player or explicit registry-ID overrides can establish hostility. Tame creatures, allies and ignored IDs are excluded.
- Size alone never establishes hostility.
- Effective scale uses `sqrt(width × depth)` and capped vertical contribution `min(height × 0.65, horizontal × 2.5)`. Large starts at 1.5, Massive at 3, Colossal at 6, Titanic at 11 and Absurd above 20.

## Perception model
The perception model approximates what the rendered camera can show. It is not biological eye tracking and cannot know what the player consciously noticed.

For each candidate:
1. Use the active rendered camera position and look vector, plus configured FOV and screen aspect ratio.
2. Sample the AABB center and eight inset corners.
3. Project sample directions against the camera frustum and ray-test visible samples against block collision.
4. Estimate visible coverage, occlusion, apparent angular size and local brightness.
5. Track direct center-ray fixation separately from peripheral visibility.
6. Accumulate direct-focus confidence over time. Fast camera movement damps the gain; a brief sweep across a creature should not count as recognition.
7. Store peripheral exposure separately. A peripheral glimpse can make later focused recognition faster, but cannot by itself mark the creature recognized.
8. Decay focus quickly after the player looks away. Perception memory has an 80-tick grace window; encounter recognition is separate.

Ordinary opening thoughts are held back when all unresolved candidates are currently under direct camera focus. This gives the player a chance to recognize what is already on screen instead of having the HUD narrate it. A candidate that remains unseen or only peripheral does not suppress the instinct response. Urgent and rare events can still interrupt.

## Movement and urgent events
Approach is not inferred from shrinking player-to-entity distance. The movement tracker stores the previous entity AABB and player's position, then measures entity hitbox translation toward that previous player position. Multiple aligned samples are required.

When the player walks toward a stationary mob, the mob's AABB does not translate and no approach event occurs. Target acquisition and sustained approach can interrupt the ordinary cooldown.

Urgent events remain coalesced and rearm after an inactive period. Strong impulse wording is selected only when the internal `acute` context is true; the HUD never describes the measured movement or target state.

## Encounter state
One opening thought is allowed per unresolved encounter, subject to a 90-second global cooldown. Encounter recognition and rare-reaction state survive up to 200 ticks (10 seconds) without tracked threats. A longer absence ends the encounter; changing player or world clears all state.

## Thoughts
The previous 484-line bank is retired. The new active bank is a small curated set of short, ambiguous reactions with intentional leading or trailing ellipses.

- Normal thoughts create unease, not tactical instructions.
- Urgent thoughts are short impulses.
- `MOVE.` and direct commands require an acute event, not ordinary candidate detection.
- Escalation should feel like a change in internal pressure, not a report that a larger or closer creature appeared.
- No thought may reveal position, direction, distance, count, size or measured action.
- Rare humor belongs only to rare-reaction events.

Old default lines are removed during config migration. User-edited old lines are retained as archived custom text so edits are not silently destroyed, but they are not part of the active selection pool.

## HUD and performance
Text hold is 88 ticks (4.4 seconds). Normal thoughts remain still. Urgent thoughts receive a brief damped whole-line tremor. Escalation text receives a continuous, low-amplitude horizontal and vertical sway for its full visible lifetime.

World discovery scans remain periodic. Perception tracking runs each client tick only for already tracked candidates. FOV checks happen before block-ray tests so samples outside the camera frustum do not spend raycast work. JSON is parsed on load.
