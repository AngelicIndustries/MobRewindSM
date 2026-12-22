package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class TremorBomb extends Block {

    private IIcon top, bottom;

    TremorBomb() {
        super(Material.wood);
        setBlockName("mobrewindsm.tremor_bomb");
        setHardness(1);
        setStepSound(soundTypeWood);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        top = register.registerIcon("mobrewindsm:tremor_bomb_top");
        bottom = register.registerIcon("mobrewindsm:tremor_bomb_bottom");
        blockIcon = register.registerIcon("mobrewindsm:tremor_bomb_side");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 0 ? bottom : side == 1 ? top : blockIcon;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float a, float b,
        float c) {
        ItemStack held = player.getHeldItem();
        if (!Quakes.bombs() || held == null || held.getItem() != Items.flint_and_steel) return false;
        if (!world.isRemote && ignite(world, x, y, z)) held.damageItem(1, player);
        return true;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        if (Quakes.bombs() && !world.isRemote && world.isBlockIndirectlyGettingPowered(x, y, z)) ignite(world, x, y, z);
    }

    private boolean ignite(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this) return false;
        Lit bomb = new Lit(world);
        bomb.setLocationAndAngles(x + .5, y, z + .5, world.rand.nextFloat() * 360, 0);
        if (!world.spawnEntityInWorld(bomb)) return false;
        world.setBlockToAir(x, y, z);
        bomb.playSound(ModernSound.PRIME.id, 1, .85F);
        return true;
    }

    public static final class Lit extends EntityLiving {

        private static final int DETONATION = 21;
        private int windup;
        private float distance;

        public Lit(World world) {
            super(world);
            setSize(1, 1);
            isImmuneToFire = true;
            func_110163_bv();
        }

        @Override
        protected void entityInit() {
            super.entityInit();
            dataWatcher.addObject(DETONATION, -1);
        }

        @Override
        protected void applyEntityAttributes() {
            super.applyEntityAttributes();
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0);
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(1);
            getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(0);
        }

        @Override
        public boolean canBreatheUnderwater() {
            return true;
        }

        @Override
        public boolean attackEntityFrom(DamageSource source, float amount) {
            return source == DamageSource.outOfWorld && super.attackEntityFrom(source, amount);
        }

        @Override
        protected void fall(float blocks) {
            distance = blocks;
        }

        @Override
        protected void updateEntityActionState() {}

        public int fuse() {
            return dataWatcher.getWatchableObjectInt(DETONATION);
        }

        @Override
        public void onUpdate() {
            if (!worldObj.isRemote && !Quakes.bombs()) {
                setDead();
                return;
            }
            super.onUpdate();
            if (!(worldObj instanceof WorldServer world) || isDead) return;
            if (fuse() < 0) {
                if (++windup >= 40 && world
                    .getBlock(
                        MathHelper.floor_double(posX),
                        MathHelper.floor_double(posY - 1),
                        MathHelper.floor_double(posZ))
                    .isOpaqueCube()) dataWatcher.updateObject(DETONATION, 0);
            } else if (fuse() < 23) dataWatcher.updateObject(DETONATION, fuse() + 1);
            else detonate(world);
        }

        private void detonate(WorldServer world) {
            boolean high = distance >= 50;
            double width = .8 + distance * .04;
            world.func_147487_a(
                "largesmoke",
                posX,
                posY + .05,
                posZ,
                high ? 80 : 8 + (int) Math.ceil(distance * 1.4),
                high ? 14 : width,
                .02,
                high ? 14 : width,
                .02);
            world.func_147487_a(
                "largeexplode",
                posX,
                posY + .05,
                posZ,
                high ? 40 : 5 + (int) Math.ceil(distance * .7),
                high ? 12 : width,
                .02,
                high ? 12 : width,
                .02);
            double r = high ? 7 : 3 + distance * .08;
            AxisAlignedBB area = AxisAlignedBB
                .getBoundingBox(posX - r, posY - r, posZ - r, posX + r, posY + r, posZ + r);
            for (Entity target : world.getEntitiesWithinAABBExcludingEntity(this, area))
                target.attackEntityFrom(DamageSource.causeMobDamage(this), high ? 51 : 6 + distance * .9F);
            playSound(ModernSound.EXPLODE.id, high ? 2 : 1.5F, high ? .5F : .65F);
            setDead();
        }

        @Override
        public void writeEntityToNBT(NBTTagCompound tag) {
            super.writeEntityToNBT(tag);
            tag.setInteger("Windup", windup);
            tag.setInteger("Fuse", fuse());
            tag.setFloat("DropHeight", distance);
        }

        @Override
        public void readEntityFromNBT(NBTTagCompound tag) {
            super.readEntityFromNBT(tag);
            windup = tag.getInteger("Windup");
            if (tag.hasKey("Fuse")) dataWatcher.updateObject(DETONATION, tag.getInteger("Fuse"));
            distance = tag.getFloat("DropHeight");
        }
    }
}
