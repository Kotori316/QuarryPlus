package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.yogpc.qp.machine.quarry.QuarryEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.blaze3d.platform.InputConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/// Places a quarry 3 blocks ahead of the player, takes a screenshot, opens its GUI by right-click, then fills the energy and takes screenshots while it works.
@SuppressWarnings("UnstableApiUsage")
public final class PlaceQuarryClientTest implements FabricClientGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlaceQuarryClientTest.class);
    private static final int DISTANCE = 3;
    private static final int WAIT_TICKS = 20;
    private static final int WORK_WAIT_TICKS = 100;
    private static final int WORK_SCREENSHOTS = 3;
    /// Pitch to look at the quarry placed 3 blocks ahead at ground level.
    private static final float LOOK_DOWN_PITCH = 20f;

    @Override
    public void runTest(ClientGameTestContext context) {
        LOGGER.info("Running client test: {}", getClass().getSimpleName());
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getServer().runOnServer(server -> {
                var level = server.getLevel(Level.OVERWORLD);
                var player = server.getPlayerList().getPlayers().getFirst();
                var direction = player.getDirection();
                var pos = player.blockPosition().relative(direction, DISTANCE);
                var block = PlatformAccess.getAccess().registerObjects().quarryBlock().get();
                var state = block.defaultBlockState()
                    .setValue(BlockStateProperties.FACING, direction.getOpposite());
                level.setBlock(pos, state, Block.UPDATE_ALL);
                // setBlock doesn't call setPlacedBy. It sets the initial area of the quarry, so call it as the player did.
                block.setPlacedBy(level, pos, state, player, new ItemStack(block.blockItem));
                LOGGER.info("Placed quarry at {} facing {}", pos.toShortString(), direction.getOpposite());
                if (level.getBlockEntity(pos) instanceof QuarryEntity quarry) {
                    LOGGER.info("Quarry area={}", quarry.getArea());
                } else {
                    throw new IllegalStateException("No quarry entity at " + pos.toShortString());
                }
            });
            context.waitTicks(WAIT_TICKS); // wait until the block entity is created in the client
            // The sync packet sent in the same tick as the placement may arrive before the client creates the block entity.
            // Send it again now that the block entity exists in the client.
            singleplayer.getServer().runOnServer(server -> {
                var level = server.getLevel(Level.OVERWORLD);
                var player = server.getPlayerList().getPlayers().getFirst();
                var pos = player.blockPosition().relative(player.getDirection(), DISTANCE);
                if (level.getBlockEntity(pos) instanceof QuarryEntity quarry) {
                    quarry.syncToClient();
                }
            });
            context.waitTicks(WAIT_TICKS);
            singleplayer.getConnection().waitForChunksRender();
            context.runOnClient(client -> {
                var clientPos = client.player.blockPosition().relative(client.player.getDirection(), DISTANCE);
                if (client.level.getBlockEntity(clientPos) instanceof QuarryEntity quarry) {
                    LOGGER.info("Client quarry renderMode={}, area={}", quarry.renderMode(), quarry.getArea());
                } else {
                    LOGGER.info("No quarry entity in client at {}", clientPos.toShortString());
                }
            });
            context.takeScreenshot("quarryplus_place_quarry");

            // Look at the quarry and right-click to open the GUI.
            context.runOnClient(client -> {
                client.player.setXRot(LOOK_DOWN_PITCH);
                LOGGER.info("Player rotation: pitch={}, yaw={}", client.player.getXRot(), client.player.getYRot());
            });
            context.waitTick();
            context.runOnClient(client -> LOGGER.info("Hit result before click: {}", client.hitResult));
            context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
            context.waitFor(client -> client.gui.screen() != null, 40);
            context.runOnClient(client -> LOGGER.info("Opened screen: {}", client.gui.screen()));
            context.waitTicks(3); // let the screen render its contents
            context.takeScreenshot("quarryplus_quarry_gui");

            // Close the GUI, fill the energy to start working.
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitFor(client -> client.gui.screen() == null, 40);
            singleplayer.getServer().runOnServer(server -> {
                var level = server.getLevel(Level.OVERWORLD);
                var player = server.getPlayerList().getPlayers().getFirst();
                var pos = player.blockPosition().relative(player.getDirection(), DISTANCE);
                if (level.getBlockEntity(pos) instanceof QuarryEntity quarry) {
                    quarry.setEnergy(quarry.getMaxEnergy(), false);
                    LOGGER.info("Quarry energy: {} / {}", quarry.getEnergy(), quarry.getMaxEnergy());
                }
            });
            for (int i = 1; i <= WORK_SCREENSHOTS; i++) {
                context.waitTicks(WORK_WAIT_TICKS);
                context.runOnClient(client -> {
                    var clientPos = client.player.blockPosition().relative(client.player.getDirection(), DISTANCE);
                    if (client.level.getBlockEntity(clientPos) instanceof QuarryEntity quarry) {
                        LOGGER.info("Client quarry renderMode={}", quarry.renderMode());
                    }
                });
                context.takeScreenshot("quarryplus_working_" + i);
            }
        }
    }
}
