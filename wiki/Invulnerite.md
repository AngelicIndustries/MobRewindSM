# Invulnerite

Mine the Invulnerite ore in a [Tunnel Gore chamber](TunnelGore.md) with a diamond pickaxe or better. Nine nuggets make one chunk. You can craft a chunk back into nine nuggets.

## Upgrade template

Defeat the [Grave Construct](GraveConstruct.md) for Semi Living Flesh. Craft a Blank Template in a 3x3 grid.

| Left | Center | Right |
| --- | --- | --- |
| Semi Living Flesh | Polished Deepslate | Semi Living Flesh |
| Rotten Flesh | Bone Block | Rotten Flesh |
| | Polished Deepslate | |

Combine the Blank Template, one Invulnerite Nugget and one Netherite Ingot in any order to make an Invulnerite Upgrade Template. Each upgrade uses one template.

If Et Futurum Requiem's ingredients are unavailable, use stone bricks for polished deepslate, a diamond for the ingot and a Bone Block crafted from nine bone meal.

If Breachers or Grave Constructs are disabled, craft the upgrade template directly with this recipe.

| Left | Center | Right |
| --- | --- | --- |
| Fermented Spider Eye | Invulnerite Nugget | Fermented Spider Eye |
| Rotten Flesh | Bone | Rotten Flesh |
| | Stone Bricks | |

## Equipment

Combine the template, an Invulnerite Chunk and a piece of equipment in any order in a crafting grid. Use Et Futurum Requiem's Netherite equipment when available. Otherwise use diamond equipment. Each upgrade costs ten nuggets in total.

You can upgrade a sword, axe, pickaxe, shovel, hoe, helmet, chestplate, leggings or boots. The result is unbreakable and keeps the original name, enchantments and other item tags. Dropped tools, swords and nuggets survive fire and lava.

The helmet, chestplate, leggings and boots give 4, 9, 7 and 4 armor respectively. Each piece adds 10% knockback resistance. Minecraft 1.7.10 uses its own armor calculation and has no armor toughness attribute.

## Configuration

Edit the general section of `config/mobrewindsm/mobrewindsm.cfg` and restart. Both switches default to true.

* Set `invulneriteArmor=false` to hide the four armor pieces from creative and remove their upgrades. Tools, swords and ore stay available.
* Set `invulnerite=false` to hide all Invulnerite items and blocks from creative and disable the recipes and nugget drops. New vaults use Wrong Deepslate in the three Invulnerite slots. A custom replacement in `tunnelGoreOres` still works, including in existing guarded chambers.

Both settings preserve equipment already in saves. Existing ore blocks stay in place. Mining them with the metal disabled yields Cobbled Wrong Deepslate.
