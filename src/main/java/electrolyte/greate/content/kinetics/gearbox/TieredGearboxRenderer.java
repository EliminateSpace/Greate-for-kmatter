package electrolyte.greate.content.kinetics.gearbox;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import electrolyte.greate.Greate;
import electrolyte.greate.content.kinetics.simpleRelays.ITieredBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Quaternionf;

/**
 * 给齿轮箱的每个有效面渲染一段 Greate 传动杆。
 * 使用 greate:{material}_shaft 的模型（黄铜也有自己的传动杆）。
 */
public class TieredGearboxRenderer<T extends KineticBlockEntity> implements BlockEntityRenderer<T> {

    public TieredGearboxRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(T be, float partialTicks, PoseStack pose, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (be.getLevel() == null) return;
        BlockState state = be.getBlockState();
        Block block = state.getBlock();
        if (!(block instanceof ITieredBlock tiered)) return;
        if (!(block instanceof IRotate rotate)) return;

        Block shaftBlock = BuiltInRegistries.BLOCK.get(Greate.id(tiered.getMaterial().getName() + "_shaft"));
        if (shaftBlock == Blocks.AIR) return;
        BlockState shaftState = shaftBlock.defaultBlockState();
        if (shaftState.hasProperty(ShaftBlock.AXIS)) {
            shaftState = shaftState.setValue(ShaftBlock.AXIS, Direction.Axis.Y);
        }
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(shaftState);

        for (Direction face : Direction.values()) {
            if (!rotate.hasShaftTowards(be.getLevel(), be.getBlockPos(), state, face)) continue;

            pose.pushPose();
            pose.translate(0.5, 0.5, 0.5);
            pose.mulPose(new Quaternionf().rotationTo(0, 1, 0,
                    face.getStepX(), face.getStepY(), face.getStepZ()));
            // 1px 埋进齿轮箱，3px 露在外面
            pose.translate(0, 0.4375f, 0);
            pose.scale(1f, 0.25f, 1f);
            pose.translate(-0.5f, 0, -0.5f);

            float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), face.getAxis());
            pose.mulPose(new Quaternionf().rotateY(angle));

            Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                    pose.last(), buffer.getBuffer(RenderType.solid()), shaftState, model,
                    1f, 1f, 1f, packedLight, packedOverlay, ModelData.EMPTY, RenderType.solid());
            pose.popPose();
        }
    }
}
