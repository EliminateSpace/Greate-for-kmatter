package electrolyte.greate.network.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import electrolyte.greate.Greate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 客户端渲染结构检测工具报告的错误方块红框（闪烁 15 秒）。
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Greate.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientStructureHighlight {

    private static final float LINE_WIDTH = 3.0F;
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private static final RenderType HIGHLIGHT_LINES = RenderType.create(
            "greate_structure_error_box",
            DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES,
            65536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setTransparencyState(new RenderStateShard.TransparencyStateShard("greate_structure_error_transparency",
                            () -> {
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                RenderSystem.lineWidth(LINE_WIDTH);
                            },
                            () -> {
                                RenderSystem.disableBlend();
                                RenderSystem.lineWidth(1.0F);
                            }))
                    .setTextureState(new RenderStateShard.EmptyTextureStateShard(() -> {}, () -> {}))
                    .setDepthTestState(new RenderStateShard.DepthTestStateShard("greate_structure_error_always", 519))
                    .setCullState(new RenderStateShard.CullStateShard(false))
                    .setLightmapState(new RenderStateShard.LightmapStateShard(false))
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, true))
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getRendertypeLinesShader))
                    .createCompositeState(false));

    private ClientStructureHighlight() {
    }

    public static void highlight(BlockPos pos, ResourceKey<Level> dimension, long expireAt) {
        ENTRIES.removeIf(entry -> entry.pos().equals(pos) && entry.dimension().equals(dimension));
        ENTRIES.add(new Entry(pos, dimension, expireAt));
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Entry> iterator = ENTRIES.iterator();
        while (iterator.hasNext()) {
            if (now > iterator.next().expireAt()) {
                iterator.remove();
            }
        }
        if (ENTRIES.isEmpty() || ((now / 500L) & 1L) == 0L) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(HIGHLIGHT_LINES);
        poseStack.pushPose();
        for (Entry entry : ENTRIES) {
            if (!entry.dimension().equals(level.dimension())) {
                continue;
            }
            AABB box = new AABB(entry.pos()).inflate(0.002D)
                    .move(-camera.x, -camera.y, -camera.z);
            LevelRenderer.renderLineBox(poseStack, consumer, box, 1.0F, 0.0F, 0.0F, 1.0F);
        }
        poseStack.popPose();
        RenderSystem.lineWidth(LINE_WIDTH);
        bufferSource.endBatch(HIGHLIGHT_LINES);
        RenderSystem.lineWidth(1.0F);
    }

    private record Entry(BlockPos pos, ResourceKey<Level> dimension, long expireAt) {
    }
}
