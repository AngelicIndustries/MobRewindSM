package industries.angelic.mobrewindsm.common.wild;

import java.util.Locale;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.SpawnRules;

public final class Oceans {

    public static final Item RAW = new ItemFood(4, .3F, true).setUnlocalizedName("mobrewindsm.raw_krill")
        .setTextureName("mobrewindsm:raw_krill");

    private static final class Grace extends Potion {

        Grace() {
            super(Config.dolphinsGracePotionId, false, 0x88a3be);
            setPotionName("potion.mobrewindsm.dolphins_grace");
        }
    }

    private Oceans() {}

    public static void register() {
        new Grace();
        GameRegistry.registerItem(RAW, "raw_krill");
        RAW.setCreativeTab(Config.krill ? CreativeTabs.tabFood : null);
        EntityRegistry.registerModEntity(Krill.class, "krill", 42, MobRewindSM.instance, 64, 3, true);
        Replacements.own("mobrewindsm.krill", Krill.class, Krill.BRAIN);
        WildMobs.egg(
            "krill",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "krill",
                -3783355,
                -9285844,
                Krill::new,
                () -> Config.spawnEggs && Config.krill));
        Oceans hooks = new Oceans();
        MinecraftForge.EVENT_BUS.register(hooks);
        FMLCommonHandler.instance()
            .bus()
            .register(hooks);
    }

    public static void spawns(BiomeGenBase biome) {
        if (!Config.krill || biome.biomeName == null) return;
        String name = biome.biomeName.toLowerCase(Locale.ROOT)
            .replace(' ', '_');
        if (biome == BiomeGenBase.ocean || biome == BiomeGenBase.frozenOcean
            || name.equals("ocean")
            || name.equals("temperate_ocean")
            || name.equals("iceberg_ocean")
            || name.equals("cold_ocean")
            || name.equals("frozen_ocean")
            || name.equals("lukewarm_ocean"))
            SpawnRules.addSpawn(Krill.class, 14, 3, 6, EnumCreatureType.waterCreature, biome);
    }

    @SubscribeEvent
    public void feed(EntityInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack hand = player.getHeldItem();
        if (!Config.krill || hand == null
            || hand.getItem() != RAW
            || !(event.target instanceof EntityLivingBase animal)
            || !Krill.dolphin(animal)) return;
        event.setCanceled(true);
        if (!(animal.worldObj instanceof WorldServer world)) return;
        if (!player.capabilities.isCreativeMode && --hand.stackSize <= 0)
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        player.addPotionEffect(new PotionEffect(Config.dolphinsGracePotionId, 300, 1));
        world.func_147487_a("heart", animal.posX, animal.posY + .5, animal.posZ, 5, .2, .2, .2, .02);
        animal.playSound("random.burp", 1.5F, 1.5F);
    }

    @SubscribeEvent
    public void swim(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || !player.worldObj.isRemote
            || !player.isInWater()
            || !player.isPotionActive(Config.dolphinsGracePotionId)
            || player.isRiding()
            || player.capabilities.isFlying) return;
        // Undo vanilla's 0.8 water drag, then apply the effect's 0.96.
        player.motionX *= 1.2;
        player.motionZ *= 1.2;
    }
}
