package industries.angelic.mobrewindsm.common.steel;

import java.util.Locale;
import java.util.UUID;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

import com.google.common.collect.Multimap;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindsm.client.AlloyModel;
import industries.angelic.mobrewindsm.common.ModernHoe;

public final class Alloy {

    private static final String[] SLOTS = { "helmet", "chestplate", "leggings", "boots" };
    private final String key, armorKey, model;
    private final int level, uses, enchantability;
    public final Item ingot = new Item(), sword, pickaxe, axe, shovel, hoe;
    public final ItemArmor[] armor = new ItemArmor[4];

    Alloy(String key, String armorKey, String model, int level, int uses, int enchantability, int speed, int axeSpeed,
        int hoeSpeed, int swordDamage, int pickDamage, int axeDamage, int shovelDamage, int hoeDamage, int armorEnchant,
        int[] defense, double resistance) {
        this.key = key;
        this.armorKey = armorKey;
        this.model = model;
        this.level = level;
        this.uses = uses;
        this.enchantability = enchantability;
        sword = new ItemSword(tier("sword", speed, swordDamage - 4));
        pickaxe = new ItemPickaxe(tier("pickaxe", speed, pickDamage - 2)) {};
        axe = new ItemAxe(tier("axe", axeSpeed, axeDamage - 3)) {};
        shovel = new ItemSpade(tier("shovel", speed, shovelDamage - 1));
        hoe = new ModernHoe(tier("hoe", hoeSpeed, hoeDamage)) {

            @Override
            public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
                float hx, float hy, float hz) {
                boolean soil = world.getBlock(x, y, z) == Blocks.grass || world.getBlock(x, y, z) == Blocks.dirt;
                boolean used = super.onItemUse(stack, player, world, x, y, z, side, hx, hy, hz);
                if (used && soil
                    && !world.isRemote
                    && world.getBlock(x, y, z) == Blocks.farmland
                    && Alloy.this == DeepAlloy.SET) DeepAlloy.experience(player, stack, 1);
                return used;
            }

            @Override
            public boolean getIsRepairable(ItemStack stack, ItemStack repair) {
                return repair.getItem() == ingot;
            }
        };
        ItemArmor.ArmorMaterial material = EnumHelper
            .addArmorMaterial(materialName("armor"), 37, defense, armorEnchant);
        for (int slot = 0; slot < 4; slot++) armor[slot] = new Plate(material, slot, resistance);
    }

    private String materialName(String part) {
        return "MOBREWINDSM_" + (key + "_" + part).toUpperCase(Locale.ROOT);
    }

    private Item.ToolMaterial tier(String tool, int speed, int bonus) {
        return EnumHelper.addToolMaterial(materialName(tool), level, uses, speed, bonus, enchantability)
            .setRepairItem(new ItemStack(ingot));
    }

    void register(boolean enabled) {
        register(ingot, key + "_ingot", enabled ? CreativeTabs.tabMaterials : null);
        CreativeTabs tools = enabled ? CreativeTabs.tabTools : null, combat = enabled ? CreativeTabs.tabCombat : null;
        register(sword, key + "_sword", combat);
        register(axe, key + "_axe", tools);
        register(pickaxe, key + "_pickaxe", tools);
        register(shovel, key + "_shovel", tools);
        register(hoe, key + "_hoe", tools);
        for (int i = 0; i < 4; i++) register(armor[i], armorKey + "_" + SLOTS[i], combat);
    }

    static void register(Item item, String name, CreativeTabs tab) {
        item.setTextureName("mobrewindsm:" + name.replace("deep_alloy_armor_", "deep_alloy_"))
            .setUnlocalizedName("mobrewindsm." + name)
            .setCreativeTab(tab);
        GameRegistry.registerItem(item, name);
    }

    void tools(ItemStack handle) {
        GameRegistry.addRecipe(new ItemStack(sword), "i", "i", "s", 'i', ingot, 's', handle);
        GameRegistry.addRecipe(new ItemStack(axe), "ii", "is", " s", 'i', ingot, 's', handle);
        GameRegistry.addRecipe(new ItemStack(pickaxe), "iii", " s ", " s ", 'i', ingot, 's', handle);
        GameRegistry.addRecipe(new ItemStack(shovel), "i", "s", "s", 'i', ingot, 's', handle);
        GameRegistry.addRecipe(new ItemStack(hoe), "ii", " s", " s", 'i', ingot, 's', handle);
    }

    boolean tool(Item item) {
        return item == axe || item == pickaxe || item == shovel || item == hoe;
    }

    int count(EntityLivingBase e) {
        int n = 0;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = e.getEquipmentInSlot(4 - i);
            if (stack != null && stack.getItem() == armor[i]) n++;
        }
        return n;
    }

    private final class Plate extends ItemArmor {

        private final AttributeModifier modifier;

        Plate(ArmorMaterial material, int slot, double resistance) {
            super(material, 0, slot);
            modifier = new AttributeModifier(
                UUID.nameUUIDFromBytes((key + SLOTS[slot]).getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                key,
                resistance,
                0);
        }

        @Override
        public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
            Multimap<String, AttributeModifier> attrs = super.getAttributeModifiers(stack);
            if (modifier.getAmount() != 0)
                attrs.put(SharedMonsterAttributes.knockbackResistance.getAttributeUnlocalizedName(), modifier);
            return attrs;
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack repair) {
            return repair.getItem() == ingot;
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
            return "mobrewindsm:textures/models/armor/" + armorKey + "_layer_" + (slot == 2 ? 2 : 1) + ".png";
        }

        @Override
        @SideOnly(Side.CLIENT)
        public ModelBiped getArmorModel(EntityLivingBase wearer, ItemStack stack, int slot) {
            if (slot >= 2 && key.equals("resisteel")) return null;
            return AlloyModel.worn(wearer, this, model, slot);
        }
    }
}
