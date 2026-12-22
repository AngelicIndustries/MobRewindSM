package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public final class PauldronModel extends ModelBiped {

    private static final PauldronModel INSTANCE = new PauldronModel();

    private PauldronModel() {
        LayerData data = new LayerData(this, "Modelcrushing_pauldron");
        bipedBody = data.bones.get("Body");
        bipedLeftArm = data.bones.get("Left_Arm");
        bipedRightArm = data.bones.get("Right_Arm");
        bipedHead.isHidden = bipedHeadwear.isHidden = bipedLeftLeg.isHidden = bipedRightLeg.isHidden = true;
    }

    public static ModelBiped worn(EntityLivingBase e) {
        INSTANCE.isSneak = e.isSneaking();
        INSTANCE.isChild = e.isChild();
        INSTANCE.isRiding = e.isRiding();
        INSTANCE.heldItemRight = e.getHeldItem() == null ? 0 : e instanceof EntityPlayer p && p.isBlocking() ? 3 : 1;
        INSTANCE.onGround = e.swingProgress;
        return INSTANCE;
    }
}
