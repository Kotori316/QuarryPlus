package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.quarry.QuarryEntity;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/// Places a quarry and opens its GUI (see [GuiBlockClientTest]), then fills the energy and takes screenshots while it works.
@SuppressWarnings("UnstableApiUsage")
public final class PlaceQuarryClientTest implements GuiBlockClientTest {
    private static final int WORK_WAIT_TICKS = 100;
    private static final int WORK_SCREENSHOTS = 3;

    @Override
    public String blockName() {
        return "quarry";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().quarryBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        // Close the GUI, fill the energy to start working.
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitFor(client -> client.gui.screen() == null, 40);
        singleplayer.getServer().runOnServer(server -> {
            var level = server.getLevel(Level.OVERWORLD);
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            if (level.getBlockEntity(pos) instanceof QuarryEntity quarry) {
                quarry.setEnergy(quarry.getMaxEnergy(), false);
                LOGGER.info("Quarry energy: {} / {}", quarry.getEnergy(), quarry.getMaxEnergy());
            } else {
                throw new IllegalStateException("No quarry entity at " + pos.toShortString());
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
