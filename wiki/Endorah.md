# Endorah

Build the following shape standing upright along either horizontal axis. On Easy, Normal or Hard, the completed structure summons one Endorah and consumes the seven blocks. On Peaceful, all seven blocks stay in place.

```text
Head    Head    Head
Scale   Beacon  Scale
        Scale
```

Each Scale is a Block of Void Scale made from four [Voidrake scales](OuterEnd.md). Craft each Dragon Head with a Wither Skeleton skull in the middle, three Void Scales across the top, one on each side and one in the bottom left. The Dragon Heads also open and close their jaws while powered by redstone.

## The fight

* The body has 1,000 health. It charges distant targets and sends out a pulse at close range. A pulse gives 15 seconds of Levitation and 20 seconds of Slow Falling. Et Futurum supplies Levitation when available.
* The main head has 500 health. It takes no damage while either side head survives.
* The melee head has 150 health. It bites at close range and releases energy jaws at a distance. A successful unblocked bite heals the boss. Blocking a bite reduces damage and disables the blocking item for ten seconds.
* The ranged head has 150 health. It fires explosive blasts and volleys of bullets.
* A missing side head regrows after 33 seconds. During that time the main head can use its attacks.

Destroy the two side heads and kill the main head before either regrows to collapse the body. Killing the body first releases each surviving head as an independent flying enemy. The flying main head has 400 health and the flying side heads have 150 each. A standalone head egg also creates a flying head.

Use `endorah` to disable the boss, heads, projectiles and ritual. Crafting the heads and summoning the boss in survival also require `voidrakes`. The fallback Levitation ID is 95 and Slow Falling uses 94. The ritual works in any dimension.
