# Semi-Living armor

Craft the set with 15 Semi Living Flesh from the [Grave Construct](GraveConstruct.md) and nine Rotten Flesh. Repair individual pieces with Semi Living Flesh at an anvil.

Each piece gives 1 armor, subtracts 3 armor and lowers maximum health by 1. Armor stops at zero. A full set leaves you with eight hearts and no armor protection before buffs.

## Recipes

F is Semi Living Flesh, R is Rotten Flesh and a dot is an empty slot.

```
Maw     Body    Legs    Claws
RFR     F.F     FFF     R.R
F.F     FRF     R.R     F.F
...     RFR     F.F     ...
```

## Abilities

| Piece | Effect |
| --- | --- |
| Maw | Clears Hunger twice a second. Finishing food grants Regeneration III for five seconds. |
| Body | Hitting a target scatters one to three pieces of Healing Flesh. Right-click one within 20 seconds to recover three hearts. The Body has a ten-second cooldown. |
| Legs | Grants Speed III at full health and Speed V while hurt. |
| Claws | Prevents fall damage. Double-tap forward within six ticks while on the ground to leap. Aim upward for more height. The leap has a ten-second cooldown. |

## Full set

* A melee hit triggers a bite seven ticks into the attack. Keep facing the target. The bite deals twice your attack damage. An unblocked bite worth at least five damage grants Regeneration II for 1.5 seconds.
* A ranged hit fires two spikes in the direction you aim, on ticks 11 and 20. Each spike deals six damage. A hit grants Resistance I for five seconds.

The two attacks share a cooldown. A bite starts a one-second cooldown and a volley starts a 1.5-second cooldown.

## Configuration

Set `general.semiLivingArmor=false` in `config/mobrewindsm/mobrewindsm.cfg` and restart to disable the recipes, abilities and penalties. Existing pieces stay in saves. Semi Living Flesh remains available for [Invulnerite templates](Invulnerite.md#upgrade-template).
