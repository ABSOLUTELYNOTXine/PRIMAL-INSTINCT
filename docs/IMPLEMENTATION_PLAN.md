# Implementation plan

## Phase 1 — first playable prototype
- [x] Forge 1.20.1 / Java 17 and Windows GitHub Actions.
- [x] 50-block scan and surface filter.
- [x] Hostility independent of hitbox size.
- [x] AABB groups and encounter lifecycle.
- [x] Awareness cache and visual clarity.
- [x] JSON thought database and animated HUD.
- [x] Audio deferred.

## Phase 2 — instinct fidelity pass
- [x] Absurd scale for hostile AABB dimension >20.
- [x] Underground allowlist for Luxtructosaurus only.
- [x] Rare-reaction allowlist and original animated sticker.
- [x] Per-tick AABB movement tracker independent of player motion.
- [x] Per-tick refresh of tracked candidates and target acquisition.
- [x] Urgent thoughts for target acquisition and verified approach.
- [x] Trigger-specific thought context and short encounter-memory grace period.
- [x] 90-second ordinary cooldown and urgent repeat protection.
- [x] Increase text hold by two seconds.
- [x] Separate single, pair and swarm with a maximum pairwise cluster spread.
- [x] Direct/peripheral/outside-view and occluded thought contexts.
- [x] Local block-ray openness rather than biome-based open detection.
- [x] Safe default text migration preserving user edits.
- [x] Add `/p force` client preview command with category and custom-text modes.
- [x] Rebalance AABB size to horizontal footprint plus capped vertical contribution; add the `tall` context.
- [x] Smooth partial-tick HUD tremor and connect its config toggle.
- [x] Give bundled thought lines deliberate leading or trailing ellipses while preserving player-edited wording.
- [x] Replace escalation's brief double-pulse with continuous, low-amplitude HUD sway for the full display.
- [x] Keep urgent/escalation fallbacks in their own event kinds.
- [ ] Build this updated branch.
- [ ] Test live client behavior, especially Luxtructosaurus and movement.

## Phase 3 — in-game tuning
- [ ] Tune approach thresholds against wandering, turning, collisions, knockback and jumping.
- [ ] Test clarity in daylight, torchlight, dark, Night Vision and Blindness.
- [ ] Test open-space detection in forest, plain, cave mouth, ruins and canopy.
- [ ] Test repetition and rare reaction frequency over longer sessions.
- [ ] Expand beyond 484 thoughts only when tests reveal missing cases.

## Note
Alex's Caves registers Luxtructosaurus at 6×8.5 blocks. It is not a >20 test; it is a named cave-boss and rare-reaction exception.
