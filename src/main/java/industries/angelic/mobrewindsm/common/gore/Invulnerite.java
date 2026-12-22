package industries.angelic.mobrewindsm.common.gore;

import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

import com.google.common.collect.Multimap;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.Config;
import industries.angelic.mobrewindsm.MobRewindSM;
import industries.angelic.mobrewindsm.client.InvulneriteModel;

public final class Invulnerite {

    private static final ItemArmor.ArmorMaterial ARMOR = EnumHelper
        .addArmorMaterial("MOBREWINDSM_INVULNERITE", 37, new int[] { 4, 9, 7, 4 }, 20);
    static final Item NUGGET = new Material(true);
    static final Item CHUNK = new Material(false);

    private Invulnerite() {}

    public static void register() {
        EntityRegistry
            .registerModEntity(FireproofDrop.class, "invulnerite_drop", 6, MobRewindSM.instance, 64, 20, true);
        register(NUGGET, "nugget");
        register(CHUNK, "chunk");
        register(InvulneriteUpgrade.TEMPLATE, "upgrade_template");
        if (Config.invulnerite) {
            OreDictionary.registerOre("nuggetInvulnerite", NUGGET);
            OreDictionary.registerOre("chunkInvulnerite", CHUNK);
            GameRegistry.addSmelting(WrongDeepslate.FREE[4], new ItemStack(NUGGET), 1F);
            GameRegistry.addRecipe(new ItemStack(CHUNK), "nnn", "nnn", "nnn", 'n', NUGGET);
            GameRegistry.addShapelessRecipe(new ItemStack(NUGGET, 9), CHUNK);
        }
        register(new Armor(0), "armor_helmet");
        register(new Armor(1), "armor_chestplate");
        register(new Armor(2), "armor_leggings");
        register(new Armor(3), "armor_boots");
        register(new Sword(), "sword");
        register(new Pick(), "pickaxe");
        register(new Axe(), "axe");
        register(new Shovel(), "shovel");
        register(new Hoe(), "hoe");
    }

    private static void register(Item item, String suffix) {
        String id = "invulnerite_" + suffix;
        item.setUnlocalizedName("mobrewindsm." + id);
        item.setTextureName("mobrewindsm:" + id.replace("armor_", ""));
        if (!Config.invulnerite || item instanceof ItemArmor && !Config.invulneriteArmor) item.setCreativeTab(null);
        GameRegistry.registerItem(item, id);
    }

    static ItemStack unbreakable(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        if (!stack.getTagCompound()
            .getBoolean("Unbreakable"))
            stack.getTagCompound()
                .setBoolean("Unbreakable", true);
        return stack;
    }

    private static final class Armor extends ItemArmor {

        private final UUID resistance;

        Armor(int slot) {
            super(ARMOR, 0, slot);
            resistance = new UUID(0x18cc3510756244bdL, 0x948e4b46bc53e030L + slot);
        }

        @Override
        public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
            Multimap<String, AttributeModifier> attributes = super.getAttributeModifiers(stack);
            attributes.put(
                SharedMonsterAttributes.knockbackResistance.getAttributeUnlocalizedName(),
                new AttributeModifier(resistance, "Invulnerite", .1, 0));
            return attributes;
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity wearer, int slot, String type) {
            return "mobrewindsm:textures/models/armor/invulnerite_armor_layer_" + (slot == 2 ? 2 : 1) + ".png";
        }

        @Override
        @SideOnly(Side.CLIENT)
        public ModelBiped getArmorModel(EntityLivingBase wearer, ItemStack stack, int slot) {
            return slot < 2 ? InvulneriteModel.worn(wearer, slot) : null;
        }

