# Instinct voice and future direction

## Voice rules
- A thought is an involuntary reaction, not a description of a creature.
- Use fragments, interruptions, hesitation and deliberate ellipses.
- Normal thoughts should sound like unease or a bodily impression, not a command channel.
- Short imperatives such as `MOVE.` are rare and require a genuinely acute internal state.
- Escalation should feel heavier and more persistent, not like a report of a new target.
- Rare humor belongs only to rare-reaction events.
- Silence is a valid and important outcome. Candidate detection does not guarantee text.

## Examples of the intended register
- `... Something's off.`
- `The air feels heavier there...`
- `... Too quiet.`
- `Not right... not quite.`
- `MOVE.`
- `... No. No.`

The active bank is a small curated set, not a phrase-count goal. Do not expand it to hundreds of variants. Revise the entire voice only when playtesting shows a clear mismatch.

## Presentation
- Normal thoughts appear and settle without vibration.
- Urgent thoughts use a brief damped tremor across the full line.
- Escalation uses a continuous, slow, low-amplitude sway for the full visible lifetime.
- Leading/trailing ellipses are part of the delivery rhythm, not random decoration.

## Audio boundary
Audio, music, sound assets, sound playback and sound design are fully user-authored. Do not generate or implement audio, and do not replace the user's audio direction with more HUD messages or visual noise. Code may later expose semantic state/events for the user's audio layer, but only when explicitly requested.

## Explicitly out of scope
- No coordinates, exact counts, entity IDs, entity names, health bars, outlines, directional markers or through-wall awareness.
- No literal eye tracking claims.
- No constant screen shake, heartbeat overlay, synthetic audio or frequent meme reactions.
