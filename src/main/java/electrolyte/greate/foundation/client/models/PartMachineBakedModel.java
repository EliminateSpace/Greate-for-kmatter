package electrolyte.greate.foundation.client.models;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.client.model.GTModelProperties;
import com.gregtechceu.gtceu.client.model.IBlockEntityRendererBakedModel;
import com.gregtechceu.gtceu.client.util.GTQuadTransformers;
import com.gregtechceu.gtceu.core.IGTBakedQuad;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.model.BakedQuadHelper;
import electrolyte.greate.registry.Casings;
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
import net.minecraft.world.level.block.Block;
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
import java.util.concurrent.ConcurrentHashMap;

/**
 * GT 机器模型（总线/仓）的机壳 CTM 包装。
 *
 * 不能直接用 Create 的 CTModel：它的 getModelData 会丢掉 GT 写入的 LEVEL/POS，
 * 导致 GT 退回默认（未成型）渲染状态。这里保留原始 ModelData，只在
 * getQuads 里对机壳贴图的 quad 做连接纹理替换。
 *
 * 连接纹理的机壳类型取自控制器的 partAppearance（合金炉是黄铜机壳），
 * 所以换成其它控制器的机壳时会自动跟随。
 */
@SuppressWarnings("unchecked")
public class PartMachineBakedModel extends BakedModelWrapper<BakedModel> implements IBlockEntityRendererBakedModel<BlockEntity> {

    private static final Map<Block, CTSpriteShiftEntry> SHIFTS = new ConcurrentHashMap<>();
    private static final Map<Long, PartCasingCTBehaviour> BEHAVIOURS = new ConcurrentHashMap<>();

    public PartMachineBakedModel(BakedModel original) {
        super(original);
    }

    private IBlockEntityRendererBakedModel<BlockEntity> delegate() {
        return originalModel instanceof IBlockEntityRendererBakedModel<?> model
                ? (IBlockEntityRendererBakedModel<BlockEntity>) model
                : null;
    }

    private static CTSpriteShiftEntry shiftFor(Block block) {
        return SHIFTS.computeIfAbsent(block, b -> {
            if (b == AllBlocks.ANDESITE_CASING.get()) return AllSpriteShifts.ANDESITE_CASING;
            if (b == AllBlocks.BRASS_CASING.get()) return AllSpriteShifts.BRASS_CASING;
            if (b == AllBlocks.COPPER_CASING.get()) return AllSpriteShifts.COPPER_CASING;
            if (b == AllBlocks.RAILWAY_CASING.get()) return AllSpriteShifts.RAILWAY_CASING;
            for (Map.Entry<com.gregtechceu.gtceu.api.data.chemical.material.Material,
                    com.tterrag.registrate.util.entry.BlockEntry<electrolyte.greate.content.decoration.TieredCasingBlock>> entry
                    : Casings.CASINGS.entrySet()) {
                if (entry.getValue().get() == b) {
                    CTSpriteShiftEntry shift = Casings.CASING_SHIFTS.get(entry.getKey());
                    if (shift != null) return shift;
                }
            }
            return AllSpriteShifts.BRASS_CASING;
        });
    }

    private static PartCasingCTBehaviour behaviourFor(CTSpriteShiftEntry shift, Block block) {
        long key = (System.identityHashCode(shift) << 32) ^ System.identityHashCode(block);
        return BEHAVIOURS.computeIfAbsent(key, k -> new PartCasingCTBehaviour(shift, block));
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand,
                                    ModelData data, RenderType renderType) {
        List<BakedQuad> quads = originalModel.getQuads(state, side, rand, data, renderType);
        if (quads.isEmpty() || state == null) {
            return quads;
        }
        BlockAndTintGetter level = data.get(GTModelProperties.LEVEL);
        BlockPos pos = data.get(GTModelProperties.POS);
        if (level == null || pos == null) {
            return quads;
        }
        MetaMachine machine = MetaMachine.getMachine(level, pos);
        if (!(machine instanceof IMultiPart part) || !part.isFormed()) {
            return quads;
        }
        BlockState appearance = part.getFormedAppearance(state, pos, side);
        if (appearance == null) {
            return quads;
        }
        CTSpriteShiftEntry shift = shiftFor(appearance.getBlock());
        PartCasingCTBehaviour behaviour = behaviourFor(shift, appearance.getBlock());
        CTType type = shift.getType();

        Map<Direction, Integer> indexCache = new EnumMap<>(Direction.class);
        List<BakedQuad> result = null;
        for (int i = 0; i < quads.size(); i++) {
            BakedQuad quad = quads.get(i);
            String textureKey = ((IGTBakedQuad) (Object) quad).gtceu$getTextureKey();
            String normalizedKey = textureKey == null ? "" : (textureKey.startsWith("#") ? textureKey.substring(1) : textureKey);
            boolean isCasingQuad = quad.getSprite() == shift.getOriginal()
                    || normalizedKey.equals("side") || normalizedKey.equals("top") || normalizedKey.equals("bottom");
            if (!isCasingQuad) {
                continue;
            }
            // 即使控制器模型没有 texture_overrides，也按 GT 贴图键把机壳面替换成控制器外观机壳。
            BakedQuad source = quad;
            if (source.getSprite() != shift.getOriginal()) {
                source = GTQuadTransformers.setSprite(source, shift.getOriginal());
            }
            Direction face = source.getDirection();
            int index = indexCache.computeIfAbsent(face, dir -> {
                ConnectedTextureBehaviour.CTContext context = behaviour.buildContext(
                        level, pos, state, dir, type.getContextRequirement());
                return type.getTextureIndex(context);
            });
            if (index < 0) {
                continue;
            }
            if (result == null) {
                result = new ArrayList<>(quads);
            }
            BakedQuad shifted = shiftQuad(source, shift, index);
            if (textureKey != null) {
                ((IGTBakedQuad) (Object) shifted).gtceu$setTextureKey(textureKey);
            }
            result.set(i, shifted);
        }
        return result == null ? quads : result;
    }

    private static BakedQuad shiftQuad(BakedQuad quad, CTSpriteShiftEntry shift, int index) {
        int[] vertices = quad.getVertices().clone();
        for (int vertex = 0; vertex < 4; vertex++) {
            float u = BakedQuadHelper.getU(vertices, vertex);
            float v = BakedQuadHelper.getV(vertices, vertex);
            BakedQuadHelper.setU(vertices, vertex, shift.getTargetU(u, index));
            BakedQuadHelper.setV(vertices, vertex, shift.getTargetV(v, index));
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
