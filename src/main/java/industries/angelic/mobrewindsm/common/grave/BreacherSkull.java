package industries.angelic.mobrewindsm.common.grave;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.mobrewindsm.Config;

public final class BreacherSkull extends Block {

    public static final BreacherSkull BLOCK = new BreacherSkull();
    public static int renderId;

    private BreacherSkull() {
        super(Material.rock);
        setHardness(2.5F);
        setResistance(5);
        setStepSound(soundTypeStone);
        if (Config.breachers) setCreativeTab(CreativeTabs.tabBlock);
        setBlockName("mobrewindsm.breacher_skull");
        setBlockTextureName("mobrewindsm:breacher_skull");
        setBlockBounds(.125F, 0, .0625F, .875F, 1, .9375F);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!world.isRemote && Config.graveConstructs) world.scheduleBlockUpdate(x, y, z, this, 2);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote || !Config.graveConstructs) return;
        if (GraveRitual.summon(world, x, y - 3, z, false) || GraveRitual.summon(world, x, y - 3, z, true)) return;
        world.scheduleBlockUpdate(x, y, z, this, 20);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return renderId;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, MathHelper.floor_double(placer.rotationYaw / 90 + .5) & 3, 3);
    }
}
