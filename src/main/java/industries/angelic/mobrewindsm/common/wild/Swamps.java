package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.DeferredContent;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.trawler.ShellEffects;

public final class Swamps {

    private static final DamageSource CONTAGION = new DamageSource("mobrewindsm.contagion").setDamageBypassesArmor();
    private final int[] debuffs = { Config.acidPotionId, Config.armorCrumblingPotionId, Config.hemorrhagePotionId,
        Config.venomPotionId, Config.curseOfTheHarmPotionId, Config.curseOfTheDrowningPotionId,
        Config.curseOfTheLightningPotionId, Config.curseOfUndeathPotionId, Config.mindburnPotionId,
        Config.instabilityPotionId, Config.fireHexPotionId, Potion.moveSlowdown.id, Potion.weakness.id,
        Potion.digSlowdown.id, Potion.poison.id, Potion.blindness.id, Potion.hunger.id, Potion.confusion.id };

    private Swamps() {}

    public static void register() {
        if (DeferredContent.AFFLICTIONS) Afflictions.register();
        new ShellEffects.Effect(Config.contagionPotionId, "contagion", 0x05ff00, true);
        new ShellEffects.Effect(Config.venomPotionId, "venom", 0x94ce1d, true);
        EntityRegistry.registerModEntity(Gadlisk.class, "gadlisk", 39, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(GadCloud.class, "gad_cloud", 40, MobRewindSM.instance, 80, 3, true);
        Replacements.own("mobrewindsm.gadlisk", Gadlisk.class, Gadlisk.BRAIN);
        WildMobs.egg(
            "gadlisk",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "gadlisk",
                -12227301,
                -10160608,
                Gadlisk::new,
                () -> Config.spawnEggs && Config.gadlisks));
        MinecraftForge.EVENT_BUS.register(new Swamps());
    }

    public static void spawns(BiomeGenBase biome) {
        if (Config.gadlisks && (biome == BiomeGenBase.swampland || "Murky Marshlands".equals(biome.biomeName)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP)))
            SpawnRules.addSpawn(Gadlisk.class, 12, 1, 2, EnumCreatureType.monster, biome);
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase e = event.entityLiving;
        if (e.worldObj.isRemote || !e.isEntityAlive() || e.ticksExisted % 10 != 0) return;
        PotionEffect venom = e.getActivePotionEffect(Potion.potionTypes[Config.venomPotionId]);
        if (venom != null) {
            if (e.getHealth() > e.getMaxHealth() * .6F)
                e.attackEntityFrom(DamageSource.magic, 2 + venom.getAmplifier() * 1.5F);
            else if (e.isPotionActive(Potion.poison)) e.attackEntityFrom(DamageSource.magic, 1 + venom.getAmplifier());
        }
        if (e.ticksExisted % 30 != 0 || e instanceof Gadlisk) return;
        PotionEffect infection = e.getActivePotionEffect(Potion.potionTypes[Config.contagionPotionId]);
        if (infection == null) return;
        int count = 0;
        for (int id : debuffs) if (e.isPotionActive(id)) count++;
        int duration = (int) (infection.getDuration() * .75);
        double radius = 2.5 + infection.getAmplifier() * 2;
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
            e.posX - radius,
            e.posY - radius,
            e.posZ - radius,
            e.posX + radius,
            e.posY + radius,
            e.posZ + radius);
        if (duration > 0) for (Object obj : e.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            EntityLivingBase other = (EntityLivingBase) obj;
            if (other != e && other.isEntityAlive()
                && e.getRNG()
                    .nextBoolean()) {
                other.addPotionEffect(
                    new PotionEffect(Config.contagionPotionId, duration, Math.max(0, infection.getAmplifier() - 1)));
            }
        }
        e.attackEntityFrom(CONTAGION, 1 + count * (e instanceof EntityPlayer ? .5F : 1F));
    }
}
