# Dangle, Glowin and Gadlisk

## Dangle

Dangles hide among the bamboo in Bamboo Jungle and Bamboo Basin. They wait for a target to approach within four blocks, then give chase. Each bite has a 50% chance to poison its victim for four seconds.

A Dangle drops one to four Dangle Fangs and up to two spider eyes. Craft a fang with eight spider eyes to get eight fermented spider eyes.

The creative inventory has a separate spawn egg for each of the 14 bamboo variants. The original Spawn Dangle egg still produces the standard Dangle. The eggs also work in dispensers and on spawners. They require `spawnEggs` and `dangles` and work independently of Chemical X.

Each variant has bamboo stalks for legs, with leafy branches that move with each leg. The head and jaws pick up the species' colors while keeping the Dangle's eyes and bite visible. HarvestCraft supplies a single shoot sprite, so the legs use its stem and the branches use its leafy top. Resource packs can replace these sprites. If the source mod is absent, the Dangle uses its species color instead.

**Art needed.** The procedural skins for all 14 bamboo variants are temporary. We need an artist to paint species-specific stalks, foliage, faces and jaws. Keep the eyes and teeth readable against the leaves, especially on dark bamboo. Check the artwork from both sides with shaders on and off.

### Growing a Dangle

With Mutant Creatures installed, throw Chemical X at a young bamboo shoot or the soil at its base. One bottle mutates the closest eligible shoot within 1.5 blocks. Direct hits on mobs still work as usual.

The shoot keeps its usual appearance. WAILA shows the mutation and the Dangle variant, and an occasional purple particle rises from the shoot. Leave the plant to grow or use bone meal. At maturity the plant turns into one Dangle of the same species. Breaking the shoot ends the mutation.

Adventura Arcana supports Asper, Fargesia Robusta, Giant Timber, Golden, Moso, Short Tassled, Timor Black, Tropical Blue, Wet Forest and Madake shoots. The nine Plant Mega Pack bamboos can also start as a single planted stalk. These take longer because the stalk must reach its species' full height.

HarvestCraft, Growthcraft, Et Futurum and Biomes O' Plenty bamboo also work. With Biomes O' Plenty, use either a bamboo sapling or a single planted stalk.

Set `dangleMutations` to false to disable this interaction and clear pending mutations. Normal Dangles keep their original appearance and spawning rules.

## Glowin

Glowins live in Roofed Forest, Dark Forest and Black Forest. Feed one glowstone dust to tame it. Each attempt has a one in three chance to succeed. More dust restores four health. Right-click with an empty hand to switch between staying and following.

A Glowin grants Night Vision to nearby creatures and highlights their outlines through walls. The outline requires framebuffer and shader support. Angelica dynamic lights also let a Glowin light up its surroundings.

## Gadlisk

After a Wither kill, Gadlisks appear in swamps and Murky Marshlands. They fly after players and villagers. Each bite has a 50% chance to inflict Contagion for 15 seconds.

Every ten seconds a Gadlisk has a 25% chance to leave a toxic cloud. The cloud lasts ten seconds. Every two seconds it inflicts Poison, Venom, Blindness or Weakness on creatures within two blocks.

* Venom deals damage every half second while the victim is above 60% health. Below that threshold it only deals damage if the victim is also poisoned.
* Contagion deals damage every 1.5 seconds. Each additional qualifying debuff adds one damage, or half a point for players. Nearby creatures have a 50% chance per pulse to catch it for three quarters of the remaining duration, one level weaker down to level I.

## Configuration

Use `dangles`, `glowins` and `gadlisks` in `config/mobrewindsm/mobrewindsm.cfg`. Restart after changing them. Contagion and Venom use potion IDs 126 and 127 by default. The client and server must agree on these IDs.

## Viruleon

Viruleons spawn under cover in deserts and badlands once the Wither has been defeated. A Viruleon keeps others from spawning in a 100-block cube around it. It has 100 health and eight armor.

The bite deals five damage. Every three seconds at close range it has a 50% chance to start a tail strike. The stinger slows everything in its path and deals eight damage per hit. Blocking stops the damage from the stinger but leaves the slow in place. Successful attacks have a 50% chance to apply Venom II for ten seconds.

Viruleons drop one or two Venom Sacks. Use one to coat a tool or weapon in the Workshop. The coating lasts 250 hits, each with a 25% chance to apply Venom for five seconds to a target susceptible to poison. Disable `viruleons` to turn off the mob and coating.
