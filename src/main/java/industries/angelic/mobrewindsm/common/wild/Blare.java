package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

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
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Blare extends HeavyMob implements GeoEntity {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    static final Behavior<Blare> BRAIN = Behavior.builder(
        Nodes.parallel(
            "blare",
            ModernGoals.<Blare>targetSelector()
                .add(3, "hurt", m -> new TargetGoals.HurtBy<>(m, NAV, false))
                .add(
                    4,
                    "player",
                    m -> new TargetGoals.NearestAttackable<>(m, NAV, EntityPlayer.class, 10, true, true, e -> true))
                .build(),
            ModernGoals.<Blare>goalSelector()
                .add(1, "chase", m -> new MeleeAttackGoal<Blare>(m, NAV, 1.2, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return 0;
                    }
                })
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(5, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(6, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Blare>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public Blare(World world) {
        super(world);
        setSize(.6F, 1.8F);
    }

    @Override
    protected boolean enabled() {
        return Config.blares;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    protected double range() {
        return 16;
    }

    @Override
    public int getTotalArmorValue() {
        return 4;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(20, .2, 3);
    }

    public static boolean habitat(BiomeGenBase biome) {
        return Config.vanillaHabitats && (biome == BiomeGenBase.extremeHills || biome == BiomeGenBase.extremeHillsPlus)
            || dripstone(biome);
    }

    private static boolean dripstone(BiomeGenBase biome) {
        return "Dripstone Caves".equalsIgnoreCase(biome.biomeName)
            || "Dripstone Caves (Origen)".equalsIgnoreCase(biome.biomeName);
    }

    static boolean caveHabitat(World world, int x, int y, int z) {
        String key = WildMobs.biome(world, x, y, z);
        BiomeGenBase biome = Habitats.at(world, x, y, z);
        return key.endsWith(":dripstone_caves") || key.endsWith("/dripstone_caves")
            || dripstone(biome)
            || habitat(biome) && world.getHeightValue(x, z) - y >= 10 && !world.canBlockSeeTheSky(x, y, z);
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        return super.validSpawn(x, y, z) && isValidLightLevel() && caveHabitat(worldObj, x, y, z);
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.GENERIC_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.GENERIC_DEATH.id;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.fall && super.attackEntityFrom(source, amount);
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        if (rand.nextInt(11) == 0) dropItem(BlaringHorn.HORN, 1);
    }

    @Override
    protected void combat(EntityLivingBase target) {
        if (++cycle == 80 && action() == Action.IDLE && near(target, 15)) begin(Action.ROAR);
        if (cycle >= 81) cycle = 0;
        if (action() != Action.ROAR) return;
        int tick = elapsed() + 1;
        if (tick >= 30 || target == null) {
            begin(Action.IDLE);
            cycle = 0;
            return;
        }
        faceEntity(target, 180, 180);
        addPotionEffect(
            new net.minecraft.potion.PotionEffect(net.minecraft.potion.Potion.moveSlowdown.id, 5, 10, true));
        if (tick != 15 || !(worldObj instanceof WorldServer world)) return;
        for (EntityLivingBase victim : world.getEntitiesWithinAABB(EntityLivingBase.class, box(4))) {
            if (victim instanceof Blare) continue;
            victim.attackEntityFrom(DamageSource.causeMobDamage(this), 2);
            victim.addPotionEffect(
                new net.minecraft.potion.PotionEffect(net.minecraft.potion.Potion.moveSlowdown.id, 40, 4));
        }
        dislodge(world);
        world.setEntityState(this, (byte) 63);
        BlaringHorn.blast(world, this, 8, 1, .05);
    }

    // The scream samples a 60 x 30 x 60 volume. Skip unloaded chunks and empty sections.
    private void dislodge(WorldServer world) {
        Block tips = BlaringHorn.pointed;
        if (tips == null) return;
        int x0 = MathHelper.floor_double(posX) - 30, y0 = MathHelper.floor_double(posY) - 4,
            z0 = MathHelper.floor_double(posZ) - 30;
        for (int cx = x0 >> 4; cx <= (x0 + 59) >> 4; cx++) for (int cz = z0 >> 4; cz <= (z0 + 59) >> 4; cz++) {
            if (!world.getChunkProvider()
                .chunkExists(cx, cz)) continue;
            Chunk chunk = world.getChunkFromChunkCoords(cx, cz);
            int xBase = cx << 4, zBase = cz << 4;
            for (ExtendedBlockStorage section : chunk.getBlockStorageArray()) {
                if (section == null || section.isEmpty()) continue;
                int bottom = section.getYLocation();
                int end = Math.min(y0 + 30, bottom + 16);
                for (int y = Math.max(y0, bottom); y < end; y++)
                    for (int x = Math.max(x0, xBase); x < Math.min(x0 + 60, xBase + 16); x++)
                        for (int z = Math.max(z0, zBase); z < Math.min(z0 + 60, zBase + 16); z++) {
                            if (section.getBlockByExtId(x & 15, y & 15, z & 15) != tips
                                || world.getBlock(x, y - 1, z) != Blocks.air
                                || rand.nextFloat() >= .8F) continue;
                            world.func_147487_a("explode", x + .5, y - .7, z + .5, 2, .15, .15, .15, .07);
                            world.playSoundEffect(x + .5, y, z + .5, ModernSound.DRIPSTONE_BREAK.id, .7F, 1);
                            world.spawnEntityInWorld(new Dripstone(this, x + .5, y - .7, z + .5));
                        }
            }
        }
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == 63) FloreParticles.shockwave(this);
        else super.handleHealthUpdate(state);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation walk = RawAnimation.begin()
            .thenLoop("walk"),
            idle = RawAnimation.begin()
                .thenLoop("idle"),
            attack = RawAnimation.begin()
                .thenPlay("attack");
        controllers.add(
            new AnimationController<Blare>(
                "body",
                3,
                state -> state.setAndContinue(action() == Action.ROAR ? attack : state.isMoving() ? walk : idle)));
    }
}
