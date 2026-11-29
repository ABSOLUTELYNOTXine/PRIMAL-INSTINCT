# Thought content

The active bank is intentionally compact. It replaces the previous 484 descriptive lines with a curated set of short, ambiguous impulses.

## Voice rules
- Thoughts are involuntary reactions, not omniscient observations.
- Prefer fragments, pauses and unfinished lines over complete explanations.
- Leading or trailing `...` is a core rhythm. It should suggest hesitation, interruption, or something the player cannot fully articulate.
- Keep ordinary lines uncertain and non-informational.
- No line may identify a creature, direction, distance, count, size, position or measured behavior.
- Normal awareness creates unease rather than issuing commands.
- Strong commands such as `MOVE.` are reserved for the internal acute state.
- Rare humor belongs only to rare-reaction events.

## Selection
Entries use `id`, `text`, `kind`, `requires`, `prefers`, `forbids`, `weight` and `revision`.
- `opening`: low-intensity unease.
- `urgent`: a sudden instinctive interruption.
- `escalation`: sustained stronger pressure.
- `rare_reaction`: sparse special reaction.
- The `acute` tag is internal only. It is set for a nearby threat that has acquired the player or is rushing. It is never printed to the HUD.

## Config migration
The old v3 bundled bank is kept only as a migration reference. Unchanged old defaults are removed when the new bank loads. If a player edited an old line, the wording is preserved in config with kind `archived_custom`; it is not automatically displayed because the old line may violate the new voice rules.

New defaults continue to merge by ID. Do not overwrite user customizations to entries in the active bank.

`/p force` previews a random active opening thought. `/p force urgent`, `/p force escalation`, `/p force rare`, `/p force boss`, `/p force absurd` and `/p force all` preview active categories. `/p force text <message>` previews arbitrary HUD wording without changing encounter state.
