package electrolyte.greate.foundation.client.models;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.Direction;

import java.util.EnumSet;
import java.util.Set;

/**
 * 为特殊齿轮箱生成面类型正确的方块模型：
 * - 有传动杆的面：2px 机壳边框 + 向下凹 2px 的 #1 核心面板（黑色轴孔）。
 * - 无传动杆的面：完整机壳面，与机壳使用同一张贴图和 UV 分区，方便机壳 CTM 无缝融合。
 * 边框外露面按原版方块面的朝向投影到机壳贴图，内部凹槽面使用 #1 贴图，避免被机壳 CTM 误替换。
 */
public final class GearboxFaceModel {

    private static final float[] CORE_UV = {2, 2, 14, 14};
    private static final float[] INNER_UV = {2, 2, 4, 4};

    private GearboxFaceModel() {
    }

    public static JsonObject create(String casingTexture, String gearboxTexture, Set<Direction> shaftFaces) {
        return build(casingTexture, gearboxTexture, null, null, shaftFaces, false);
    }

    /** 物品栏平面图标：完整面用机壳面，轴面带凸起传动杆；用于 L 形 / 6 向 / 逆向齿轮箱。 */
    public static JsonObject createItem(String casingTexture, String gearboxTexture,
                                        String axisTexture, String axisTopTexture, Set<Direction> shaftFaces) {
        return build(casingTexture, gearboxTexture, axisTexture, axisTopTexture, shaftFaces, true);
    }

