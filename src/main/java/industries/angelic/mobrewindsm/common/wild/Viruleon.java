package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenDesert;
import net.minecraft.world.biome.BiomeGenMesa;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public final class Viruleon extends HeavyMob {

    private static final int PURSUING = 23;
    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    static final Behavior<Viruleon> BRAIN = Behavior.builder(
        Nodes.parallel(
            "viruleon",
            ModernGoals.<Viruleon>targetSelector()
                .add(3, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    4,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, false, false, e -> true))
                .build(),
            ModernGoals.<Viruleon>goalSelector()
                .add(1, "bite", m -> new MeleeAttackGoal<Viruleon>(m, NAV, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 9;
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(5, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(6, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Viruleon>controls()))
        .walk(WalkProfile.NATURAL)
        .fullDetail()
        .build();

    public Viruleon(World world) {
        super(world);
        setSize(2, 1.8F);
        stepHeight = 1;
        experienceValue = 30;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(PURSUING, (byte) 0);
    }

    public boolean pursuing() {
        return dataWatcher.getWatchableObjectByte(PURSUING) != 0;
    }

    @Override
    protected boolean enabled() {
        return Config.viruleons;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    public int getTotalArmorValue() {
        return 8;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.SPIDER_AMBIENT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.SPIDER_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.SPIDER_DEATH.id;
    }

    @Override
    protected void dropFewItems(boolean hit, int looting) {
        dropItem(ToolCoatings.SACK, 1 + rand.nextInt(2));
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(100, .25, 5);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(.5);
    }

    public static boolean dry(BiomeGenBase biome) {
        return biome instanceof BiomeGenMesa || biome instanceof BiomeGenDesert
            || biome.biomeID == 130
            || Habitats.desert(biome)
            || Habitats.badlands(biome)
            || "Badlands".equalsIgnoreCase(biome.biomeName)
            || "Eroded Badlands".equalsIgnoreCase(biome.biomeName)
            || "Wooded Badlands".equalsIgnoreCase(biome.biomeName);
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        if (!TrawlerWorld.unlocked(worldObj) || worldObj.canBlockSeeTheSky(x, y, z)) return false;
        String key = WildMobs.biome(worldObj, x, y, z);
        if (!dry(Habitats.at(worldObj, x, y, z)) && !key.endsWith(":badlands")
            && !key.endsWith(":eroded_badlands")
            && !key.endsWith(":wooded_badlands")
            && !key.endsWith(":desert")) return false;
        return worldObj.getEntitiesWithinAABBExcludingEntity(this, box(50), e -> e instanceof Viruleon)
            .isEmpty();
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), 5);
    }

    @Override
    protected void combat(EntityLivingBase target) {
        if (ridingEntity instanceof EntityBoat || ridingEntity instanceof EntityMinecart) mountEntity(null);
        dataWatcher.updateObject(PURSUING, (byte) (target == null ? 0 : 1));
        if (++cycle >= 60) {
            cycle = 0;
            if (action() == Action.IDLE && near(target, 3) && rand.nextBoolean()) begin(Action.TAILSTRIKE);
        }
        if (action() != Action.TAILSTRIKE) return;
        int tick = elapsed() + 1;
        if (target == null || tick >= 80) {
            begin(Action.IDLE);
            cycle = 0;
            return;
        }
        getLookHelper().setLookPosition(target.posX, target.boundingBox.minY, target.posZ, 180, 180);
        if (tick == 37) {
            sound(ModernSound.NETHER_WART_BREAK, 2, .75F);
            sound(ModernSound.FANGS, 1, .75F);
        }
        if (tick < 40 || tick >= 73) return;
        addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 4, false));
        Vec3 dir = Vec3
            .createVectorHelper(target.posX - posX, target.boundingBox.minY - posY - getEyeHeight(), target.posZ - posZ)
            .normalize();
        for (EntityLivingBase victim : victims(dir, 1, 1, 1, 1.75, 2.5, 3.25, 4, 4.75)) {
            victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 10, 9, false));
            if (victim.hurtTime == 0 && !(victim instanceof EntityPlayer p && p.isBlocking()))
                victim.attackEntityFrom(DamageSource.causeMobDamage(this), 8);
        }
    }
}
