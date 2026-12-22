# Eaters and Gorgers

Both are underground arthropods. They burrow to move, leave a trail of dust and emerge near their target. While underground they resist ordinary attacks. Explosions within 32 blocks on each axis can still hurt them.

Eaters have 20 health and 2 armor. Their bite deals 6 damage. They can drop coal, redstone, copper, iron, lapis, gold, diamond and emerald ore. Copper requires an ore registered as `oreCopper`. In Dripstone Caves they also have a 5% chance to drop a Sniffer Egg if Et Futurum provides one.

Gorgers have 100 health and 6 armor. They bite for 20 damage or fire four bursts of piercing acid. They drop larger batches of ore and one to five Acidic Bile.

## Acid

Blocking stops the direct damage from a shot. The Acid effect still lasts ten seconds. Every two seconds it damages equipped armor and deals one point of damage plus one for every seven armor points.

Use Acidic Bile on an exposed ore to extract its furnace product. Most ores yield two to five batches. Ancient Debris yields one or two. Lapis, redstone, nether gold and released Invulnerite ore yield an extra ten to sixteen batches. Locked Wrong Deepslate, blocks with inventories, protected blocks and ores with no supported output are left intact.

## Spawning and configuration

Both require zero block light and avoid the Deep Dark. Eaters spawn above Y 0 and below Y 40. Gorgers spawn above Y -20 and below Y 40 after a Wither kill. They require 30 blocks of separation on each axis from other Gorgers. Biomic converts these heights to its own terrain range.

Set `eaters` or `gorgers` to false in `config/mobrewindsm/mobrewindsm.cfg` and restart to disable that mob. The Acid potion uses ID 123 by default.
