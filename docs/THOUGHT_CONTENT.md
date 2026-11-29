# Thought content

The bundled database contains **484 unique English thoughts**. Entries have ID, text, kind, required/preferred/forbidden tags, weight and revision.

## Context families
- structure: single, pair, swarm, crowded, surrounded;
- distance and scale: far, medium, close, critical, large, massive, colossal, titanic, absurd_scale, tall;
- behavior: hunting, stalking, approaching, rushing;
- position and view: above, below, behind, in_view, peripheral, outside_view, occluded;
- clarity: dark, dim, silhouette, clear_view, blind, uncertain;
- environment: day, night, rain, storm, thunder, forest, open, snowy, swamp, desert;
- player state: vulnerable, sprinting, sneaking;
- rare cases: rare_boss and rare_reaction.

`requires` must all match; `prefers` improves ranking; `forbids` rejects incompatible scenes. Recent IDs are protected from immediate repetition. Urgent and escalation kinds each have a low-priority generic fallback, and event selection never substitutes an opening thought for another kind.

Do not add fog, sound-detection or exact positional claims until code can support them. Do not phrase a creature as moving, approaching, following or keeping pace unless the corresponding context is measured.


`/p force` is the local client preview command; `/p force text <message>` previews arbitrary wording without changing encounter state.


## Punctuation and delivery
Ellipses are a core part of the voice: most lines should hesitate at the beginning or trail off at the end. Use them to leave a thought unfinished, not to add random decoration. Preserve deliberate pauses already written inside a line. Escalation presentation is a continuous, subtle sway; the text should feel unsettled without becoming difficult to read.
