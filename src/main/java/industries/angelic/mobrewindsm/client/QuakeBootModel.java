package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;

public final class QuakeBootModel extends ModelBiped {

    private static final QuakeBootModel MODEL = new QuakeBootModel();

    private QuakeBootModel() {
        LayerData layer = new LayerData(this, "Modeltremor_boots");
        bipedLeftLeg = layer.bones.get("Left_Leg");
        bipedRightLeg = layer.bones.get("Right_Leg");
        bipedHeadwear.isHidden = bipedHead.isHidden = bipedBody.isHidden = bipedLeftArm.isHidden = bipedRightArm.isHidden = true;
    }

    public static ModelBiped worn(EntityLivingBase entity) {
        MODEL.isSneak = entity.isSneaking();
        MODEL.isChild = entity.isChild();
        MODEL.isRiding = entity.isRiding();
        MODEL.onGround = entity.swingProgress;
        return MODEL;
    }
}