    private static JsonObject build(String casingTexture, String gearboxTexture,
                                    String axisTexture, String axisTopTexture,
                                    Set<Direction> shaftFaces, boolean item) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "block/block");

        JsonObject textures = new JsonObject();
        textures.addProperty("0", casingTexture);
        textures.addProperty("1", gearboxTexture);
        if (item) {
            textures.addProperty("1_0", axisTexture);
            textures.addProperty("1_1", axisTopTexture);
        }
        textures.addProperty("particle", casingTexture);
        model.add("textures", textures);

        JsonArray elements = new JsonArray();
        addFrame(elements);
        for (Direction face : Direction.values()) {
            if (shaftFaces.contains(face)) {
                addCorePanel(elements, face);
                if (item) addShaftNub(elements, face);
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
                    addFrameCuboid(elements, x0, y0, z0, x0 + 2, y0 + 2, z0 + 2);
                }
            }
        }

        // 12 条 2x2x12 边框
        for (int y = 0; y <= 1; y++) {
            for (int z = 0; z <= 1; z++) {
                float y0 = y == 0 ? 0 : 14;
                float z0 = z == 0 ? 0 : 14;
                addFrameCuboid(elements, 2, y0, z0, 14, y0 + 2, z0 + 2);
            }
        }
        for (int x = 0; x <= 1; x++) {
            for (int z = 0; z <= 1; z++) {
                float x0 = x == 0 ? 0 : 14;
                float z0 = z == 0 ? 0 : 14;
                addFrameCuboid(elements, x0, 2, z0, x0 + 2, 14, z0 + 2);
            }
        }
        for (int x = 0; x <= 1; x++) {
            for (int y = 0; y <= 1; y++) {
                float x0 = x == 0 ? 0 : 14;
                float y0 = y == 0 ? 0 : 14;
                addFrameCuboid(elements, x0, y0, 2, x0 + 2, y0 + 2, 14);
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
        addCuboid(elements, from[0], from[1], from[2], to[0], to[1], to[2], projectedUv(face, from[0], from[1], from[2], to[0], to[1], to[2]), "#0", face);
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
        addCuboid(elements, from[0], from[1], from[2], to[0], to[1], to[2], CORE_UV, "#1", face);
    }

    /**
     * 边框小方块：外露面使用机壳贴图并按世界坐标投影（与 cube_all 的朝向一致，机壳 CTM 可无缝替换）；
     * 其余面（主要是轴面孔的凹槽侧壁）使用 #1 传动箱贴图，避免被机壳 CTM 误当成机壳面替换。
     */
    private static void addFrameCuboid(JsonArray elements, float x0, float y0, float z0,
                                      float x1, float y1, float z1) {
        JsonObject element = new JsonObject();
        element.add("from", floatArray(x0, y0, z0));
        element.add("to", floatArray(x1, y1, z1));

        JsonObject faces = new JsonObject();
        for (Direction face : Direction.values()) {
            JsonObject faceObj = new JsonObject();
            if (isOuterFace(face, x0, y0, z0, x1, y1, z1)) {
                faceObj.add("uv", floatArray(projectedUv(face, x0, y0, z0, x1, y1, z1)));
                faceObj.addProperty("texture", "#0");
            } else {
                faceObj.add("uv", floatArray(INNER_UV.clone()));
                faceObj.addProperty("texture", "#1");
            }
            faces.add(faceName(face), faceObj);
        }
        element.add("faces", faces);
        elements.add(element);
    }

    private static boolean isOuterFace(Direction face, float x0, float y0, float z0,
                                       float x1, float y1, float z1) {
        return switch (face) {
            case NORTH -> z0 == 0;
            case SOUTH -> z1 == 16;
            case WEST -> x0 == 0;
            case EAST -> x1 == 16;
            case DOWN -> y0 == 0;
            case UP -> y1 == 16;
        };
    }

    /** 与 BlockFaceUV 的方块面朝向一致，返回该小面在 16x16 机壳贴图上的 UV 区域。 */
    private static float[] projectedUv(Direction face, float x0, float y0, float z0,
                                       float x1, float y1, float z1) {
        return switch (face) {
            case NORTH -> new float[]{16 - x1, 16 - y1, 16 - x0, 16 - y0};
            case SOUTH -> new float[]{x0, 16 - y1, x1, 16 - y0};
            case WEST -> new float[]{z0, 16 - y1, z1, 16 - y0};
            case EAST -> new float[]{16 - z1, 16 - y1, 16 - z0, 16 - y0};
            case UP -> new float[]{x0, z0, x1, z1};
            case DOWN -> new float[]{x0, 16 - z1, x1, 16 - z0};
        };
    }

    private static void addShaftNub(JsonArray elements, Direction face) {
        float[] from;
        float[] to;
        switch (face) {
            case NORTH -> { from = new float[]{6, 6, 0}; to = new float[]{10, 10, 2}; }
            case SOUTH -> { from = new float[]{6, 6, 14}; to = new float[]{10, 10, 16}; }
            case EAST -> { from = new float[]{14, 6, 6}; to = new float[]{16, 10, 10}; }
            case WEST -> { from = new float[]{0, 6, 6}; to = new float[]{2, 10, 10}; }
            case UP -> { from = new float[]{6, 14, 6}; to = new float[]{10, 16, 10}; }
            case DOWN -> { from = new float[]{6, 0, 6}; to = new float[]{10, 2, 10}; }
            default -> throw new IllegalStateException();
        }
        float[] capUv = {6, 6, 10, 10};
        float[] sideUv = {6, 0, 10, 16};
        JsonObject element = new JsonObject();
        element.add("from", floatArray(from[0], from[1], from[2]));
        element.add("to", floatArray(to[0], to[1], to[2]));
        JsonObject faces = new JsonObject();
        for (Direction d : Direction.values()) {
            if (d == face.getOpposite()) continue;
            JsonObject faceObj = new JsonObject();
            float[] uv = d == face ? capUv : sideUv;
            faceObj.add("uv", floatArray(uv[0], uv[1], uv[2], uv[3]));
            faceObj.addProperty("texture", d == face ? "#1_1" : "#1_0");
            faces.add(faceName(d), faceObj);
        }
        element.add("faces", faces);
        elements.add(element);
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
