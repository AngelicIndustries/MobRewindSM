package industries.angelic.mobrewindsm.common.flore;

import java.util.Locale;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.client.FloreParticles;
import industries.angelic.mobrewindsm.common.Habitats;
import industries.angelic.mobrewindsm.common.ModernSound;

public abstract class FloreHost extends EntityMob {

    private int cycle, slain, cooldown;
    private boolean opening = true;

    protected FloreHost(World world) {
        super(world);
        experienceValue = 5;
    }

    public static boolean lush(BiomeGenBase biome) {
        return biome.biomeName != null && biome.biomeName.toLowerCase(Locale.ROOT)
            .replace("_", " ")
            .contains("lush cave");
    }

    static boolean habitat(BiomeGenBase biome, boolean walking) {
        if (lush(biome)) return true;
        if (biome == BiomeGenBase.jungleEdge || biome.biomeID == 151) return walking;
        return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.JUNGLE);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass()))
            return (this instanceof Zombiflore ? Config.zombiflores : Config.carniflores) && SpawnRules.accepts(this);
        boolean walking = this instanceof Zombiflore;
        if (!(walking ? Config.zombiflores : Config.carniflores)
            || worldObj.difficultySetting == EnumDifficulty.PEACEFUL) return false;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        BiomeGenBase biome = Habitats.at(worldObj, x, y, z);
        if (!habitat(biome, walking) || !World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            || !worldObj.checkNoEntityCollision(boundingBox)
            || !worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            || worldObj.isAnyLiquid(boundingBox)) return false;
        if (walking) return worldObj.getSavedLightValue(EnumSkyBlock.Block, x, y, z) <= 2;
        return (y >= 60 || lush(biome))
            && worldObj.getEntitiesWithinAABB(Carniflore.class, boundingBox.expand(50, 50, 50))
                .isEmpty();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        boolean walking = this instanceof Zombiflore;
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(walking ? 20 : 60);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(walking ? .15 : 0);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(walking ? 32 : 22);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(walking ? 3 : 8);
        if (!walking) getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public void onUpdate() {
        boolean walking = this instanceof Zombiflore;
        if (!worldObj.isRemote && !(walking ? Config.zombiflores : Config.carniflores)) {
            setDead();
            return;
        }
        super.onUpdate();
        if (!worldObj.isRemote && isEntityAlive()) tendHeads(walking);
    }

    private void tendHeads(boolean walking) {
        if (!walking && getHealth() < getMaxHealth() && !isPotionActive(Potion.regeneration))
            addPotionEffect(new PotionEffect(Potion.regeneration.id, Integer.MAX_VALUE, 0, true));
        cycle = (cycle + 1) % 150;
        if (slain >= (walking ? 2 : 4)) {
            if (++cooldown >= 240) {
                slain = 0;
                cooldown = 0;
            } else if (rand.nextFloat() < (walking ? .15F : .2F)) worldObj.setEntityState(this, (byte) 41);
        }
        EntityLivingBase target = getAttackTarget();
        boolean growing = target != null && target.isEntityAlive() && cooldown == 0 && (opening || cycle == 140);
        // Often enough to keep up the five ticks of resistance.
        if (!growing && cycle % 4 != 0) return;
        int heads = 0;
        for (FloreHead head : worldObj.getEntitiesWithinAABB(FloreHead.class, boundingBox.expand(16, 16, 16))) {
            if (head.isEntityAlive() && head.belongsTo(this)) heads++;
        }
        if (heads > 0) addPotionEffect(new PotionEffect(Potion.resistance.id, 5, walking ? 2 : 4, true));
        if (!growing || heads >= (opening ? 1 : walking ? 2 : 6)) return;
        int count = opening && !walking ? 2 : 1;
        for (int i = 0; i < count; i++) {
            FloreHead head = new FloreHead(worldObj);
            head.attach(this);
            head.setLocationAndAngles(posX, posY + (walking && !opening ? 1.6 : .4), posZ, rand.nextFloat() * 360, 0);
            worldObj.spawnEntityInWorld(head);
            playSound(ModernSound.DRIPLEAF_BREAK.id, 2, .7F);
            worldObj.setEntityState(this, (byte) 42);
        }
        if (this instanceof Carniflore plant) plant.triggerAnim("procedure", "spawn");
        opening = false;
    }

    void headSlain() {
        slain++;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.cactus && super.attackEntityFrom(source, amount);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("FloreStarted", !opening);
        tag.setInteger("FloreCycle", cycle);
        tag.setInteger("FloreSlain", slain);
        tag.setInteger("FloreCooldown", cooldown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        opening = !tag.getBoolean("FloreStarted");
        cycle = tag.getInteger("FloreCycle");
        slain = tag.getInteger("FloreSlain");
        cooldown = tag.getInteger("FloreCooldown");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte event) {
        if (event == 42) FloreParticles.burst(this, this instanceof Zombiflore ? 8 : 10, 1, .2, .05);
        else if (event == 41) for (int i = 0; i < 1 + rand.nextInt(2); i++) worldObj.spawnParticle(
            "angryVillager",
            posX + rand.nextGaussian() * .2,
            posY + (this instanceof Zombiflore ? 1.45 : .6),
            posZ + rand.nextGaussian() * .2,
            0,
            .03,
            0);
        else super.handleHealthUpdate(event);
    }
}
