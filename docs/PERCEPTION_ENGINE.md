# Perception Engine

## Purpose
Estimate what the rendered Minecraft camera can visually expose to the player and whether the player has held attention on a candidate long enough for recognition. This is not biological eye tracking and cannot prove conscious awareness.

## Camera model
- Use the active rendered camera position and look vector, so first-person and third-person camera placement are represented.
- Read the configured vertical FOV and framebuffer aspect ratio.
- Derive horizontal and vertical frustum limits from that FOV.
- Add a small angular tolerance to avoid hard edge flicker.

## Visibility model
Each candidate AABB is sampled at nine points: center and eight inset corners. Samples outside the camera frustum are discarded before ray tests. Remaining points are ray-tested to the camera against block collision.

The model tracks:
- visible sample coverage;
- occlusion of points within the camera frustum;
- apparent angular size;
- local block brightness;
- direct center-ray intersection;
- peripheral-only visibility.

A direct fixation requires the center camera ray to intersect the AABB and a clear block ray to the intersection. A candidate can be partially visible or peripheral without being directly focused.

## Attention and memory
`AwarenessTracker` maintains separate values per entity:
- `focusProgress`: accumulated sustained direct fixation;
- `peripheralExposure`: short-lived peripheral exposure that can modestly assist later direct focus;
- `lastSeenTick`: expiry anchor.

Camera angular movement is measured between client ticks. Rapid camera turns reduce focus gain, preventing a fast camera sweep from being treated like a deliberate look. Peripheral exposure never independently marks a candidate recognized.

When all unresolved candidates are directly focused, the ordinary opening signal is deferred. If the player recognizes them, the encounter stays quiet; if focus leaves before recognition, the instinct can react. An unresolved candidate that is outside direct focus still permits an ordinary ambiguous response. Urgent and rare events are not blocked by this rule.

Recognition requires focus progress of at least 0.92 and sufficient visual clarity. Blindness blocks recognition. Low light and Darkness cap maximum recognition progress, allowing uncertainty without false certainty. Focus decays quickly when direct fixation is lost. The awareness cache keeps an 80-tick grace period; encounter recognition is stored separately by `EncounterManager`.

## Update order
On each client tick:
1. Refresh or scan threat candidates.
2. Update measured entity movement.
3. Update visual perception and recognition.
4. Build encounter signals from the current perception state.
5. Select an ambiguous thought and render it.

## Limits
- The API exposes camera orientation, not eye gaze.
- The model does not inspect rendered pixels, texture contrast, animation detail or the player's cognitive state.
- Frustum projection and sample rays are an approximation of visible screen coverage.
- In-game testing is required to tune dwell time, sample weighting, FOV edge behavior and performance.
