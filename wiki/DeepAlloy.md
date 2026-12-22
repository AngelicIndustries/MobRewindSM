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
