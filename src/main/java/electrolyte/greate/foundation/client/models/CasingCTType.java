package electrolyte.greate.foundation.client.models;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.CTContext;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.ContextRequirement;
import electrolyte.greate.Greate;
import net.minecraft.resources.ResourceLocation;

/**
 * 机壳专用 CT 类型：
 * - 完全连接的面用 OMNIDIRECTIONAL 的 tile 0（无边框内部纹理）
 * - 四面都没有连接的面返回 -1，让 CTModel 保留基础模型（带 GT 边框）
 * 这样单个凸出的机壳也有边框，2×2 中心仍然无缝。
 */
public enum CasingCTType implements CTType {
    INSTANCE;

    private final ResourceLocation id = Greate.id("casing");

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public int getSheetSize() {
        return 8;
    }

    @Override
    public ContextRequirement getContextRequirement() {
        return AllCTTypes.OMNIDIRECTIONAL.getContextRequirement();
    }

    /**
     * 完全连接时不要用索引 0：图集里 (0,0) 紧挨着带边框的 tile，mipmap/线性采样会从相邻
     * tile 渗入深色边框像素，在平面接缝处形成黑边。这里改用四周都是内部纹理的中间 tile (4,4)。
     */
    private static final int FULLY_CONNECTED_INDEX = 4 * 8 + 4;

    @Override
    public int getTextureIndex(CTContext context) {
        if (!context.up && !context.down && !context.left && !context.right) {
            return -1;
        }
        if (context.up && context.down && context.left && context.right) {
            return FULLY_CONNECTED_INDEX;
        }
        return AllCTTypes.OMNIDIRECTIONAL.getTextureIndex(context);
    }
}
