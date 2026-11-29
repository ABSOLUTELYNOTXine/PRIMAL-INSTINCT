# Instinct voice and future direction

## Voice rules
- A thought is an involuntary reaction, not an omniscient description of a creature.
- Prefer fragments, interruptions, hesitation and occasional ellipses over complete explanatory sentences.
- Keep claims tied to measured context. "It is closing in" requires tracked AABB movement; "it noticed me" requires the targeting state.
- Normal awareness should create unease, not issue tactical commands.
- Urgent thoughts may interrupt with a short command. Escalation should feel heavier, not merely louder.
- Rare humor belongs only to rare reactions, not the everyday thought pool.

The current bank contains 484 distinct text entries.

## Implemented in this pass
- Rewrote the bundled thought bank in this voice and removed unmeasured sound/movement claims.
- Normal thoughts appear and settle without vibration.
- Urgent thoughts use a brief damped tremor across the full line.
- Escalation uses a stronger, short double-pulse.
- Replaced the reaction sticker with a seven-frame original character animation.

## Ideas for later testing
1. **A thought before the thought.** In a small number of uncertain encounters, begin with a very short fragment such as "Wait..." before the full thought. Only use it when a second, stronger signal actually arrives; never create a permanent alert loop.
2. **Residual unease.** After a threat leaves the scan area, sometimes leave a faint, short afterthought. It should not reveal the creature's location or claim it is still nearby.
3. **Event-specific thought selection.** Urgent and escalation thoughts must never be replaced by an unrelated opening line; each event kind has a low-priority generic fallback.
4. **Recognition changing the thought.** Let the first impression be vague, then allow a later, stronger impression only when the player's view or the threat state genuinely changes. Avoid repeating the same sentence with extra punctuation.
5. **Situation contrast.** Use the mismatch between a calm setting and a dangerous presence: daylight that does not feel safe, open ground with no cover, or a familiar-looking silhouette that does not quite fit.
6. **A memory of pressure.** Within one encounter, shift from uncertainty to recognition to urgency, while keeping the 90-second ordinary cooldown and urgent repeat protection.

## Explicitly out of scope for this pass
- No audio.
- No coordinates, exact counts, health bars, outlines, directional markers or through-wall awareness.
- No constant screen shake, heartbeat overlay or frequent meme reactions.
