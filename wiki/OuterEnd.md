# The outer End

## Roe

Roe hunt players and Endermites in End Barrens and Small End Islands. A Roe calls one to four reinforcements the first time it finds a target. The new arrivals cannot call more. Bites have a 50% chance to inflict Instability for 30 seconds.

On maps with a single Sky biome, Roe need solid ground in the End more than 1,024 blocks from the origin. Vanilla 1.7.10 has no outer islands. A terrain mod or player-built platform can provide the ground.

Each Roe drops one Raw Roe. Smelt it for Cooked Roe, which restores four hunger icons and grants Televitality for 15 seconds. The vanilla furnace uses its usual 200-tick cooking time.

Carry a stack of exactly one Cooked Roe to earn **Touch it, it's ROE!!!** and 20 XP once. Splitting a larger stack works.

Brew Raw Roe into Healing II for 90 seconds of Televitality. Redstone extends it to three minutes. Glowstone dust gives Televitality II for 44 seconds. Gunpowder makes a splash potion.

Instability deals two points of magic damage on a pearl teleport or when eating Et Futurum chorus fruit. Televitality restores seven health after the pearl lands or two on eating chorus fruit. Each additional level adds two points. The pearl hook uses Forge's player teleport event with positive landing damage, so other mods that fire the same event can also trigger it.

Set `roes` to false to disable Roe, their reinforcements and recipes. Match the potion IDs on the client and server. Instability defaults to 108 and Televitality to 107.

## Voidrake

After the Wither dies, Voidrakes can appear in End Barrens and End Highlands. They use the same distance rule as Roe on maps with a single Sky biome. The Wither kill can be in the Overworld.

A Voidrake has 160 health and six armor. It bites, fires three explosive shots, then spends 30 seconds recharging them. During that cooldown it breathes Voidfire at nearby targets or lunges at distant targets. Blocking reduces the direct blast damage from 25 to 10. A blast that hits terrain makes a larger explosion. The explosions respect mobGriefing.

Voidfire deals damage every half second. It can heat End Stone under the victim into Seething Endstone, which hurts creatures standing on it once a second for 20 seconds. Voidrakes are immune to the hot ground. Mining the block yields End Stone.

With `mobGriefing` off, Voidfire still damages its victim but leaves End Stone intact. This also applies to Void Arrows.

Each Voidrake drops four to ten Void Scales. A two-by-two square makes a Block of Void Scale. Craft the block alone to recover the four scales. One scale and four arrows make four Void Arrows. The vanilla bow uses the first valid arrow stack in inventory order. Void Arrows apply four seconds of Voidfire and disappear on hitting a block.

Set `voidrakes` to false to disable the mob and its recipes. The Voidfire potion ID defaults to 106.
