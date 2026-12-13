package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.packet.ClientSync;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

/// Base of the tests for the blocks that open a GUI by right-click.
/// Places the block 3 blocks ahead of the player, opens the GUI and takes a screenshot.
@SuppressWarnings("UnstableApiUsage")
public interface GuiBlockClientTest extends FabricClientGameTest {
    Logger LOGGER = LoggerFactory.getLogger(GuiBlockClientTest.class);
    int DISTANCE = 3;
    int WAIT_TICKS = 20;
    /// Pitch to look at the block placed 3 blocks ahead at ground level.
    float LOOK_DOWN_PITCH = 20f;

    /// Used for the screenshot name.
    String blockName();

    Supplier<? extends QpBlock> block();

    @Override
    default void runTest(ClientGameTestContext context) {
        LOGGER.info("Running client test: {}", getClass().getSimpleName());
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            context.runOnClient(client -> client.player.setXRot(LOOK_DOWN_PITCH));

            singleplayer.getServer().runOnServer(server -> {
                var level = server.getLevel(Level.OVERWORLD);
                var player = server.getPlayerList().getPlayers().getFirst();
                BlockPos pos = player.blockPosition().relative(player.getDirection(), DISTANCE);
                var block = block().get();
                var state = block.defaultBlockState();
                if (state.hasProperty(BlockStateProperties.FACING)) {
                    Direction facing = player.getDirection().getOpposite();
                    state = state.setValue(BlockStateProperties.FACING, facing);
                }
                level.setBlock(pos, state, Block.UPDATE_ALL);
                // setBlock doesn't call setPlacedBy, which initializes some machines. Call it as the player did.
                block.setPlacedBy(level, pos, state, player, new ItemStack(block.blockItem));
                LOGGER.info("Placed {} at {}", blockName(), pos.toShortString());
            });
            context.waitTicks(WAIT_TICKS); // wait until the block entity is created in the client
            // The sync packet sent in the same tick as the placement may arrive before the client creates the block entity.
            // Send it again now that the block entity exists in the client, otherwise block entity renderers show nothing.
            singleplayer.getServer().runOnServer(server -> {
                var level = server.getLevel(Level.OVERWORLD);
                var player = server.getPlayerList().getPlayers().getFirst();
                BlockPos pos = player.blockPosition().relative(player.getDirection(), DISTANCE);
                if (level.getBlockEntity(pos) instanceof ClientSync sync) {
                    sync.syncToClient();
                }
            });
            context.waitTicks(WAIT_TICKS);
            singleplayer.getConnection().waitForChunksRender();
            context.takeScreenshot("quarryplus_block_" + blockName()); // The block before opening the GUI
            context.runOnClient(client -> LOGGER.info("Hit result for {}: {}", blockName(), client.hitResult));

            context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
            context.waitFor(client -> client.gui.screen() != null, 40);
            context.runOnClient(client -> LOGGER.info("Opened screen for {}: {}", blockName(), client.gui.screen()));
            context.waitTicks(3); // let the screen render its contents
            context.takeScreenshot("quarryplus_gui_" + blockName());

            afterGuiOpened(context, singleplayer);
        }
    }

    /// Called after the GUI is opened and the first screenshot is taken. Override to test block specific operations.
    default void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
    }
}
