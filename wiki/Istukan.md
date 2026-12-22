# Istukan

An Istukan is a nine-block-tall stone figure with 160 health. You can summon one with an egg or build one using a [Heart of Tranquility](Serene.md#heart-of-tranquility).

## Building the statue

Surround one chiseled stone brick with eight smooth stone blocks to craft a Heart-Socketed Stone. Without Et Futurum smooth stone, use regular stone.

Build the following shape facing south, toward positive Z. The head is a solid three-by-three-by-three cube. Both rows behind its front face are solid stone. Center the head over the neck. From the neck down the body is one block thick.

```text
 CSC
 SSS
 S_S
  S
SSSSS
SSHSS
 SSS
 S S
 S S
```

* `S` is stone.
* `C` is chiseled stone brick.
* `_` is a stone slab.
* `H` is Heart-Socketed Stone.

Right-click the socket with a Heart of Tranquility. A complete statue becomes an Istukan. Only the blocks shown and the solid back of the head are consumed. If the shape is wrong the socket lights up and emits angry particles. Break it to recover the heart.

## Casting

After six seconds the Istukan waits for a player within 16 blocks on each axis. It casts for nearly seven seconds and releases the effect on tick 110. The next cast can start about seven and a half minutes later.

A cast has an equal chance to bless or curse the group. Each player in range rolls a separate effect from the chosen column. Effects last 15 minutes. Milk cannot remove curses or Divine Barrier.

| Chance | Blessing | Curse |
| --- | --- | --- |
| 25% | Tranquility reduces nearby creatures' detection range. | Harm inflicts Wither on nearby animals. |
| 25% | Builder prevents fall damage. | Drowning drains air and deals damage underwater. |
| 25% | Giver grants Regeneration to nearby creatures. | Undeath sets you on fire in sunlight. |
| 12.5% | Gilded Touch gives a 4% chance of extra gold when mining. | Lightning starts a thunderstorm and attracts lightning outdoors in wet weather. |
| 12.5% | Divine Barrier absorbs five hits. After the first hit the remaining charges last until used. | Mindburn hurts you when you collect experience orbs. |

Gilded Touch usually drops a gold nugget. The rare drop is raw gold from Et Futurum or a gold ingot if raw gold is unavailable.

Set `istukans` to false to disable the mob, ritual and its effects. The socket recipe also requires `serenes`. The nine new potion IDs default to 96 through 104. Tranquility shares its ID with the Serene.