        @Override
        public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
            unbreakable(stack);
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            unbreakable(stack);
        }

        @Override
        public void setDamage(ItemStack stack, int damage) {
            unbreakable(stack);
        }
    }

    private static final class Material extends Item {

        private final boolean fireproof;

        Material(boolean fireproof) {
            this.fireproof = fireproof;
            setCreativeTab(CreativeTabs.tabMaterials);
        }

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.rare;
        }

        @Override
        public boolean hasCustomEntity(ItemStack stack) {
            return fireproof;
        }

        @Override
        public Entity createEntity(World world, Entity original, ItemStack stack) {
            return new FireproofDrop(world, original);
        }
    }

    public static final class FireproofDrop extends EntityItem {

        public FireproofDrop(World world) {
            super(world);
            isImmuneToFire = true;
        }

        FireproofDrop(World world, Entity original) {
            this(world);
            NBTTagCompound data = new NBTTagCompound();
            original.writeToNBT(data);
            readFromNBT(data);
            delayBeforeCanPickup = ((EntityItem) original).delayBeforeCanPickup;
        }

        @Override
        public boolean attackEntityFrom(DamageSource source, float amount) {
            return !source.isFireDamage() && super.attackEntityFrom(source, amount);
        }
    }

    // Legacy tools add fixed weapon bonuses, so the material supplies the remaining attack damage.
    private static Item.ToolMaterial tier(String name, int bonus) {
        return EnumHelper.addToolMaterial("MOBREWINDSM_INVULNERITE_" + name, 4, 2691, 11, bonus, 15);
    }

    private static final class Sword extends ItemSword {

        Sword() {
            super(tier("SWORD", 4));
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            unbreakable(stack);
        }

        @Override
        public void setDamage(ItemStack stack, int damage) {
            unbreakable(stack);
        }

        @Override
        public boolean hasCustomEntity(ItemStack stack) {
            return true;
        }

        @Override
        public Entity createEntity(World world, Entity original, ItemStack stack) {
            return new FireproofDrop(world, original);
        }
    }

    private static final class Pick extends ItemPickaxe {

        Pick() {
            super(tier("PICK", 2));
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            unbreakable(stack);
        }

        @Override
        public void setDamage(ItemStack stack, int damage) {
            unbreakable(stack);
        }

        @Override
        public boolean hasCustomEntity(ItemStack stack) {
            return true;
        }

        @Override
        public Entity createEntity(World world, Entity original, ItemStack stack) {
            return new FireproofDrop(world, original);
        }
    }

    private static final class Axe extends ItemAxe {

        Axe() {
            super(tier("AXE", 6));
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            unbreakable(stack);
        }

        @Override
        public void setDamage(ItemStack stack, int damage) {
            unbreakable(stack);
        }

        @Override
        public boolean hasCustomEntity(ItemStack stack) {
            return true;
        }

        @Override
        public Entity createEntity(World world, Entity original, ItemStack stack) {
            return new FireproofDrop(world, original);
        }
    }

    private static final class Shovel extends ItemSpade {

        Shovel() {
            super(tier("SHOVEL", 2));
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            unbreakable(stack);
        }

        @Override
        public void setDamage(ItemStack stack, int damage) {
            unbreakable(stack);
        }

        @Override
        public boolean hasCustomEntity(ItemStack stack) {
            return true;
        }

        @Override
        public Entity createEntity(World world, Entity original, ItemStack stack) {
            return new FireproofDrop(world, original);
        }
    }

    private static final class Hoe extends ItemHoe {

        Hoe() {
            super(tier("HOE", 2));
            setHarvestLevel("hoe", 4);
        }

        @Override
        public float getDigSpeed(ItemStack stack, Block block, int meta) {
            if (block.getMaterial() == net.minecraft.block.material.Material.leaves || block == Blocks.hay_block
                || block == Blocks.sponge
                || block.isToolEffective("hoe", meta)) return 11;
            return super.getDigSpeed(stack, block, meta);
        }

        @Override
        public int getItemEnchantability() {
            return 15;
        }

        @Override
        public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
            Multimap<String, AttributeModifier> map = super.getAttributeModifiers(stack);
            map.put(
                SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
                new AttributeModifier(field_111210_e, "Tool modifier", 2, 0));
            return map;
        }

        @Override
        public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
            unbreakable(stack);
        }

        @Override
        public void setDamage(ItemStack stack, int damage) {
            unbreakable(stack);
        }

        @Override
        public boolean hasCustomEntity(ItemStack stack) {
            return true;
        }

        @Override
        public Entity createEntity(World world, Entity original, ItemStack stack) {
            return new FireproofDrop(world, original);
        }
    }
}
