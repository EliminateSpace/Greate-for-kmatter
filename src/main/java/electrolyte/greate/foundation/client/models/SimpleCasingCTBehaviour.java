package electrolyte.greate.foundation.client.models;

import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 机壳连接纹理：同一种机壳方块之间直接连接，不依赖 CasingConnectivity 的 shift 引用比较。
 */
public class SimpleCasingCTBehaviour extends ConnectedTextureBehaviour.Base {

    private final CTSpriteShiftEntry shift;

    public SimpleCasingCTBehaviour(CTSpriteShiftEntry shift) {
        this.shift = shift;
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState neighbour, BlockAndTintGetter level,
                              BlockPos pos, BlockPos neighbourPos, Direction face) {
        // 与 Create 的机壳一致：相邻方块在面朝向方向被挡住时不连接（台阶/内角处保留边框）
        if (isBeingBlocked(state, level, pos, neighbourPos, face)) {
            return false;
        }
        return neighbour.getBlock() == state.getBlock();
    }

    @Override
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, TextureAtlasSprite sprite) {
        return shift;
    }
}
