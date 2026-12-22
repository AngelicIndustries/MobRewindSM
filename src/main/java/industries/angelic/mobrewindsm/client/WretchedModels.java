package industries.angelic.mobrewindsm.client;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;

import com.geckolib.animatable.GeoItem;
import com.geckolib.constant.ItemRenderPerspective;
import com.geckolib.renderer.GeoItemRenderer;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.client.registry.RenderingRegistry;
import industries.angelic.mobrewindsm.common.steel.Steel;
import industries.angelic.mobrewindsm.common.wild.BehemothBlade;
import industries.angelic.mobrewindsm.common.wild.Claymore;
import industries.angelic.mobrewindsm.common.wild.FangShot;
import industries.angelic.mobrewindsm.common.wild.NetherGear;
import industries.angelic.mobrewindsm.common.wild.Shrapnel;
import industries.angelic.mobrewindsm.common.wild.WretchedGear;

public final class WretchedModels implements IResourceManagerReloadListener {

    private JsonObject barrier, blocking, morgenstern;
    private final Blade<Claymore> claymore = new Blade<>("wretched_claymore");
    private final Blade<BehemothBlade> behemoth = new Blade<>("behemoth_blade");

    private WretchedModels() {}

    public static void register() {
        WretchedModels models = new WretchedModels();
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(models);
        MinecraftForgeClient.registerItemRenderer(WretchedGear.CLAYMORE, models.claymore);
        MinecraftForgeClient.registerItemRenderer(NetherGear.BLADE, models.behemoth);
        MinecraftForgeClient.registerItemRenderer(WretchedGear.BARRIER, models.new Solid("forlorn_barrier"));
        MinecraftForgeClient.registerItemRenderer(Steel.MACE, models.new Solid("morgenstern"));
        RenderingRegistry.registerEntityRenderingHandler(Shrapnel.class, new Bolt());
        RenderingRegistry.registerEntityRenderingHandler(Shrapnel.Shard.class, new RenderSnowball(Shrapnel.LIGHT));
        RenderingRegistry.registerEntityRenderingHandler(Shrapnel.Heavy.class, new RenderSnowball(Shrapnel.HEAVY));
        RenderingRegistry.registerEntityRenderingHandler(FangShot.class, new Tooth());
        RenderingRegistry.registerEntityRenderingHandler(FangShot.Cleaving.class, new Tooth());
    }

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        claymore.settings = behemoth.settings = barrier = blocking = morgenstern = null;
    }

    private static JsonObject load(String path) {
        ResourceLocation id = new ResourceLocation("mobrewindsm", "models/" + path + ".json");
        try (Reader reader = new InputStreamReader(
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(id)
                .getInputStream(),
            StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader)
                .getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + id, e);
        }
    }

    private static float n(JsonArray array, int index) {
        return array.get(index)
            .getAsFloat();
    }

    private static void display(JsonObject model, String view) {
        JsonObject transform = model.getAsJsonObject("display")
            .getAsJsonObject(view);
        if (transform == null) return;
        JsonArray move = transform.getAsJsonArray("translation"), rotate = transform.getAsJsonArray("rotation"),
            scale = transform.getAsJsonArray("scale");
        if (move != null) GL11.glTranslatef(n(move, 0) / 16, n(move, 1) / 16, n(move, 2) / 16);
        if (rotate != null) {
            GL11.glRotatef(n(rotate, 0), 1, 0, 0);
            GL11.glRotatef(n(rotate, 1), 0, 1, 0);
            GL11.glRotatef(n(rotate, 2), 0, 0, 1);
        }
        if (scale != null) GL11.glScalef(n(scale, 0), n(scale, 1), n(scale, 2));
    }

    private void transform(JsonObject model, ItemRenderPerspective view) {
        if (view == ItemRenderPerspective.INVENTORY) {
            GL11.glTranslatef(8, 8, 0);
            GL11.glScalef(16, -16, 16);
            display(model, "gui");
        } else if (view == ItemRenderPerspective.ENTITY) display(model, "ground");
        else {
            // Undo the legacy equipped-item transforms before applying the asset's display settings.
            GL11.glTranslatef(.5F, .5F, .5F);
            if (view == ItemRenderPerspective.EQUIPPED_FIRST_PERSON) {
                if (model == blocking) {
                    GL11.glRotatef(-60, 0, 1, 0);
                    GL11.glRotatef(80, 1, 0, 0);
                    GL11.glRotatef(-30, 0, 1, 0);
                    GL11.glTranslatef(.5F, -.2F, 0);
                }
                GL11.glRotatef(-45, 0, 1, 0);
                GL11.glScalef(2.5F, 2.5F, 2.5F);
                GL11.glTranslatef(-.10F, model == claymore.settings || model == behemoth.settings ? .36F : .16F, -.15F);
            } else {
                GL11.glRotatef(-45, 0, 1, 0);
                GL11.glScalef(1.6F, 1.6F, 1.6F);
                GL11.glTranslatef(0, .125F, -.125F);
            }
            display(
                model,
                view == ItemRenderPerspective.EQUIPPED_FIRST_PERSON ? "firstperson_righthand"
                    : "thirdperson_righthand");
        }
    }

    private final class Blade<T extends net.minecraft.item.Item & GeoItem> extends GeoItemRenderer<T> {

        private JsonObject settings;
        private final String key;

        Blade(String key) {
            super(new RuntimeModel<T>(key) {

                private final ResourceLocation skin = new ResourceLocation(
                    "mobrewindsm:textures/items/" + key + ".png");

                @Override
                public ResourceLocation getTextureResource(T item) {
                    return skin;
                }
            });
            this.key = key;
        }

        @Override
        public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
            return type == ItemRenderType.ENTITY || helper == ItemRendererHelper.EQUIPPED_BLOCK;
        }

        @Override
        protected void applyRenderTransform(T item, ItemStack stack, ItemRenderPerspective view, float partial) {
            if (settings == null) settings = load("displaysettings/" + key);
            transform(settings, view);
        }
    }

    private static final class Bolt extends Tooth {

        private static final ResourceLocation SKIN = new ResourceLocation(
            "mobrewindsm:textures/entities/shrapnel_arrow_projectile.png");

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return SKIN;
        }
    }

    private static class Tooth extends Render {

        private static final ResourceLocation BLOODY = new ResourceLocation(
            "mobrewindsm:textures/entities/wretched_fang_bloody.png"),
            CLEAVING = new ResourceLocation("mobrewindsm:textures/entities/wretched_fang_cleaving.png");
        private LayerData mesh;

        @Override
        protected ResourceLocation getEntityTexture(Entity e) {
            return e instanceof FangShot.Cleaving ? CLEAVING : BLOODY;
        }

        @Override
        public void doRender(Entity e, double x, double y, double z, float yaw, float partial) {
            if (mesh == null) mesh = new LayerData(
                new ModelBase() {},
                e instanceof Shrapnel ? "Modelshrapnel_arrow" : "Modelwretched_fang_projectile");
            GL11.glPushMatrix();
            try {
                bindEntityTexture(e);
                GL11.glTranslated(x, y, z);
                GL11.glRotatef(e.prevRotationYaw + (e.rotationYaw - e.prevRotationYaw) * partial - 90, 0, 1, 0);
                GL11.glRotatef(90 + e.prevRotationPitch + (e.rotationPitch - e.prevRotationPitch) * partial, 0, 0, 1);
                mesh.root.render(1 / 16F);
            } finally {
                GL11.glPopMatrix();
            }
        }
    }

    private final class Solid implements IItemRenderer {

        private final ResourceLocation skin;

        Solid(String name) {
            skin = new ResourceLocation("mobrewindsm:textures/blocks/" + name + ".png");
        }

        @Override
        public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
            return type != ItemRenderType.FIRST_PERSON_MAP;
        }

        @Override
        public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
            return type == ItemRenderType.ENTITY || helper == ItemRendererHelper.EQUIPPED_BLOCK;
        }

        @Override
        public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
            JsonObject model;
            if (stack.getItem() == Steel.MACE) {
                if (morgenstern == null) morgenstern = load("custom/morgenstern");
                model = morgenstern;
            } else {
                if (barrier == null) {
                    barrier = load("custom/forlorn_barrier");
                    blocking = load("custom/forlorn_barrier_blocking");
                }
                boolean raised = data.length > 1 && data[1] instanceof EntityPlayer player
                    && player.isBlocking()
                    && player.getHeldItem() != null
                    && player.getHeldItem()
                        .getItem() == WretchedGear.BARRIER;
                model = raised ? blocking : barrier;
            }
            GL11.glPushMatrix();
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT);
            try {
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(skin);
                GL11.glDisable(GL11.GL_CULL_FACE);
                GL11.glColor4f(1, 1, 1, 1);
                transform(model, ItemRenderPerspective.valueOf(type.name()));
                GL11.glScalef(1 / 16F, 1 / 16F, 1 / 16F);
                GL11.glTranslatef(-8, -8, -8);
                for (JsonElement entry : model.getAsJsonArray("elements")) element(entry.getAsJsonObject());
            } finally {
                GL11.glPopAttrib();
                GL11.glPopMatrix();
            }
        }
    }

    // Four corner indices per face, in top left, bottom left, bottom right, top right order.
    private static final int[][] CORNERS = { { 3, 1, 0, 2 }, { 6, 4, 5, 7 }, { 2, 0, 4, 6 }, { 7, 5, 1, 3 },
        { 2, 6, 7, 3 }, { 4, 0, 1, 5 } };
    private static final int[][] NORMALS = { { 0, 0, -1 }, { 0, 0, 1 }, { -1, 0, 0 }, { 1, 0, 0 }, { 0, 1, 0 },
        { 0, -1, 0 } };
    private static final String[] FACES = { "north", "south", "west", "east", "up", "down" };

    private static void element(JsonObject part) {
        JsonArray from = part.getAsJsonArray("from"), to = part.getAsJsonArray("to");
        JsonObject faces = part.getAsJsonObject("faces"), rotation = part.getAsJsonObject("rotation");
        GL11.glPushMatrix();
        try {
            if (rotation != null) {
                JsonArray origin = rotation.getAsJsonArray("origin");
                String axis = rotation.get("axis")
                    .getAsString();
                GL11.glTranslatef(n(origin, 0), n(origin, 1), n(origin, 2));
                GL11.glRotatef(
                    rotation.get("angle")
                        .getAsFloat(),
                    axis.equals("x") ? 1 : 0,
                    axis.equals("y") ? 1 : 0,
                    axis.equals("z") ? 1 : 0);
                GL11.glTranslatef(-n(origin, 0), -n(origin, 1), -n(origin, 2));
            }
            GL11.glBegin(GL11.GL_QUADS);
            try {
                for (int f = 0; f < FACES.length; f++) {
                    JsonObject face = faces.getAsJsonObject(FACES[f]);
                    if (face == null) continue;
                    JsonArray uv = face.getAsJsonArray("uv");
                    GL11.glNormal3f(NORMALS[f][0], NORMALS[f][1], NORMALS[f][2]);
                    for (int v = 0; v < 4; v++) {
                        int corner = CORNERS[f][v];
                        GL11.glTexCoord2f(n(uv, v < 2 ? 0 : 2) / 16, n(uv, v == 1 || v == 2 ? 3 : 1) / 16);
                        GL11.glVertex3f(
                            n((corner & 1) == 0 ? from : to, 0),
                            n((corner & 2) == 0 ? from : to, 1),
                            n((corner & 4) == 0 ? from : to, 2));
                    }
                }
            } finally {
                GL11.glEnd();
            }
        } finally {
            GL11.glPopMatrix();
        }
    }
}
