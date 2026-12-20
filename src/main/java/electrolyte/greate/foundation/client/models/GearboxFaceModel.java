package electrolyte.greate.foundation.client.models;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.Direction;

import java.util.EnumSet;
import java.util.Set;

/**
 * 为特殊齿轮箱生成面类型正确的方块模型：
 * - 有传动杆的面：2px 机壳边框 + 向下凹 2px 的 #1 核心面板（黑色轴孔）。
 * - 无传动杆的面：2px 机壳边框 + 与边框齐平的机壳中心板。
 * 这样每个面的“透明/不透明”观感都由它到底是轴面还是盲板决定。
 */
public final class GearboxFaceModel {

    private static final float[] CORNER_UV = {0, 0, 2, 2};
    private static final float[] EDGE_X_UV = {0, 0, 12, 2};
    private static final float[] EDGE_Y_UV = {0, 0, 2, 12};
    private static final float[] CENTER_UV = {2, 2, 14, 14};

    private GearboxFaceModel() {
    }

    public static JsonObject create(String casingTexture, String gearboxTexture, Set<Direction> shaftFaces) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("0", casingTexture);
        textures.addProperty("1", gearboxTexture);
        textures.addProperty("particle", casingTexture);
        model.add("textures", textures);

        JsonArray elements = new JsonArray();
        addFrame(elements);
        for (Direction face : Direction.values()) {
            if (shaftFaces.contains(face)) {
                addCorePanel(elements, face);
            } else {
                addFlatPanel(elements, face);
            }
        }
        model.add("elements", elements);
        return model;
    }

    private static void addFrame(JsonArray elements) {
        // 8 个 2x2x2 角块
        for (int x = 0; x <= 1; x++) {
            for (int y = 0; y <= 1; y++) {
                for (int z = 0; z <= 1; z++) {
                    float x0 = x == 0 ? 0 : 14;
                    float y0 = y == 0 ? 0 : 14;
                    float z0 = z == 0 ? 0 : 14;
                    addCuboid(elements, x0, y0, z0, x0 + 2, y0 + 2, z0 + 2, CORNER_UV, "#0", null);
                }
            }
        }

        // 12 条 2x2x12 边框
        for (int y = 0; y <= 1; y++) {
            for (int z = 0; z <= 1; z++) {
                float y0 = y == 0 ? 0 : 14;
                float z0 = z == 0 ? 0 : 14;
                addCuboid(elements, 2, y0, z0, 14, y0 + 2, z0 + 2, EDGE_X_UV, "#0", null);
            }
        }
        for (int x = 0; x <= 1; x++) {
            for (int z = 0; z <= 1; z++) {
                float x0 = x == 0 ? 0 : 14;
                float z0 = z == 0 ? 0 : 14;
                addCuboid(elements, x0, 2, z0, x0 + 2, 14, z0 + 2, EDGE_Y_UV, "#0", null);
            }
        }
        for (int x = 0; x <= 1; x++) {
            for (int y = 0; y <= 1; y++) {
                float x0 = x == 0 ? 0 : 14;
                float y0 = y == 0 ? 0 : 14;
                addCuboid(elements, x0, y0, 2, x0 + 2, y0 + 2, 14, EDGE_Y_UV, "#0", null);
            }
        }
    }

    private static void addFlatPanel(JsonArray elements, Direction face) {
        float[] from;
        float[] to;
        switch (face) {
            case NORTH -> {
                from = new float[]{2, 2, 0};
                to = new float[]{14, 14, 2};
            }
            case SOUTH -> {
                from = new float[]{2, 2, 14};
                to = new float[]{14, 14, 16};
            }
            case EAST -> {
                from = new float[]{14, 2, 2};
                to = new float[]{16, 14, 14};
            }
            case WEST -> {
                from = new float[]{0, 2, 2};
                to = new float[]{2, 14, 14};
            }
            case UP -> {
                from = new float[]{2, 14, 2};
                to = new float[]{14, 16, 14};
            }
            case DOWN -> {
                from = new float[]{2, 0, 2};
                to = new float[]{14, 2, 14};
            }
            default -> throw new IllegalStateException();
        }
        addCuboid(elements, from[0], from[1], from[2], to[0], to[1], to[2], CENTER_UV, "#0", face);
    }

    private static void addCorePanel(JsonArray elements, Direction face) {
        float[] from;
        float[] to;
        switch (face) {
            case NORTH -> {
                from = new float[]{2, 2, 2};
                to = new float[]{14, 14, 3};
            }
            case SOUTH -> {
                from = new float[]{2, 2, 13};
                to = new float[]{14, 14, 14};
            }
            case EAST -> {
                from = new float[]{13, 2, 2};
                to = new float[]{14, 14, 14};
            }
            case WEST -> {
                from = new float[]{2, 2, 2};
                to = new float[]{3, 14, 14};
            }
            case UP -> {
                from = new float[]{2, 13, 2};
                to = new float[]{14, 14, 14};
            }
            case DOWN -> {
                from = new float[]{2, 2, 2};
                to = new float[]{14, 3, 14};
            }
            default -> throw new IllegalStateException();
        }
        addCuboid(elements, from[0], from[1], from[2], to[0], to[1], to[2], CENTER_UV, "#1", face);
    }

    private static void addCuboid(JsonArray elements, float x0, float y0, float z0,
                                  float x1, float y1, float z1, float[] uv,
                                  String texture, Direction onlyFace) {
        JsonObject element = new JsonObject();
        element.add("from", floatArray(x0, y0, z0));
        element.add("to", floatArray(x1, y1, z1));

        JsonObject faces = new JsonObject();
        for (Direction face : Direction.values()) {
            if (onlyFace != null && face != onlyFace) continue;
            JsonObject faceObj = new JsonObject();
            faceObj.add("uv", floatArray(uv[0], uv[1], uv[2], uv[3]));
            faceObj.addProperty("texture", texture);
            faces.add(faceName(face), faceObj);
        }
        element.add("faces", faces);
        elements.add(element);
    }

    private static JsonArray floatArray(float... values) {
        JsonArray array = new JsonArray();
        for (float value : values) array.add(value);
        return array;
    }

    private static String faceName(Direction face) {
        return face.getName();
    }

    public static Set<Direction> allFaces() {
        return EnumSet.allOf(Direction.class);
    }

    public static Set<Direction> axisEnds() {
        return EnumSet.of(Direction.UP, Direction.DOWN);
    }

    public static Set<Direction> pair(Direction a, Direction b) {
        return EnumSet.of(a, b);
    }
}
