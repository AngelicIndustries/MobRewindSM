package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;

public final class InvulneriteModel extends ModelBiped {

    private static final InvulneriteModel HELMET = new InvulneriteModel(true);
    private static final InvulneriteModel CHEST = new InvulneriteModel(false);

    private InvulneriteModel(boolean helmet) {
        LayerData layer = new LayerData(this, "Modelinvulnerite_armor");
        bipedHead = layer.bones.get("Head");
        bipedBody = layer.bones.get("Body");
        bipedLeftArm = layer.bones.get("Left_Arm");
        bipedRightArm = layer.bones.get("Right_Arm");
        bipedHeadwear.isHidden = bipedLeftLeg.isHidden = bipedRightLeg.isHidden = true;
        bipedHead.isHidden = !helmet;
        bipedBody.isHidden = bipedLeftArm.isHidden = bipedRightArm.isHidden = helmet;
    }

    public static ModelBiped worn(EntityLivingBase wearer, int slot) {
        InvulneriteModel model = slot == 0 ? HELMET : CHEST;
        model.isSneak = wearer.isSneaking();
        model.isChild = wearer.isChild();
        model.isRiding = wearer.isRiding();
        model.heldItemRight = wearer.getHeldItem() == null ? 0
            : wearer instanceof EntityPlayer p && p.isBlocking() ? 3 : 1;
        model.aimedBow = wearer instanceof EntityPlayer player && player.isUsingItem()
            && player.getItemInUse()
                .getItemUseAction() == EnumAction.bow;
        model.onGround = wearer.swingProgress;
        return model;
    }
}
