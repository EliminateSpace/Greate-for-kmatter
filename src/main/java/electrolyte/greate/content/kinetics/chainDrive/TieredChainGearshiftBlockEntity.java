package electrolyte.greate.content.kinetics.chainDrive;

import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlockEntity;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class TieredChainGearshiftBlockEntity extends ChainGearshiftBlockEntity implements ITieredKineticBlockEntity {

    public TieredChainGearshiftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (getBlockState().getBlock() instanceof ITieredBlock block) {
            return ITieredKineticBlockEntity.super.addToGoggleTooltip(tooltip, block.getMaterial(), speed);
        }
        return false;
    }
}
