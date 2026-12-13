package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.placer.RemotePlacerEntity;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueOutput;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/// 1. Puts a stone and a plank, then gives a redstone signal. The stone is placed on the target and the red frame in the GUI moves to the plank.
/// 2. Changes the target position with the "+" and "-" buttons.
@SuppressWarnings("UnstableApiUsage")
public final class RemotePlacerGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "remote_placer";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().remotePlacerBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runOnServer(server -> {
            var menu = GuiBlockClientTest.firstPlayer(server).containerMenu;
            menu.getSlot(0).set(new ItemStack(Items.STONE));
            menu.getSlot(1).set(new ItemStack(Items.OAK_PLANKS));
        });
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_remote_placer_1_items_set"); // The red frame is on the stone.

        // The redstone block beside the placer. The default target is the block above the placer.
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            server.getLevel(Level.OVERWORLD).setBlockAndUpdate(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        });
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_remote_placer_2_stone_placed"); // The red frame is on the plank.
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            assertEquals(Blocks.STONE, server.getLevel(Level.OVERWORLD).getBlockState(pos.above()).getBlock(), "Block above the remote placer");
        });

        // The "+" and "-" buttons are sorted by y, which means X, Y, Z.
        var defaultTarget = targetOnServer(singleplayer);
        for (int i = 0; i < 3; i++) {
            GuiClientTestHelper.clickWidget(context, isButton("+"), i, 0.5);
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_remote_placer_3_plus_pressed");
        assertEquals(defaultTarget.offset(1, 1, 1), targetOnServer(singleplayer), "Target after +, +, +");

        for (int i = 0; i < 3; i++) {
            GuiClientTestHelper.clickWidget(context, isButton("-"), i, 0.5);
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_remote_placer_4_minus_pressed");
        assertEquals(defaultTarget, targetOnServer(singleplayer), "Target after -, -, -");

        // The position of the remote placer itself, the numbers are shown in red.
        GuiClientTestHelper.clickWidget(context, isButton("-"), 1, 0.5);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_remote_placer_5_target_is_placer");
        assertEquals(defaultTarget.below(), targetOnServer(singleplayer), "Target after Y -");
    }

    private static Predicate<AbstractWidget> isButton(String text) {
        return w -> w instanceof Button b && b.getMessage().getString().equals(text);
    }

    private static BlockPos targetOnServer(TestSingleplayerContext singleplayer) {
        var target = new AtomicReference<BlockPos>();
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var level = server.getLevel(Level.OVERWORLD);
            var placer = assertInstanceOf(RemotePlacerEntity.class, level.getBlockEntity(pos));
            var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
            placer.toClientTag(output);
            target.set(output.buildResult().read(RemotePlacerEntity.KEY_TARGET, BlockPos.CODEC).orElseThrow());
        });
        return target.get();
    }
}
