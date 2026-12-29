package industries.angelic.mobrewindsm.common.wild;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.endorah.DragonHead;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class Voidfire {

    public static final DamageSource DAMAGE = new DamageSource("mobrewindsm.voidfire");
    public static final Item SCALE = new Item().setTextureName("mobrewindsm:void_scale")
        .setUnlocalizedName("mobrewindsm.void_scale");
    public static final Item ARROW = new Item().setTextureName("mobrewindsm:void_arrow")
        .setUnlocalizedName("mobrewindsm.void_arrow");
    public static final Block BLOCK = new DragonHead.Base().setHardness(6)
        .setResistance(8)
        .setLightLevel(1F / 15)
        .setBlockTextureName("mobrewindsm:void_scale_block")
        .setBlockName("mobrewindsm.void_scale_block");
    public static final Block HOT = new Seething();

    private Voidfire() {}

    static void register() {
        GameRegistry.registerItem(SCALE, "void_scale");
        GameRegistry.registerItem(ARROW, "void_arrow");
        GameRegistry.registerBlock(BLOCK, "void_scale_block");
        GameRegistry.registerBlock(HOT, "seething_endstone");
        GameRegistry.registerTileEntity(Cooling.class, "mobrewindsm:seething_endstone");
        new ShellEffects.Effect(Config.voidfirePotionId, "voidfire_effect", 0xff43ea, true);
        if (Config.voidrakes || Config.endorah) MinecraftForge.EVENT_BUS.register(new Voidfire());
        Shrapnel.register();
        if (Config.voidrakes || Config.shrapnelArrows) MinecraftForge.EVENT_BUS.register(new VoidArrow.Bows());
        if (!Config.voidrakes) return;
        SCALE.setCreativeTab(CreativeTabs.tabMaterials);
        BLOCK.setCreativeTab(CreativeTabs.tabBlock);
        ARROW.setCreativeTab(CreativeTabs.tabCombat);
        GameRegistry.addRecipe(new ItemStack(BLOCK), "xx", "xx", 'x', SCALE);
        GameRegistry.addRecipe(new ItemStack(SCALE, 4), "x", 'x', BLOCK);
        GameRegistry
            .addShapelessRecipe(new ItemStack(ARROW, 4), Items.arrow, Items.arrow, SCALE, Items.arrow, Items.arrow);

    }

    @SubscribeEvent
    public void burn(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase victim = event.entityLiving;
        PotionEffect effect = victim.getActivePotionEffect(Potion.potionTypes[Config.voidfirePotionId]);
        if (effect == null) return;
        World world = victim.worldObj;
        if (world.isRemote) {
            if (world.rand.nextFloat() < .35F) FloreParticles.burn(victim);
        } else if (victim.ticksExisted % 10 == 0) {
            victim.attackEntityFrom(DAMAGE, 2 + effect.getAmplifier());
            if (!world.getGameRules()
                .getGameRuleBooleanValue("mobGriefing")) return;
            int x = MathHelper.floor_double(victim.posX), y = MathHelper.floor_double(victim.boundingBox.minY) - 1,
                z = MathHelper.floor_double(victim.posZ);
            if (world.getBlock(x, y, z) == Blocks.end_stone && world.rand.nextFloat() < .4F)
                world.setBlock(x, y, z, HOT);
        }
    }

    public static final class Cooling extends TileEntity {

        private int seconds;

        @Override
        public boolean canUpdate() {
            return false;
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            seconds = tag.getInteger("LifeTime");
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setInteger("LifeTime", seconds);
        }
    }

    private static final class Seething extends Block {

        Seething() {
            super(Material.rock);
            setBlockName("mobrewindsm.seething_endstone");
            setBlockTextureName("mobrewindsm:seething_end_stone");
            setHardness(6);
            setResistance(10);
            setLightLevel(1);
        }

        @Override
        public boolean hasTileEntity(int meta) {
            return true;
        }

        @Override
        public TileEntity createTileEntity(World world, int meta) {
            return new Cooling();
        }

        @Override
        public Item getItemDropped(int meta, Random random, int luck) {
            return Item.getItemFromBlock(Blocks.end_stone);
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            if (!world.isRemote) world.scheduleBlockUpdate(x, y, z, this, 20);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote) return;
            if (!Config.voidrakes || !(world.getTileEntity(x, y, z) instanceof Cooling tile)) {
                world.setBlock(x, y, z, Blocks.end_stone);
                return;
            }
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y + .5, z, x + 1, y + 1.5, z + 1);
            for (Object obj : world.getEntitiesWithinAABB(EntityLivingBase.class, area))
                if (!(obj instanceof Voidrake)) ((EntityLivingBase) obj).attackEntityFrom(DAMAGE, 4);
            if (random.nextBoolean()) world.addBlockEvent(x, y, z, this, 1, 0);
            if (++tile.seconds >= 20) world.setBlock(x, y, z, Blocks.end_stone);
            else {
                tile.markDirty();
                world.scheduleBlockUpdate(x, y, z, this, 20);
            }
        }

        @Override
        public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int data) {
            if (id != 1) return false;
            if (world.isRemote) FloreParticles.seethe(world, x + .5, y + 1.05, z + .5);
            return true;
        }
    }
}
