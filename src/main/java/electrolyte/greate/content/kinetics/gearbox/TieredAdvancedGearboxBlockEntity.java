package electrolyte.greate.content.kinetics.gearbox;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Transmission logic for parallel / six-way / L-shaped / inverted tiered gearboxes.
 * 采用 Create 的 SplitShaftBlockEntity 传播路径，和 Create: Connected 的平行/6向齿轮箱一致。
 */
public class TieredAdvancedGearboxBlockEntity extends SplitShaftBlockEntity implements ITieredKineticBlockEntity {

    public TieredAdvancedGearboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean isNoisy() {
        return false;
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        Block block = getBlockState().getBlock();
        if (!hasSource()) return 1.0f;
        if (block instanceof TieredTransmissionBlock transmission) {
            return transmission.getTransmissionSpeedModifier(getBlockState(), getSourceFacing(), face);
        }
        return 1.0f;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (getBlockState().getBlock() instanceof TieredAdvancedGearboxBlock block) {
            return ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, block.getMaterial(), speed);
        }
        if (getBlockState().getBlock() instanceof TieredElbowGearboxBlock block) {
            return ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, block.getMaterial(), speed);
        }
        return false;
    }
}
