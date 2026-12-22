# Trawlers

Kill a Wither to unlock Trawlers in that dimension. The mod starts tracking kills when installed. Trawlers spawn alone in Mesa, Mesa (Bryce), Badlands Balconies, Mesa Monuments and Carving Creaks above Y 60, with no other Trawler within 60 blocks on each axis. The spawn egg and `/summon mobrewindsm.trawler` bypass the unlock.

## Fighting a Trawler

A Trawler has 160 health and 4 armor. Its closed shell halves incoming damage. It checks for a target within 16 blocks every five seconds. When its jaws open, you have 105 ticks to attack or get out of the way. The shell loses its damage reduction during the windup and charge.

A charge lasts up to six seconds and deals 38 base damage to its target. Blocking reduces that to 20 before normal blocking and armor calculations. A hit interrupts blocking and puts that item type on a 15-second blocking cooldown. Other creatures in the way take 6 damage. With AnExtraTouch installed, the growl shakes the camera within 20 blocks, the roar within 32 and the charge within 15. Custom sound rules take precedence.

For **Grab That!**, put lit TNT in its path. Time the four-second fuse so the TNT is still live when the Trawler charges. Once swallowed, the TNT kills it after three seconds and leaves the terrain intact. The Trawler drops one or two shells. Players within 50 blocks on each axis earn **Grab That!** and 20 XP on their first such kill.

## Workshop

Craft a Workshop with three leather across the top, a crafting table between two planks in the middle and three iron ingots across the bottom.

Put a shell in the left slot and armor in the right slot. Press **Apply**. Each coating lasts 1,000 hits. A hit grants Defence Boost II and Armor Crumbling Immunity for four seconds. Defence Boost II increases armor by 40%, capped at 20 armor in 1.7.10.

## Crushing Pauldron

The Pauldron gives 4 armor and 30% knockback resistance. Sprinting grants 8 extra armor and deals 4 damage to nearby creatures. Watch out for livestock.

| Left | Center | Right |
| --- | --- | --- |
| Trawler Shell | Trawler Shell | |
| Trawler Shell | Trawler Shell | Leather |
| | Leather | Dragger Silk |

Get Dragger Silk from [Draggers](Draggers.md). You can also use silk in the Workshop to repair low-tier gear.

## Configuration

In `config/mobrewindsm/mobrewindsm.cfg`, set `general.trawlers` to `false` and restart to disable spawning and the egg. Existing Trawlers are removed when loaded. The Workshop and equipment remain available.

The default potion IDs are 118 for Defence Boost, 119 for Armor Crumbling Immunity and 120 for Pauldron Armor Boost. Keep the client and server IDs in sync.
