package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Wrought extends HeavyMob {

    private int blocks, cooldown, bashCharge;
    private int nextCooldown = 80;
    private Vec3 locked;

    public Wrought(World world) {
        super(world);
        setSize(2, 2.6F);
        experienceValue = 20;
    }

    @Override
    protected boolean enabled() {
        return Config.wroughts;
    }

    @Override
    protected double range() {
        return 24;
    }

    @Override
    protected void stats(double multiplier, double speed) {
        attributes(120 * multiplier, .22 * speed, 3 * multiplier);
    }

    @Override
    public int getTotalArmorValue() {
        return 6;
    }

    @Override
    public void moveFlying(float strafe, float forward, float friction) {
        super.moveFlying(strafe, forward, isInWater() ? friction * 3 : friction);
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
    protected boolean validSpawn(int x, int y, int z) {
        boolean tooHigh = WildMobs.biomic(worldObj) ? WildMobs.modernHeight(worldObj, y) >= 0
            : y >= Config.wroughtCeiling;
        if (tooHigh || worldObj.canBlockSeeTheSky(x, y, z)
            || worldObj.getSavedLightValue(EnumSkyBlock.Block, x, y, z) >= 5) return false;
        String key = WildMobs.biome(worldObj, x, y, z);
        return !WildMobs.deepDark(key) && !key.startsWith("alexscaves:")
            && worldObj.getEntitiesWithinAABB(Wrought.class, box(50))
                .isEmpty();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.cactus) return false;
        if (action() == Action.SHIELD && source != DamageSource.outOfWorld) {
            if (worldObj instanceof WorldServer server) {
                sound(ModernSound.ANVIL_LAND, .3F, .2F);
                server.func_147487_a("instantSpell", posX, posY + 1.5, posZ, 10, .7, .5, .7, .12);
            }
            return false;
        }
        if (source.getSourceOfDamage() instanceof EntityArrow) amount *= alpha() ? .4F : .6F;
        else if (alpha() && source.getSourceOfDamage() instanceof EntityThrowable) amount *= .4F;
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void combat(EntityLivingBase target) {
        if (cooldown > 0) cooldown--;
        cycle = (cycle + 1) % 25;
        int age = elapsed();
        switch (action()) {
            case IDLE:
                if (cycle == 18 && near(target, 3.5) && rand.nextFloat() < .85F - .1F * getMaxHealth() / getHealth())
                    begin(Action.STRIKE);
                else if (cycle == 19 && cooldown == 0 && near(target, 13)) begin(Action.WINDUP);
                break;
            case WINDUP:
                if (target == null) {
                    begin(Action.IDLE);
                    break;
                }
                addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 1, true));
                if (age >= 15) {
                    sound(ModernSound.NETHER_WART_BREAK, 1.8F, 1.5F);
                    sound(ModernSound.BASALT, 1.8F, 1);
                    begin(Action.SHIELD);
                }
                break;
            case SHIELD:
                if (target == null || age > 85) {
                    begin(Action.IDLE);
                    int limit = (alpha() ? 5 : 3) * (getHealth() <= getMaxHealth() / 2 ? 2 : 1);
                    if (++blocks > limit) {
                        cooldown = nextCooldown;
                        nextCooldown = 120 + rand.nextInt(161);
                        blocks = 0;
                    }
                } else if (++bashCharge >= 40 && cycle == 20 && near(target, 3.5) && rand.nextFloat() < .75F) {
                    bashCharge = 0;
                    begin(Action.BASH);
                }
                break;
            case BASH:
                if (age == 2) slam(aim(target), true);
                if (age >= 20) begin(Action.IDLE);
                break;
            case STRIKE:
                addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 5, 0, true));
                if (age == 25) locked = aim(target);
                if (age == 35) slam(locked == null ? aim(target) : locked, false);
                if (age >= 52) {
                    locked = null;
                    begin(Action.IDLE);
                }
                break;
            default:
                begin(Action.IDLE);
        }
    }

    private void slam(Vec3 direction, boolean bash) {
        float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        double push = bash ? .45 : .15;
        for (EntityLivingBase e : victims(
            direction,
            1.75,
            bash ? 1.5 : 2,
            1,
            bash ? 2 : 1.75,
            bash ? 3 : 2.5,
            bash ? 4 : 3.25)) {
            if (bash) e.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
            else hit(e, damage * 7, damage * 3, alpha() ? 200 : 100);
            e.addVelocity(direction.xCoord * push, bash ? .15 : direction.yCoord * .15, direction.zCoord * push);
        }
        if (bash) sound(ModernSound.ANVIL_LAND, 1.2F, .45F);
        else {
            sound(ModernSound.NETHER_WART_BREAK, 2, .75F);
            sound(ModernSound.SHIELD_BREAK, 1.4F, .55F);
        }
        sound(ModernSound.BASALT, 2, .5F);
        sound(ModernSound.WEB_PULL, bash ? 2.3F : 2.6F, .2F);
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        dropItem(WildMobs.SCALE, 3 + rand.nextInt(7) + (alpha() ? 8 + rand.nextInt(9) : 0));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Blocks", blocks);
        tag.setInteger("Cooldown", cooldown);
        tag.setInteger("NextCooldown", nextCooldown);
        tag.setInteger("BashCharge", bashCharge);
        if (locked != null) {
            tag.setDouble("AimX", locked.xCoord);
            tag.setDouble("AimY", locked.yCoord);
            tag.setDouble("AimZ", locked.zCoord);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        blocks = tag.getInteger("Blocks");
        cooldown = tag.getInteger("Cooldown");
        if (tag.hasKey("NextCooldown")) nextCooldown = tag.getInteger("NextCooldown");
        bashCharge = tag.getInteger("BashCharge");
        if (tag.hasKey("AimX"))
            locked = Vec3.createVectorHelper(tag.getDouble("AimX"), tag.getDouble("AimY"), tag.getDouble("AimZ"));
    }
}
