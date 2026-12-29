package industries.angelic.mobrewindsm.common.wild;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.FollowOwnerGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.SitWhenOrderedToGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.SpawnRules;
import industries.angelic.mobrewindsm.client.GlowOutline;
import industries.angelic.mobrewindsm.client.MobLights;
import industries.angelic.mobrewindsm.common.ModernSound;

public final class Glowin extends EntityTameable {

    @SideOnly(Side.CLIENT)
    private volatile int lightRGB;

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public void angelica$dynamicLightTick() {
        lightRGB = MobLights.sample(this);
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminanceRGB() {
        return MobLights.filtered(this, lightRGB);
    }

    @Optional.Method(modid = "angelica")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminance() {
        return MobLights.level(angelica$getLuminanceRGB());
    }

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    static final Behavior<Glowin> BRAIN = Behavior.builder(
        Nodes.parallel(
            "glowin",
            ModernGoals.<Glowin>goalSelector()
                .add(0, "stay", m -> new SitWhenOrderedToGoal<>(m, NAV))
                .add(1, "follow", m -> new FollowOwnerGoal<>(m, NAV, 1, 10, 2, false))
                .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, 1))
                .add(3, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                .add(4, "float", m -> new FloatGoal<>(m, NAV))
                .build(),
            ModernGoals.<Glowin>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public Glowin(World world) {
        super(world);
        setSize(.6F, .6F);
        experienceValue = 1;
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.25);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.SILVERFISH_AMBIENT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.SILVERFISH_HURT.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.SILVERFISH_DEATH.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.SPIDER_STEP.id, .15F, 1);
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? !isTamed() && type == EnumCreatureType.monster : super.isCreatureType(type, false);
    }

    @Override
    protected boolean canDespawn() {
        return !isTamed() && ticksExisted > 2400;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return Config.glowins && SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        return Config.glowins && worldObj.provider.dimensionId == 0
            && WildMobs.modernHeight(worldObj, y) >= 64
            && Forests.dark(worldObj, x, y, z)
            && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Items.glowstone_dust;
    }

    @Override
    public Glowin createChild(EntityAgeable mate) {
        return new Glowin(worldObj);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack stack = player.getHeldItem();
        if (!isTamed() && isBreedingItem(stack)) {
            if (!worldObj.isRemote) {
                consume(player, stack);
                boolean success = rand.nextInt(3) == 0;
                if (success) {
                    setTamed(true);
                    func_152115_b(
                        player.getUniqueID()
                            .toString());
                    getNavigator().clearPathEntity();
                }
                worldObj.setEntityState(this, (byte) (success ? 7 : 6));
            }
            return true;
        }
        if (!isTamed() || !func_152114_e(player)) return false;
        if (isBreedingItem(stack)) {
            if (getHealth() >= getMaxHealth()) return super.interact(player);
            if (!worldObj.isRemote) {
                consume(player, stack);
                heal(4);
            }
            return true;
        }
        if (stack != null) return false;
        if (!worldObj.isRemote) {
            boolean sit = !SitWhenOrderedToGoal.isOrderedToSit(this);
            aiSit.setSitting(sit);
            setSitting(sit);
            player.addChatMessage(
                new ChatComponentTranslation(sit ? "mobrewindsm.glowin.stay" : "mobrewindsm.glowin.follow"));
        }
        return true;
    }

    private static void consume(EntityPlayer player, ItemStack stack) {
        if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0)
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
    }

    @Override
    public void onUpdate() {
        if (!Config.glowins && !worldObj.isRemote) {
            setDead();
            return;
        }
        super.onUpdate();
        if (!isEntityAlive() || (worldObj.isRemote ? !Config.glowinOutlines : (ticksExisted + getEntityId()) % 10 != 0))
            return;
        for (Object obj : worldObj.getEntitiesWithinAABB(
            EntityLivingBase.class,
            net.minecraft.util.AxisAlignedBB
                .getBoundingBox(posX - 6, posY - 6, posZ - 6, posX + 6, posY + 6, posZ + 6))) {
            if (obj instanceof Glowin) continue;
            EntityLivingBase entity = (EntityLivingBase) obj;
            if (worldObj.isRemote) GlowOutline.mark(entity);
            else {
                PotionEffect effect = entity.getActivePotionEffect(Potion.nightVision);
                if (effect == null || effect.getDuration() < 220)
                    entity.addPotionEffect(new PotionEffect(Potion.nightVision.id, 300));
            }
        }
    }

}
