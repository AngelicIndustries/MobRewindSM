package industries.angelic.mobrewindsm.common;

import java.util.UUID;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Vanilla 1.7 also applies item attribute modifiers to the held stack. Count only matching armor slots. */
public abstract class ResistantArmor extends ItemArmor {

    private static final UUID RESISTANCE = UUID.fromString("bbc16ccb-9657-443b-9d52-bc57160486bb");
    private final double resistance;

    protected ResistantArmor(ArmorMaterial material, int slot, double resistance) {
        super(material, 0, slot);
        this.resistance = resistance;
    }

    public static final class Equipment {

        @SubscribeEvent
        public void update(LivingEvent.LivingUpdateEvent event) {
            EntityLivingBase wearer = event.entityLiving;
            if (wearer.worldObj.isRemote) return;
            double total = 0;
            for (int slot = 1; slot <= 4; slot++) {
                ItemStack stack = wearer.getEquipmentInSlot(slot);
                if (stack != null && stack.getItem() instanceof ResistantArmor piece && piece.armorType == 4 - slot)
                    total += piece.resistance;
            }
            IAttributeInstance attr = wearer.getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
            if (attr == null) return;
            AttributeModifier old = attr.getModifier(RESISTANCE);
            if (old != null) {
                if (old.getAmount() == total) return;
                attr.removeModifier(old);
            }
            if (total > 0)
                attr.applyModifier(new AttributeModifier(RESISTANCE, "SM worn armor", total, 0).setSaved(false));
        }
    }
}
