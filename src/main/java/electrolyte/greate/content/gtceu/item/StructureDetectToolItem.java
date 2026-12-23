package electrolyte.greate.content.gtceu.item;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.error.PatternError;
import com.gregtechceu.gtceu.api.pattern.error.SinglePredicateError;
import electrolyte.greate.network.GreateNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.Lock;

/**
 * 手持式多方块结构检测工具：
 * 右键控制器/仓室时检查结构，已成型提示结构已成型；
 * 未成型时报告第一个错误位置的坐标、原因和可选方块/仓室。
 */
public class StructureDetectToolItem extends Item {

    public StructureDetectToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(context.getClickedPos());
        IMultiController controller = findController(blockEntity);
        if (controller == null) {
            player.sendSystemMessage(Component.translatable("greate.structure_tool.not_controller"));
            return InteractionResult.SUCCESS;
        }
        if (controller.isFormed()) {
            player.sendSystemMessage(Component.translatable("greate.structure_tool.formed"));
            return InteractionResult.SUCCESS;
        }

        boolean matches;
        Lock lock = controller.getPatternLock();
        boolean locked = false;
        try {
            locked = lock.tryLock();
            if (!locked) {
                player.sendSystemMessage(Component.translatable("greate.structure_tool.busy"));
                return InteractionResult.SUCCESS;
            }
            matches = controller.checkPattern();
        } finally {
            if (locked) {
                lock.unlock();
            }
        }
        if (matches) {
            player.sendSystemMessage(Component.translatable("greate.structure_tool.pattern_ok"));
            return InteractionResult.SUCCESS;
        }

        MultiblockState state = controller.getMultiblockState();
        PatternError error = state == null ? null : state.error;
        if (error == null) {
            player.sendSystemMessage(Component.translatable("greate.structure_tool.no_error"));
            return InteractionResult.SUCCESS;
        }
        BlockPos errorPos = error.getPos();
        if (errorPos != null) {
            player.sendSystemMessage(Component.translatable("greate.structure_tool.error_pos",
                    errorPos.getX(), errorPos.getY(), errorPos.getZ()));
        }
        player.sendSystemMessage(Component.translatable("greate.structure_tool.error_info", reasonFor(error)));
        List<String> expected = expectedNames(error);
        if (!expected.isEmpty()) {
            player.sendSystemMessage(Component.translatable("greate.structure_tool.error_expected",
                    String.join(" / ", expected)));
        } else if (state != null && state.predicate != null && state.predicate.isAir()) {
            // air() 的候选方块为空；单独提示该位置实际上需要是空气。
            player.sendSystemMessage(Component.translatable("greate.structure_tool.error_expected",
                    Component.translatable("block.minecraft.air")));
        }
        if (errorPos != null && player instanceof ServerPlayer serverPlayer) {
            GreateNetwork.sendHighlight(serverPlayer, errorPos, level.dimension(),
                    System.currentTimeMillis() + 15000L);
        }
        return InteractionResult.SUCCESS;
    }

    private static Component reasonFor(PatternError error) {
        if (error instanceof SinglePredicateError single) {
            return switch (single.type) {
                case 0 -> Component.translatable("greate.structure_tool.error.too_many",
                        Math.max(0, single.predicate.maxCount));
                case 1 -> Component.translatable("greate.structure_tool.error.not_enough",
                        Math.max(0, single.predicate.minCount));
                case 2 -> Component.translatable("greate.structure_tool.error.layer_too_many",
                        Math.max(0, single.predicate.maxLayerCount));
                case 3 -> Component.translatable("greate.structure_tool.error.layer_not_enough",
                        Math.max(0, single.predicate.minLayerCount));
                default -> Component.translatable("greate.structure_tool.error.mismatch");
            };
        }
        return Component.translatable("greate.structure_tool.error.mismatch");
    }

    private static @Nullable IMultiController findController(@Nullable BlockEntity blockEntity) {
        if (!(blockEntity instanceof IMachineBlockEntity machineBlockEntity)) {
            return null;
        }
        MetaMachine machine = machineBlockEntity.getMetaMachine();
        if (machine instanceof IMultiController controller) {
            return controller;
        }
        if (machine instanceof IMultiPart part) {
            IMultiController fallback = null;
            for (IMultiController controller : part.getControllers()) {
                if (controller.isFormed()) {
                    return controller;
                }
                if (fallback == null) {
                    fallback = controller;
                }
            }
            return fallback;
        }
        return null;
    }

    private static List<String> expectedNames(PatternError error) {
        Set<String> names = new LinkedHashSet<>();
        List<List<ItemStack>> candidates = error.getCandidates();
        if (candidates == null) {
            return List.of();
        }
        outer:
        for (List<ItemStack> group : candidates) {
            for (ItemStack stack : group) {
                if (!stack.isEmpty()) {
                    names.add(stack.getHoverName().getString());
                }
                if (names.size() >= 6) {
                    break outer;
                }
            }
        }
        return new ArrayList<>(names);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("greate.structure_tool.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
