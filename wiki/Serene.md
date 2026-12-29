# Serene

Serenes live in Birch Forest, Old Growth Birch Forest and Silver Birch Forest. They have 10 health and Regeneration IV. A Serene reduces the detection range of monsters within 32 blocks by 60%.

Stand within five blocks of a Serene to receive five minutes of Tranquility. It checks for eligible players every five seconds. The blessing takes one second to cast. After the animation, the Serene needs five minutes to recharge.

Tranquility extends the range reduction to non-player creatures within 100 blocks of the recipient. It also halves the added force of Bowlder punches. Pacification wears off two seconds after leaving a blessed player's range or three seconds after leaving a Serene's range.

## Heart of Tranquility

Drop a Heart of the Sea within three blocks of a Serene and leave it there for five seconds. Each input becomes a reusable Heart of Tranquility. Hold right-click for one second to gain Tranquility for two minutes. The Heart has a five-minute cooldown shared across copies carried by the same player.

Minecraft 1.7.10 has no vanilla Heart of the Sea. The ritual accepts the `heartOfTheSea` ore dictionary entry and registry names listed in `sereneIngredients`. If the pack has no matching item, add an ingredient such as `minecraft:nether_star` to enable the ritual. Ore dictionary entries match their registered metadata, including wildcards. Additional registry names use metadata 0.

With Et Futurum Requiem prismarine, the recipe that produces two Hearts of the Sea accepts only actual hearts with a specific metadata value. Adding a Nether Star to `sereneIngredients` lets the Serene convert it but never adds a recipe for two Nether Stars.

Use `serenes`, `sereneIngredients` and `tranquilityPotionId` in `config/mobrewindsm/mobrewindsm.cfg`. Tranquility defaults to ID 111.
