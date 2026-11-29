# Implementation plan

## Phase 1 — first playable prototype
- [x] Forge 1.20.1 / Java 17 and Windows GitHub Actions.
- [x] 50-block scan and surface filter.
- [x] Hostility independent of hitbox size.
- [x] AABB groups and encounter lifecycle.
- [x] JSON thought database and animated HUD.
- [x] Audio deferred.

## Phase 2 — instinct fidelity
- [x] Per-tick AABB movement tracker independent of player motion.
- [x] Per-tick refresh of tracked candidates and target acquisition.
- [x] 90-second ordinary cooldown and urgent repeat protection.
- [x] Separate visual awareness from encounter memory.
- [x] Camera-frustum and multi-point AABB visibility model.
- [x] Direct focus and peripheral exposure tracked separately.
- [x] Camera-turn speed dampens focus accumulation.
- [x] Awareness updates before encounter decisions.
- [x] Replace descriptive thought bank with a compact ambiguous impulse bank.
- [x] Reserve direct `MOVE.` impulses for acute events.
- [x] Preserve user-edited retired thoughts as archived config data.
- [x] Keep the continuous escalation sway and brief urgent tremor.
- [ ] Build this updated branch on Windows 2022.
- [ ] Test actual camera/FOV behavior in-game.

## Phase 3 — in-game tuning
- [ ] Tune fixation dwell for small/far and large/near entities.
- [ ] Test quick camera sweeps, slow pans, direct fixation and peripheral glimpses.
- [ ] Test partial/full block occlusion and entities crossing the screen edge.
- [ ] Test daylight, torchlight, darkness, Night Vision and Blindness.
- [ ] Check false recognition while player is turning quickly.
- [ ] Tune urgent events against wandering, turning, collisions, knockback and jumping.
- [ ] Test repetition and silence over longer sessions.
- [ ] Adjust the thought bank only after real playtesting reveals a missing emotional beat.

## Scope boundary
Audio design, sound assets and sound playback belong to the user. Do not add synthetic audio or substitute text effects for audio.
