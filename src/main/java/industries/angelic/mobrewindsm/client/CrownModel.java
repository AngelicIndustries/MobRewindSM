package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;

public final class CrownModel extends ModelBiped {

    private static final CrownModel MODEL = new CrownModel();

    private CrownModel() {
        LayerData layer = new LayerData(this, "Modelinfernal_crown");
        bipedHead = layer.bones.get("Head");
        bipedHeadwear.isHidden = bipedLeftLeg.isHidden = bipedRightLeg.isHidden = bipedBody.isHidden = bipedLeftArm.isHidden = bipedRightArm.isHidden = true;
    }

    public static ModelBiped worn(EntityLivingBase entity) {
        MODEL.isSneak = entity.isSneaking();
        MODEL.isChild = entity.isChild();
        MODEL.isRiding = entity.isRiding();
        MODEL.onGround = entity.swingProgress;
        return MODEL;
    }
}
