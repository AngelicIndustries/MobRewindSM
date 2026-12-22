package industries.angelic.mobrewindsm.common;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.google.common.collect.Multimap;

/** In 1.7 a hoe normally only tills soil. Modern hoes are mining tools as well. */
public class ModernHoe extends ItemHoe {

    public ModernHoe(ToolMaterial tier) {
        super(tier);
        setHarvestLevel("hoe", tier.getHarvestLevel());
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z,
        EntityLivingBase user) {
        if (!world.isRemote && block.getBlockHardness(world, x, y, z) != 0) stack.damageItem(1, user);
        return true;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase victim, EntityLivingBase user) {
        stack.damageItem(2, user);
        return true;
    }

    @Override
    public float getDigSpeed(ItemStack stack, Block block, int meta) {
        if (block.getMaterial() == net.minecraft.block.material.Material.leaves || block == Blocks.hay_block
            || block == Blocks.sponge
            || block.isToolEffective("hoe", meta)) return theToolMaterial.getEfficiencyOnProperMaterial();
        return super.getDigSpeed(stack, block, meta);
    }

    @Override
    public int getItemEnchantability() {
        return theToolMaterial.getEnchantability();
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
        Multimap<String, AttributeModifier> map = super.getAttributeModifiers(stack);
        map.put(
            SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
            new AttributeModifier(field_111210_e, "Tool modifier", theToolMaterial.getDamageVsEntity(), 0));
        return map;
    }

}
