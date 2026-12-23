package industries.angelic.mobrewindsm.compat;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.common.wild.BambooKind;
import industries.angelic.mobrewindsm.common.wild.MutatedShoot;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

public final class BambooWaila implements IWailaDataProvider {

    public static void register(IWailaRegistrar registrar) {
        registrar.registerBodyProvider(new BambooWaila(), Block.class);
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        BambooKind kind = BambooKind.plant(accessor.getBlock(), accessor.getMetadata());
        if (kind == null) return lines;
        MovingObjectPosition hit = accessor.getPosition();
        World world = accessor.getWorld();
        int y = hit.blockY;
        while (y > 0 && world.getBlock(hit.blockX, y - 1, hit.blockZ) == accessor.getBlock()) y--;
        if (MutatedShoot.at(world, hit.blockX, y, hit.blockZ) != null) lines.add(
            EnumChatFormatting.LIGHT_PURPLE
                + StatCollector.translateToLocalFormatted("mobrewindsm.waila.mutated_bamboo", kind.displayName()));
        return lines;
    }

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return lines;
    }

    @Override
    public List<String> getWailaTail(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return lines;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x,
        int y, int z) {
        return tag;
    }
}
