package industries.angelic.mobrewindsm.client;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.depensurer.api.DepEnsurerAPI;
import industries.angelic.mobrewindsm.MobRewindSM;

public final class BlockLayerModel implements ISimpleBlockRenderingHandler {

    private final String name;
    private final int id;
    private final boolean horizontal;

    public BlockLayerModel(String name, int id, boolean horizontal) {
        this.name = name;
        this.id = id;
        this.horizontal = horizontal;
    }

    private static final String[] SIDES = { "north", "east", "south", "west", "up", "down" };
    // Corner bits select the high X, Y and Z coordinates of each cube.
    private static final int[][] CORNERS = { { 3, 1, 0, 2 }, { 7, 5, 1, 3 }, { 6, 4, 5, 7 }, { 2, 0, 4, 6 },
        { 2, 6, 7, 3 }, { 4, 0, 1, 5 } };
    private static final int[][] NORMAL = { { 0, 0, -1 }, { 1, 0, 0 }, { 0, 0, 1 }, { -1, 0, 0 }, { 0, 1, 0 },
        { 0, -1, 0 } };
    private final List<JsonObject> cubes = new ArrayList<>();

    private void load() {
        if (!cubes.isEmpty()) return;
        try (Reader reader = new InputStreamReader(
            DepEnsurerAPI.open(MobRewindSM.MODID, "sm112", "assets/skarrier_mobs/models/custom/" + name + ".json"),
            StandardCharsets.UTF_8)) {
            for (JsonElement element : new JsonParser().parse(reader)
                .getAsJsonObject()
                .getAsJsonArray("elements")) cubes.add(element.getAsJsonObject());
        } catch (IOException ex) {
            throw new IllegalStateException("Missing block model " + name, ex);
        }
    }

    @Override
    public int getRenderId() {
        return id;
    }

    @Override
    public boolean shouldRender3DInInventory(int id) {
        return true;
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int id, RenderBlocks renderer) {
        Tessellator.instance.startDrawingQuads();
        draw(block.getIcon(0, 0), -.5, -.5, -.5, horizontal ? 2 : 0, true);
        Tessellator.instance.draw();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int id,
        RenderBlocks renderer) {
        Tessellator.instance.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        draw(
            renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, 0),
            x,
            y,
            z,
            horizontal ? world.getBlockMetadata(x, y, z) & 3 : 0,
            false);
        return true;
    }

    private void draw(IIcon icon, double x, double y, double z, int facing, boolean inventory) {
        load();
        Tessellator t = Tessellator.instance;
        for (JsonObject cube : cubes) {
            JsonArray lo = cube.getAsJsonArray("from"), hi = cube.getAsJsonArray("to");
            JsonObject rotation = cube.getAsJsonObject("rotation");
            double radians = rotation == null ? 0
                : Math.toRadians(
                    rotation.get("angle")
                        .getAsDouble());
            double sin = Math.sin(radians), cos = Math.cos(radians);
            JsonArray pivot = radians == 0 ? null : rotation.getAsJsonArray("origin");
            double py = pivot == null ? 0
                : pivot.get(1)
                    .getAsDouble() / 16;
            double pz = pivot == null ? 0
                : pivot.get(2)
                    .getAsDouble() / 16;
            for (int i = 0; i < SIDES.length; i++) {
                JsonObject face = cube.getAsJsonObject("faces")
                    .getAsJsonObject(SIDES[i]);
                if (face == null) continue;
                JsonArray uv = face.getAsJsonArray("uv");
                int angle = face.has("rotation") ? face.get("rotation")
                    .getAsInt() / 90 : 0;
                int side = i < 4 ? (i + facing) % 4 : i;
                int[] n = NORMAL[side];
                if (inventory) t.setNormal(n[0], n[1], n[2]);
                else {
                    float light = side == 4 ? 1 : side == 5 ? .5F : side % 2 == 0 ? .8F : .6F;
                    t.setColorOpaque_F(light, light, light);
                }
                for (int j = 0; j < 4; j++) {
                    int index = CORNERS[i][j], k = (j + angle) % 4;
                    double a = ((index & 1) == 0 ? lo : hi).get(0)
                        .getAsDouble() / 16;
                    double b = ((index & 2) == 0 ? lo : hi).get(1)
                        .getAsDouble() / 16;
                    double c = ((index & 4) == 0 ? lo : hi).get(2)
                        .getAsDouble() / 16;
                    // The three unfinished golem models tilt the head pieces about their X pivots.
                    if (pivot != null) {
                        double dy = b - py, dz = c - pz;
                        b = py + dy * cos - dz * sin;
                        c = pz + dy * sin + dz * cos;
                    }
                    for (int turn = 0; turn < facing; turn++) {
                        double old = a;
                        a = 1 - c;
                        c = old;
                    }
                    t.addVertexWithUV(
                        x + a,
                        y + b,
                        z + c,
                        icon.getInterpolatedU(
                            uv.get(k < 2 ? 0 : 2)
                                .getAsDouble()),
                        icon.getInterpolatedV(
                            uv.get(k == 0 || k == 3 ? 1 : 3)
                                .getAsDouble()));
                }
            }
        }
    }
}
