package industries.angelic.mobrewindsm.common;

import java.util.Locale;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.common.trawler.TrawlerWorld;

public abstract class AlphaMob extends LightEntities.Monster {

    private static final int ALPHA = 20;

    protected AlphaMob(World world) {
        super(world);
        experienceValue = 5;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(ALPHA, (byte) 0);
    }

    public final boolean alpha() {
        return dataWatcher.getWatchableObjectByte(ALPHA) != 0;
    }

    protected abstract boolean enabled();

    protected abstract void stats(double multiplier, double speed);

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        stats(1, 1);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(range());
    }

    protected boolean canBecomeAlpha() {
        return true;
    }

    protected double range() {
        return 32;
    }

    protected boolean validSpawn(int x, int y, int z) {
        return worldObj.getSavedLightValue(EnumSkyBlock.Block, x, y, z) == 0;
    }

    private void makeAlpha() {
        dataWatcher.updateObject(ALPHA, (byte) 1);
        stats(1.5, 1.15);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(range() * 2);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (!worldObj.isRemote && canBecomeAlpha() && TrawlerWorld.unlocked(worldObj) && rand.nextFloat() < .15F) {
            makeAlpha();
            setHealth(getMaxHealth());
        }
        return data;
    }

    public static boolean habitat(BiomeGenBase biome) {
        if (biome == null || biome == BiomeGenBase.mushroomIsland || biome == BiomeGenBase.mushroomIslandShore)
            return false;
        String name = biome.biomeName == null ? ""
            : biome.biomeName.toLowerCase(Locale.ROOT)
                .replace("_", " ");
        return !name.equals("deep dark") && !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.NETHER)
            && !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.END);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return enabled() && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return enabled() && worldObj.provider.dimensionId == 0
            && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && habitat(Habitats.at(worldObj, x, y, z))
            && validSpawn(x, y, z)
            && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !enabled()) {
            setDead();
            return;
        }
        super.onUpdate();
        if (worldObj.isRemote && alpha() && rand.nextFloat() < .3F) {
            int count = 1 + rand.nextInt(4);
            for (int i = 0; i < count; i++) worldObj.spawnParticle(
                "reddust",
                posX + rand.nextGaussian() * width * .65,
                posY + height * (.5 + rand.nextGaussian() * .65),
                posZ + rand.nextGaussian() * width * .65,
                .08,
                .85,
                1);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("DataIsAlpha", alpha());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        if (canBecomeAlpha() && tag.getBoolean("DataIsAlpha")) makeAlpha();
        super.readEntityFromNBT(tag);
    }
}
