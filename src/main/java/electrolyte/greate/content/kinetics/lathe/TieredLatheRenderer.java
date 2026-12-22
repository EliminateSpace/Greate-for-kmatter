package electrolyte.greate.content.kinetics.lathe;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredShaftBlock;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class TieredLatheRenderer extends KineticBlockEntityRenderer<TieredLatheBlockEntity> {

    public TieredLatheRenderer(Context context) {
        super(context);
    }

    @Override
    protected BlockState getRenderedBlockState(TieredLatheBlockEntity be) {
        Block block = be.getBlockState().getBlock();
        Block shaft = ((ITieredShaftBlock) block).getShaft();
        return shaft.defaultBlockState().setValue(BlockStateProperties.AXIS, KineticBlockEntityRenderer.getRotationAxisOf(be));
    }
}
