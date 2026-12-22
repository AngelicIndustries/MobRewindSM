package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.common.AlphaMob;

public abstract class Raider extends AlphaMob {

    protected static final NavProfile NAV = NavProfile.MODERN_WALKER;

    protected Raider(World world) {
        super(world);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean getCanSpawnHere() {
        return false;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    protected void attributes(double health, double speed, double damage) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(health);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(speed);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(damage);
    }

    protected static boolean ally(EntityLivingBase e) {
        return e instanceof Raider || e instanceof EntityWitch;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        // Modern Strength is additive. The legacy attribute applies a percentage instead.
        float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getBaseValue();
        if (isPotionActive(Potion.damageBoost))
            damage += 3 * (1 + getActivePotionEffect(Potion.damageBoost).getAmplifier());
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
    }

    public static void register() {
        EntityRegistry.registerModEntity(Rager.class, "rager", 59, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(Sorcerer.class, "sorcerer", 60, MobRewindSM.instance, 96, 3, true);
        EntityRegistry.registerModEntity(Carnager.class, "carnager", 61, MobRewindSM.instance, 128, 3, true);
        EntityRegistry.registerModEntity(
            Carnager.Shard.class,
            "carnager_block_destroyer_projectile",
            62,
            MobRewindSM.instance,
            64,
            1,
            true);
        Replacements.own("mobrewindsm.carnager", Carnager.class, Carnager.BRAIN);
        WildMobs.egg(
            "carnager",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "carnager",
                -12568777,
                -9009003,
                Carnager::new,
                () -> Config.spawnEggs && Config.carnagers));
        Replacements.own("mobrewindsm.rager", Rager.class, Rager.BRAIN);
        Replacements.own("mobrewindsm.sorcerer", Sorcerer.class, Sorcerer.BRAIN);
        WildMobs.egg(
            "rager",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "rager",
                -11450810,
                -15265005,
                Rager::new,
                () -> Config.spawnEggs && Config.ragers));
        WildMobs.egg(
            "sorcerer",
            new ItemMobSpawnEgg(
                MobRewindSM.MODID,
                "sorcerer",
                -9998995,
                -14410210,
                Sorcerer::new,
                () -> Config.spawnEggs && Config.sorcerers));
    }
}
