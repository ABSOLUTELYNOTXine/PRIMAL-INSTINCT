# Current project status

Updated: 2026-11-29

## Active branch
- `dev/initial-implementation`
- Base commit before this perception pass: `67d8e0d0029c71f04ade80c66333e8405f45ffa3`
- Minecraft 1.20.1 / Forge 47.4.28 / Java 17
- GitHub Actions must use GitHub-hosted Windows 2022.

## Perception pass
- Replaced single-point visibility with nine AABB samples: center plus eight inset corners.
- Sample rays are checked against the active camera frustum and block collision.
- Camera position, look vector, configured FOV and screen aspect ratio are used instead of a fixed broad view-dot threshold.
- Visibility coverage, occlusion, apparent angular size and local brightness contribute to visual clarity.
- Direct center-ray fixation and peripheral visibility are separate.
- Sustained direct focus accumulates recognition; rapid camera rotation damps progress.
- Peripheral exposure has separate short memory and can assist later focus, but cannot independently mark a threat recognized.
- Focus decays quickly after attention is lost. Perception cache uses an 80-tick grace window.
- Awareness now updates before encounter selection on each client tick.
- Ordinary opening thoughts are deferred while every unresolved candidate is directly focused; peripheral or unseen candidates do not hold back the reaction.
- This is a camera-based approximation, not true eye tracking or proof of conscious awareness.

## Thought rewrite
- Retired the previous 484-line descriptive thought bank.
- Replaced it with a curated 46-line set of ambiguous reactions and unfinished impulses.
- Removed location, direction, distance, group-count, scale and explicit movement details from active thought context.
- `MOVE.` and direct variants require the internal acute context: a close threat has acquired the player or is rushing.
- Old unchanged bundled defaults are removed during config migration. User-edited old lines are preserved under `archived_custom`, outside the active selection pool.

## Existing mechanics retained
- Base search radius remains 50 blocks; loaded entities only.
- Hostility and physical size remain independent.
- AABB movement detection remains independent of player motion.
- Ordinary opening cooldown remains 90 seconds.
- Encounter memory remains 10 seconds.
- Urgent per-entity rearm remains 3 seconds with a 1-second global throttle.
- Text hold remains 88 ticks; escalation sway and urgent tremor are unchanged.
- Audio remains entirely out of scope and user-authored.

## Verification
- Source and documentation for this pass have been committed.
- CI build and in-game testing are pending.
- The camera/FOV implementation, recognition timing and actual silence frequency still require client testing.
