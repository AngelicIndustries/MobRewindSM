package industries.angelic.mobrewindsm.common.gore;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class GoreMining {

    // The original markers are hidden 20-tick effects. Only the first Gore that notices a strike consumes it.
    private static final Map<EntityPlayer, Integer> strikes = new WeakHashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void broken(BlockEvent.BreakEvent event) {
        EntityPlayer miner = event.getPlayer();
        if (event.world.isRemote || miner == null) return;
        if (!noticed(event.block, event.blockMetadata) && event.world.rand.nextDouble() >= .15) return;
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(event.x, event.y, event.z, event.x, event.y, event.z)
            .expand(125, 125, 125);
        if (event.world.getEntitiesWithinAABB(TunnelGore.class, box)
            .isEmpty()) return;
        strikes.put(miner, miner.ticksExisted + 20);
    }

    static boolean consume(EntityPlayer miner) {
        Integer until = strikes.remove(miner);
        return until != null && miner.ticksExisted < until;
    }

    private static boolean noticed(Block block, int meta) {
        if (block == Blocks.lit_redstone_ore) return true;
        if (block instanceof WrongDeepslate slate) return slate.kind >= 1 && slate.kind <= 3;
        ItemStack stack = new ItemStack(block, 1, meta);
        if (stack.getItem() == null) return false;
        for (int id : OreDictionary.getOreIDs(stack)) {
            switch (OreDictionary.getOreName(id)) {
                case "oreGold", "oreDiamond", "oreEmerald", "oreRedstone", "oreIron", "oreLapis" -> {
                    return true;
                }
            }
        }
        return false;
    }
}
