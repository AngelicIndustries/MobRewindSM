package industries.angelic.mobrewindsm.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/**
 * The parts a Zombiflore has besides a zombie's, for a mod that draws it on its own rig. Even Mo' Bends calls these by
 * reflection: keep the names and signatures. Bind the Zombiflore's texture first.
 */
public final class ZombifloreParts {

    private static ModelRenderer[] petals;
    private static ModelRenderer upperArm, lowerArm;

    private ZombifloreParts() {}

    private static void load() {
        if (petals != null) return;
        ModelBase model = new ModelBase() {};
        LayerData mesh = new LayerData(model, "Modelzombiflore");
        ModelRenderer arm = mesh.bones.get("armright1");
        upperArm = new ModelRenderer(model);
        upperArm.cubeList.add(arm.cubeList.get(0));
        lowerArm = new ModelRenderer(model);
        lowerArm.cubeList.add(arm.cubeList.get(1));
        petals = new ModelRenderer[] { mesh.bones.get("petal1"), mesh.bones.get("petal2"), mesh.bones.get("petal3") };
    }

    /** Draws the petals around the neck, in the frame of the body, whose pivot is at the hips. */
    public static void renderPetals(float unit) {
        load();
        for (ModelRenderer petal : petals) petal.render(unit);
    }

    /** Draws the right arm above the elbow, in the frame of the shoulder. The elbow is 6 pixels below it. */
    public static void renderUpperArm(float unit) {
        load();
        upperArm.render(unit);
    }

    /** Draws the right arm below the elbow, in the frame of the shoulder. */
    public static void renderLowerArm(float unit) {
        load();
        lowerArm.render(unit);
    }
}
