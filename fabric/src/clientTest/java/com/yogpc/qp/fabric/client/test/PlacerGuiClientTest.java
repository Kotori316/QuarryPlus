package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.placer.AbstractPlacerTile;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/// Puts a stone and a plank, then gives a redstone signal. The stone is placed and the red frame in the GUI moves to the plank.
@SuppressWarnings("UnstableApiUsage")
public final class PlacerGuiClientTest implements GuiBlockClientTest {
    private static final int STONE_SLOT = 0;
    private static final int PLANK_SLOT = 1;

    @Override
    public String blockName() {
        return "placer";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().placerBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runOnServer(server -> {
            var menu = GuiBlockClientTest.firstPlayer(server).containerMenu;
            menu.getSlot(STONE_SLOT).set(new ItemStack(Items.STONE));
            menu.getSlot(PLANK_SLOT).set(new ItemStack(Items.OAK_PLANKS));
        });
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_placer_1_items_set"); // The red frame is on the stone.
        assertEquals(STONE_SLOT, lastPlacedIndexOnServer(singleplayer));

        // The redstone block beside the placer. (The front of the placer is the player side.)
        singleplayer.getServer().runOnServer(server -> {
            var player = GuiBlockClientTest.firstPlayer(server);
            var side = GuiBlockClientTest.targetPos(player).relative(player.getDirection().getOpposite().getClockWise());
            server.getLevel(Level.OVERWORLD).setBlockAndUpdate(side, Blocks.REDSTONE_BLOCK.defaultBlockState());
        });
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_placer_2_stone_placed"); // The red frame is on the plank.
        assertEquals(PLANK_SLOT, lastPlacedIndexOnServer(singleplayer));
        singleplayer.getServer().runOnServer(server -> {
            var player = GuiBlockClientTest.firstPlayer(server);
            var front = GuiBlockClientTest.targetPos(player).relative(player.getDirection().getOpposite());
            assertEquals(Blocks.STONE, server.getLevel(Level.OVERWORLD).getBlockState(front).getBlock(), "Block in front of the placer");
        });
    }

    private static int lastPlacedIndexOnServer(TestSingleplayerContext singleplayer) {
        var index = new AtomicInteger();
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var placer = assertInstanceOf(AbstractPlacerTile.class, server.getLevel(Level.OVERWORLD).getBlockEntity(pos));
            index.set(placer.getLastPlacedIndex());
        });
        return index.get();
    }
}
