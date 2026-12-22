package industries.angelic.mobrewindsm.client;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;

public final class AlloyModel extends ModelBiped {

    private static final Map<Item, AlloyModel> MODELS = new IdentityHashMap<>();

    private AlloyModel(String model, int slot) {
        LayerData layer = new LayerData(this, model);
        bipedHeadwear.isHidden = bipedHead.isHidden = bipedLeftLeg.isHidden = bipedRightLeg.isHidden = bipedBody.isHidden = bipedLeftArm.isHidden = bipedRightArm.isHidden = true;
        if (slot == 0) bipedHead = layer.bones.get("Head");
        else if (slot == 1) {
            bipedBody = layer.bones.get("Body");
            bipedLeftArm = layer.bones.get("Left_Arm");
            bipedRightArm = layer.bones.get("Right_Arm");
        } else {
            bipedLeftLeg = layer.bones.get("Left_Leg");
            bipedRightLeg = layer.bones.get("Right_Leg");
        }
    }

    public static ModelBiped worn(EntityLivingBase e, Item item, String model, int slot) {
        AlloyModel armor = MODELS.computeIfAbsent(item, k -> new AlloyModel(model, slot));
        armor.isSneak = e.isSneaking();
        armor.isRiding = e.isRiding();
        armor.isChild = e.isChild();
        armor.onGround = e.swingProgress;
        armor.heldItemRight = e.getHeldItem() == null ? 0 : 1;
        return armor;
    }
}
