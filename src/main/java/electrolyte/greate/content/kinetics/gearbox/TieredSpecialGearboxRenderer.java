package electrolyte.greate.content.kinetics.gearbox;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import electrolyte.greate.registry.GreatePartialModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Quaternionf;

/**
 * 把特殊齿轮箱（平行 / 6 向 / 逆向 / L 形）没有传动杆的凹陷面盖平。
 * 十字齿轮箱和 6 向不需要处理：前者本来就只有轴面凹陷，后者六面都有轴。
 */
public class TieredSpecialGearboxRenderer<T extends KineticBlockEntity> implements BlockEntityRenderer<T> {

    public TieredSpecialGearboxRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T be, float partialTicks, PoseStack pose, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (be.getLevel() == null) return;
        BlockState state = be.getBlockState();
        Block block = state.getBlock();
        if (!(block instanceof ITieredBlock tiered)) return;

        PartialModel cover = GreatePartialModels.GEARBOX_COVER_MODELS.get(tiered.getMaterial().getName());
        if (cover == null) return;
        BakedModel model = cover.get();
        if (model == null) return;

        for (Direction face : Direction.values()) {
            if (!needsCover(block, state, face)) continue;

            pose.pushPose();
            // 以方块中心为原点，把盖板的 -Z 面转到目标面
            pose.translate(0.5, 0.5, 0.5);
            pose.mulPose(new Quaternionf().rotationTo(0, 0, -1,
                    face.getStepX(), face.getStepY(), face.getStepZ()));
            pose.translate(-0.5, -0.5, -0.5);
            // 略微向外，避免和原模型的边框共面闪烁
            pose.translate(face.getStepX() * 0.001f, face.getStepY() * 0.001f, face.getStepZ() * 0.001f);

            Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                    pose.last(), buffer.getBuffer(RenderType.solid()), state, model,
                    1f, 1f, 1f, packedLight, packedOverlay, ModelData.EMPTY, RenderType.solid());
            pose.popPose();
        }
    }

    private static boolean needsCover(Block block, BlockState state, Direction face) {
        if (block instanceof TieredAdvancedGearboxBlock advanced) {
            // 逆向齿轮箱的轴在 AXIS 两端，四个侧面是无轴凹陷面，需要盖平
            return advanced.getType() == TieredAdvancedGearboxBlock.Type.INVERTED
                    && face.getAxis() != state.getValue(TieredAdvancedGearboxBlock.AXIS);
        }
        if (block instanceof TieredElbowGearboxBlock) {
            // 基础模型没有旋转，凹陷面固定为四个水平面；顶/底本来就是平的
            if (face.getAxis() == Direction.Axis.Y) return false;
            return face != state.getValue(TieredElbowGearboxBlock.PORT_A)
                    && face != state.getValue(TieredElbowGearboxBlock.PORT_B);
        }
        return false;
    }
}
