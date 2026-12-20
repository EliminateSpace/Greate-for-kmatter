package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.client.model.GTModelProperties;
import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.model.BakedQuadHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * GT 机器模型（总线/仓）的机壳 CTM 包装。
 *
 * 不能直接用 Create 的 CTModel：它的 getModelData 会丢掉 GT 写入的 LEVEL/POS，
 * 导致 GT 退回默认（未成型）渲染状态。这里保留原始 ModelData，只在
 * getQuads 里对黄铜机壳贴图的 quad 做连接纹理替换。
 *
 * 同时把方块实体渲染相关调用转发给原始 MachineModel，避免 GT 的 BER 认为
 * 模型不支持 BER 而用未成型模型重绘。
 */
@SuppressWarnings("unchecked")
public class PartMachineBakedModel extends BakedModelWrapper<BakedModel> implements IBlockEntityRendererBakedModel<BlockEntity> {

    private static final CTSpriteShiftEntry SHIFT = AllSpriteShifts.BRASS_CASING;
    private static final PartCasingCTBehaviour BEHAVIOUR = new PartCasingCTBehaviour();

    public PartMachineBakedModel(BakedModel original) {
        super(original);
    }

    private IBlockEntityRendererBakedModel<BlockEntity> delegate() {
        return originalModel instanceof IBlockEntityRendererBakedModel<?> model
                ? (IBlockEntityRendererBakedModel<BlockEntity>) model
                : null;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand,
                                    ModelData data, RenderType renderType) {
        List<BakedQuad> quads = originalModel.getQuads(state, side, rand, data, renderType);
        if (quads.isEmpty() || state == null || !PartCasingCTBehaviour.isFormedState(state)) {
            return quads;
        }
        BlockAndTintGetter level = data.get(GTModelProperties.LEVEL);
        BlockPos pos = data.get(GTModelProperties.POS);
        if (level == null || pos == null) {
            return quads;
        }

        CTType type = SHIFT.getType();
        Map<Direction, Integer> indexCache = new EnumMap<>(Direction.class);
        List<BakedQuad> result = null;
        for (int i = 0; i < quads.size(); i++) {
            BakedQuad quad = quads.get(i);
            if (quad.getSprite() != SHIFT.getOriginal()) {
                continue;
            }
            Direction face = quad.getDirection();
            int index = indexCache.computeIfAbsent(face, dir -> {
                ConnectedTextureBehaviour.CTContext context = BEHAVIOUR.buildContext(
                        level, pos, state, dir, type.getContextRequirement());
                return type.getTextureIndex(context);
            });
            if (index < 0) {
                continue;
            }
            if (result == null) {
                result = new ArrayList<>(quads);
            }
            result.set(i, shiftQuad(quad, index));
        }
        return result == null ? quads : result;
    }

    private static BakedQuad shiftQuad(BakedQuad quad, int index) {
        int[] vertices = quad.getVertices().clone();
        for (int vertex = 0; vertex < 4; vertex++) {
            float u = BakedQuadHelper.getU(vertices, vertex);
            float v = BakedQuadHelper.getV(vertices, vertex);
            BakedQuadHelper.setU(vertices, vertex, SHIFT.getTargetU(u, index));
            BakedQuadHelper.setV(vertices, vertex, SHIFT.getTargetV(v, index));
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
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
