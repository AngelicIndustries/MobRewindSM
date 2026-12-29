package industries.angelic.mobrewindsm.common.wild;

import java.util.Collections;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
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
import industries.angelic.mobrewindsm.common.ModernSound;

public final class StoneGolem extends EntityTameable {

    private static final NavProfile NAV = NavProfile.MODERN_WALKER;
    static final Behavior<StoneGolem> BRAIN = Behavior
        .builder(
            Nodes.parallel(
                "stone_golem",
                ModernGoals.<StoneGolem>goalSelector()
                    .add(0, "stay", m -> new SitWhenOrderedToGoal<>(m, NAV))
                    .add(1, "follow", m -> new FollowOwnerGoal<>(m, NAV, 1, 5, 2, false))
                    .add(2, "roam", m -> new RandomStrollGoal<>(m, NAV, .8))
                    .add(3, "look", m -> new LookGoals.RandomLookAround<>(m, NAV))
                    .add(4, "float", m -> new FloatGoal<>(m, NAV))
                    .build(),
                ModernGoals.<StoneGolem>controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    public StoneGolem(World world) {
        super(world);
        setSize(.7F, 1);
        stepHeight = 1;
        experienceValue = 1;
        func_110163_bv();
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public int getTotalArmorValue() {
        return 4;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Override
    public StoneGolem createChild(EntityAgeable mate) {
        return new StoneGolem(worldObj);
    }

    @Override
    protected String getLivingSound() {
        return ModernSound.STONE_HIT.id;
    }

    @Override
    protected String getHurtSound() {
        return ModernSound.DRIPSTONE_FALL.id;
    }

    @Override
    protected String getDeathSound() {
        return ModernSound.LODESTONE_BREAK.id;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound(ModernSound.STONE_STEP.id, .15F, 1);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.25);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damage, float amount) {
        return damage != DamageSource.cactus && damage != DamageSource.drown && super.attackEntityFrom(damage, amount);
    }

    void bind(EntityPlayer owner) {
        setTamed(true);
        func_152115_b(
            owner.getUniqueID()
                .toString());
        if (worldObj instanceof WorldServer world)
            world.func_147487_a("happyVillager", posX, posY, posZ, 10, .2, .2, .2, .02);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!Config.stoneGolems) return false;
        if (isTamed() && (!func_152114_e(player) || player.getHeldItem() != null)) return false;
        if (worldObj.isRemote) return true;
        String message;
        if (!isTamed()) {
            bind(player);
            message = "bound";
        } else {
            boolean stay = !SitWhenOrderedToGoal.isOrderedToSit(this);
            aiSit.setSitting(stay);
            setSitting(stay);
            message = stay ? "stay" : "follow";
        }
        player.addChatMessage(new ChatComponentTranslation("mobrewindsm.stone_golem." + message));
        return true;
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && !Config.stoneGolems) {
            setDead();
            return;
        }
        super.onUpdate();
        if (worldObj.isRemote || ticksExisted % 10 != 0 || !isTamed() || !isEntityAlive()) return;
        EntityLivingBase owner = getOwner();
        if (owner == null || !owner.boundingBox
            .intersectsWith(AxisAlignedBB.getBoundingBox(posX - 8, posY - 8, posZ - 8, posX + 8, posY + 8, posZ + 8)))
            return;
        PotionEffect affinity = new PotionEffect(Config.stoneAffinityPotionId, 120);
        affinity.setCurativeItems(Collections.emptyList());
        owner.addPotionEffect(affinity);
    }

    public static final class Affinity {

        @SubscribeEvent
        public void tick(LivingEvent.LivingUpdateEvent event) {
            EntityLivingBase e = event.entityLiving;
            if (e.worldObj.isRemote || e.ticksExisted % 10 != 0 || !e.isPotionActive(Config.stoneAffinityPotionId))
                return;
            ItemStack held = e.getHeldItem();
            if (held == null) return;
            Item item = held.getItem();
            if (item == Items.stone_pickaxe || item == Items.stone_axe
                || item == Items.stone_sword
                || item == Items.stone_shovel
                || item == Items.stone_hoe) e.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 10, 4, false));
        }
    }
}
