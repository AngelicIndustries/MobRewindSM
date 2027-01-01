package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.ModernSound;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public final class Wretch extends HeavyMob {

    private static final int TEETH = 23;
    private int roarCooldown, scent;

    public Wretch(World world) {
        super(world);
        setSize(2.8F, 4.6F);
        experienceValue = 60;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(TEETH, (byte) 3);
    }

    public int teeth() {
        return dataWatcher.getWatchableObjectByte(TEETH);
    }

    @Override
    protected boolean enabled() {
        return Config.wretches;
    }

    @Override
    protected boolean canBecomeAlpha() {
        return false;
    }

    @Override
    protected double range() {
        return scent > 0 ? 80 : 12;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(300, .25, 5);
    }

    static boolean eligible(World world, int x, int y, int z) {
        if (!TrawlerWorld.unlocked(world) || world.canBlockSeeTheSky(x, y, z)) return false;
        return "alexscaves:forlorn_hollows".equals(WildMobs.biome(world, x, y, z))
            || Config.vanillaHabitats && Habitats.at(world, x, y, z) == BiomeGenBase.roofedForest
                && world.getHeightValue(x, z) - y >= 32
                && world.getBlockLightValue(x, y, z) <= 7;
    }

    @Override
    protected boolean validSpawn(int x, int y, int z) {
        return eligible(worldObj, x, y, z) && worldObj.getEntitiesWithinAABB(Wretch.class, box(60))
            .isEmpty();
    }

    @Override
    protected String getLivingSound() {
        return "mobrewindsm:wretch_idle";
    }

    @Override
    protected String getHurtSound() {
        return "mobrewindsm:wretch_hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mobrewindsm:wretch_death";
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        sound(ModernSound.SNIFFER_STEP, .15F, 1);
    }

    void detect(int duration) {
        scent = Math.max(scent, duration);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(range());
        if (worldObj instanceof WorldServer server)
            server.func_147487_a("angryVillager", posX, posY + 4, posZ, 10, .2, .2, .2, .08);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.cactus) return false;
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !worldObj.isRemote && source.isProjectile() && isEntityAlive()) {
            detect(200);
            if (action() == Action.IDLE && roarCooldown == 0) initiate(300);
        }
        return hurt;
    }

    private void initiate(int ticks) {
        begin(Action.ROAR);
        cycle = 0;
        roarCooldown = ticks;
    }

    @Override
    protected void combat(EntityLivingBase target) {
        if (scent > 0 && --scent == 0) getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(range());
        if (roarCooldown > 0) roarCooldown--;
        cycle = (cycle + 1) % 40;
        int age = elapsed();
        switch (action()) {
            case IDLE:
                if (!near(target, 8)) return;
                if (roarCooldown == 0) initiate(300 + rand.nextInt(101));
                else if (cycle == 0) {
                    if (teeth() > 0 && rand.nextFloat() < .75F) {
                        if (near(target, 4)) begin(Action.BITE);
                    } else begin(Action.SWIPE);
                }
                break;
            case ROAR:
                if (age == 11) roar(aim(target));
                if (age >= 60) begin(Action.IDLE);
                break;
            case SWIPE:
                addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 1, true));
                if (age == 18 || age == 30) attack(aim(target), true, false);
                if (age >= 50) begin(Action.IDLE);
                break;
            case BITE:
                addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 1, true));
                if (age >= 46 && age <= 58 && (age - 46) % 3 == 0) attack(aim(target), false, age == 46);
                if (age >= 60) begin(Action.IDLE);
                break;
            case FLINCH:
                if (age >= 20) begin(Action.IDLE);
                break;
            default:
                begin(Action.IDLE);
        }
    }

    private void roar(Vec3 direction) {
        playSound("mobrewindsm:wretch_roar", 2, 1);
        for (EntityLivingBase e : victims(direction, 0, 34, 0)) {
            e.addPotionEffect(new PotionEffect(Potion.weakness.id, 160, 1));
            if (near(e, 8)) {
                e.attackEntityFrom(DamageSource.magic, 1);
                e.addVelocity(direction.xCoord * 2.3, (direction.yCoord + 1.2) * .2, direction.zCoord * 2.3);
            }
        }
    }

    private void attack(Vec3 direction, boolean swipe, boolean first) {
        if (swipe) {
            sound(ModernSound.NETHER_WART_BREAK, 3, .5F);
            sound(ModernSound.WEB_PULL, 2, .35F);
        } else if (first) playSound("mobrewindsm:wretch_bite", 2, .8F + rand.nextFloat() * .3F);
        boolean broken = false;
        for (EntityLivingBase e : victims(direction, 1, first ? 3 : 2.5, 0, swipe ? 5 : 3)) {
            e.addVelocity(direction.xCoord * .15, direction.yCoord * .1, direction.zCoord * .15);
            if (swipe) {
                if (!hit(e, 16, 5, 200)) e.addPotionEffect(new PotionEffect(Config.armorCrumblingPotionId, 200, 1));
                e.hurtResistantTime = 5;
            } else {
                if (first) {
                    if (hit(e, 28, 4, 200)) broken = true;
                    else {
                        addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, 4));
                        e.addPotionEffect(new PotionEffect(Config.hemorrhagePotionId, 100, 1));
                    }
                } else hit(e, 3, 1, 0);
                e.hurtResistantTime = 2;
            }
        }
        if (broken && teeth() > 0) {
            dataWatcher.updateObject(TEETH, (byte) (teeth() - 1));
            dropItem(WildMobs.FANG, 1);
            sound(ModernSound.EGG_CRACK, 2, .75F);
            playSound(getHurtSound(), 2, .6F);
            begin(Action.FLINCH);
        }
    }

    @Override
    protected void dropFewItems(boolean player, int looting) {
        dropItem(WildMobs.FANG, 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("ToothState", teeth());
        tag.setInteger("RoarCooldown", roarCooldown);
        tag.setInteger("Scent", scent);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("ToothState"))
            dataWatcher.updateObject(TEETH, (byte) Math.max(0, Math.min(3, tag.getInteger("ToothState"))));
        roarCooldown = tag.getInteger("RoarCooldown");
        scent = tag.getInteger("Scent");
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(range());
    }
}
