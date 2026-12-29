# Deep Alloy

Combine a Resisteel Ingot, Warden Vein, Echo Shard and Acidic Bile for two Deep Alloy Ingots. Tools use Echo Shards as handles. Armor uses Sculk Catalysts as well as ingots.

* A kill repairs each worn armor piece and the held tool or sword by three or four points.
* Each worn piece grants one level of Warden's Might during Blindness. Each level adds three maximum health and 20% attack damage.
* Breaking blocks with Deep Alloy gear grants 0-1 experience plus Fortune. Tilling grass or dirt grants 1-2 plus Fortune.
* Critical sword hits have a 33% chance to send a sonic boom six blocks forward. The boom bypasses armor and skips the user's pets.
* Coat damageable gear with a Warden Vein in the Workshop. The next 1500 kills repair it while held or worn. This stacks with Deep Alloy repairs.

## Pack setup

Minecraft 1.7.10 does not supply Wardens, Echo Shards or Sculk Catalysts. Set wardenSources to entity registry names for a drop of 1-3 veins. Use echoShards and sculkCatalysts for item registry names. The ore dictionary names shardEcho, echoShard and sculkCatalyst also work. Without a provider, the corresponding recipes stay unavailable. Use deepAlloy to disable the set and coating.

MCLib loads the sonic boom and sculk soul frames from the Minecraft 1.20.4 client jar. Armor toughness has no vanilla 1.7.10 attribute.

## Echo Shard recipe

Surround a Warden Vein with eight amethyst shards to make eight Echo Shards. Set `general.echoShardOutput` in `config/mobrewindsm/mobrewindsm.cfg` and restart.

* `auto` first checks `etfuturum:echo_shard`, then `minecraft:echo_shard`. Next it checks the Ore Dictionary entries `shardEcho` and `echoShard` for a concrete item named `echo_shard` or `echoShard`. The first match wins. Without a match the recipe stays disabled.
* `modid:item` selects an explicit output, for example `nova_craft:echo_shard`. A missing item or one that cannot stack to eight disables the recipe and logs a warning.
* `off` disables just this recipe.

Use `echoShards` to accept substitutes in Deep Alloy ingots and tool handles. Adding an item there never makes it a recipe output. To use a custom shard for both purposes, put its registry name in both settings.
