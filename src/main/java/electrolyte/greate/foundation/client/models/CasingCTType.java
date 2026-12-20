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

    @Override
    public int getTextureIndex(CTContext context) {
        if (!context.up && !context.down && !context.left && !context.right) {
            return -1;
        }
        // 四面都连接时，原版逻辑还会根据四个对角邻居选择不同的 tile
        // （无对角连接需要 2x2 拐角标记，有对角连接则是纯内部纹理）
        return AllCTTypes.OMNIDIRECTIONAL.getTextureIndex(context);
    }
}
