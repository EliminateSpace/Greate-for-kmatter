package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GT 机器模型（总线/仓）的 CTM 包装。GT 的方块实体渲染器要求模型实现
 * {@link IBlockEntityRendererBakedModel}，否则会退回到未成型模型重绘一遍，
 * 所以这里把 BER 相关调用原样转发给被包装的 MachineModel。
 */
@SuppressWarnings("unchecked")
public class PartMachineBakedModel extends CTModel implements IBlockEntityRendererBakedModel<BlockEntity> {

    public PartMachineBakedModel(BakedModel original, ConnectedTextureBehaviour behaviour) {
        super(original, behaviour);
    }

    private IBlockEntityRendererBakedModel<BlockEntity> delegate() {
        return originalModel instanceof IBlockEntityRendererBakedModel<?> model
                ? (IBlockEntityRendererBakedModel<BlockEntity>) model
                : null;
    }

    @Override
    public BlockEntityType<? extends BlockEntity> getBlockEntityType() {
        IBlockEntityRendererBakedModel<BlockEntity> delegate = delegate();
        return delegate == null ? null : delegate.getBlockEntityType();
    }

    @Override
    public void render(BlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        IBlockEntityRendererBakedModel<BlockEntity> delegate = delegate();
        if (delegate != null) {
            delegate.render(blockEntity, partialTick, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        IBlockEntityRendererBakedModel<BlockEntity> delegate = delegate();
        if (delegate != null) {
            delegate.renderByItem(stack, context, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    @Override
    public boolean shouldRender(BlockEntity blockEntity, Vec3 cameraPos) {
        IBlockEntityRendererBakedModel<BlockEntity> delegate = delegate();
        return delegate == null || delegate.shouldRender(blockEntity, cameraPos);
    }

    @Override
    public AABB getRenderBoundingBox(BlockEntity blockEntity) {
        IBlockEntityRendererBakedModel<BlockEntity> delegate = delegate();
        return delegate == null
                ? new AABB(blockEntity.getBlockPos())
                : delegate.getRenderBoundingBox(blockEntity);
    }

    @Override
    public boolean useAmbientOcclusion() {
        IBlockEntityRendererBakedModel<BlockEntity> delegate = delegate();
        return delegate == null ? super.useAmbientOcclusion() : delegate.useAmbientOcclusion();
    }

}
