package industries.angelic.mobrewindsm.common.gore;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;

final class GoreRewards {

    private static final String[] SLOTS = { "", "diamond", "emerald", "gold", "invulnerite" };
    private static final Block[] blocks = java.util.Arrays
        .copyOf(WrongDeepslate.FREE, WrongDeepslate.FREE.length, Block[].class);
    private static final int[] metadata = new int[blocks.length];

    // Resolve lazily after pack mods have registered their blocks.
    static {
        for (String entry : Config.tunnelGoreOres) {
            try {
                String[] pair = entry.split("=", 2);
                int slot = java.util.Arrays.asList(SLOTS)
                    .indexOf(pair[0].trim());
                if (slot <= 0 || pair.length != 2) throw new IllegalArgumentException();
                String[] parts = pair[1].trim()
                    .split("@", 2);
                int meta = parts.length == 1 ? 0 : Integer.parseInt(parts[1]);
                String[] name = parts[0].split(":", 2);
                if (name.length != 2 || meta < 0 || meta > 15) throw new IllegalArgumentException();
                Block block = GameRegistry.findBlock(name[0], name[1]);
                if (block == null || block == Blocks.air || block instanceof WrongDeepslate slate && slate.tangled)
                    throw new IllegalArgumentException();
                blocks[slot] = block;
                metadata[slot] = meta;
            } catch (IllegalArgumentException invalid) {
                MobRewindSM.LOG.warn("Ignoring invalid Tunnel Gore reward '{}'", entry);
            }
        }
    }

    static void release(World world, int x, int y, int z, int kind) {
        if (kind < 0 || kind >= blocks.length) kind = 0;
        if (!Config.invulnerite && blocks[kind] == WrongDeepslate.FREE[4])
            world.setBlock(x, y, z, WrongDeepslate.FREE[0], 0, 3);
        else world.setBlock(x, y, z, blocks[kind], metadata[kind], 3);
    }

    private GoreRewards() {}
}
