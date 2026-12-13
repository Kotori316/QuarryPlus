package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.marker.NormalMarkerEntity;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/// Places 3 markers to make a rectangle, connects them by a right-click and checks the blue lines.
/// Then removes one of them, the lines must disappear.
///
/// The markers are placed as below. `A` is in front of the player and the others are 3 blocks away from it.
/// ```
///   C
///   A B
///   P (player)
/// ```
@SuppressWarnings("UnstableApiUsage")
public final class MarkerPlusClientTest implements FabricClientGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(MarkerPlusClientTest.class);
    private static final int WAIT_TICKS = 20;
    private static final int SIZE = 3;
    /// Pitch to look at the marker at the front, whose height is 0.65.
    private static final float LOOK_DOWN_PITCH = 24f;

    @Override
    public void runTest(ClientGameTestContext context) {
        LOGGER.info("Running client test: {}", getClass().getSimpleName());
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            context.runOnClient(client -> client.player.setXRot(LOOK_DOWN_PITCH));

            singleplayer.getServer().runOnServer(server -> {
                var level = server.getLevel(Level.OVERWORLD);
                var marker = PlatformAccess.getAccess().registerObjects().markerBlock().get().defaultBlockState();
                for (var pos : markerPositions(GuiBlockClientTest.firstPlayer(server))) {
                    level.setBlock(pos, marker, Block.UPDATE_ALL);
                }
            });
            context.waitTicks(WAIT_TICKS); // wait until the block entities are created in the client
            singleplayer.getConnection().waitForChunksRender();
            GuiBlockClientTest.clearToasts(context);
            context.takeScreenshot("quarryplus_marker_plus_1_placed");

            context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
            context.waitTicks(WAIT_TICKS);
            context.takeScreenshot("quarryplus_marker_plus_2_connected");
            assertTrue(isConnectedOnServer(singleplayer), "Markers must be connected by the right-click");

            // Remove one of the markers. The link must be removed from the others.
            singleplayer.getServer().runOnServer(server -> {
                var positions = markerPositions(GuiBlockClientTest.firstPlayer(server));
                server.getLevel(Level.OVERWORLD).setBlockAndUpdate(positions[2], Blocks.AIR.defaultBlockState());
            });
            context.waitTicks(WAIT_TICKS);
            context.takeScreenshot("quarryplus_marker_plus_3_one_removed");
            assertFalse(isConnectedOnServer(singleplayer), "The link must be removed when one of the markers is broken");
        }
    }

    /// @return A, B, C
    private static BlockPos[] markerPositions(ServerPlayer player) {
        var direction = player.getDirection();
        var a = player.blockPosition().relative(direction, GuiBlockClientTest.DISTANCE);
        return new BlockPos[]{a, a.relative(direction.getClockWise(), SIZE), a.relative(direction, SIZE)};
    }

    /// Whether the markers A and B have the link.
    private static boolean isConnectedOnServer(TestSingleplayerContext singleplayer) {
        var connected = new AtomicBoolean();
        singleplayer.getServer().runOnServer(server -> {
            var level = assertInstanceOf(Level.class, server.getLevel(Level.OVERWORLD));
            var positions = markerPositions(GuiBlockClientTest.firstPlayer(server));
            var a = assertInstanceOf(NormalMarkerEntity.class, level.getBlockEntity(positions[0]));
            var b = assertInstanceOf(NormalMarkerEntity.class, level.getBlockEntity(positions[1]));
            connected.set(a.getLink().isPresent() && b.getLink().isPresent());
        });
        return connected.get();
    }
}
