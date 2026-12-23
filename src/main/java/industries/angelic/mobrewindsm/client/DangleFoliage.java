package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/** Crossed bamboo foliage anchored to the animated stalks, sharing the generated skin. */
final class DangleFoliage {

    static final int U = 16, V = 2, STAGES = 3;
    private final ModelRenderer[] branches = new ModelRenderer[8];

    DangleFoliage(ModelBase model, LayerData mesh) {
        for (int i = 0; i < 4; i++) {
            LayerData.Bone leg = mesh.bones.get("leg" + (i + 1));
            var stalk = leg.cubeList.get(0);
            for (int side = 0; side < 2; side++) {
                ModelRenderer branch = new ModelRenderer(model);
                branch.setRotationPoint(
                    (stalk.posX1 + stalk.posX2) / 2,
                    stalk.posY1 + (i < 2 ? 14 : 9),
                    (stalk.posZ1 + stalk.posZ2) / 2);
                branch.rotateAngleY = (float) (Math.PI * (.25 + .5 * side + .05 * i));
                for (int tier = 0; tier < STAGES; tier++) {
                    branch.setTextureOffset(U + 32 * tier, V);
                    branch.addBox(-8, 16 * tier, 0, 16, 16, 0);
                }
                leg.addChild(branch);
                branches[2 * i + side] = branch;
            }
        }
    }

    void show(boolean visible) {
        for (ModelRenderer branch : branches) branch.showModel = visible;
    }
}
