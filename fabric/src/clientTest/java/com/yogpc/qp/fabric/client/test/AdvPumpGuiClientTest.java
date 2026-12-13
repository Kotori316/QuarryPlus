package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.advpump.AdvPumpEntity;
import com.yogpc.qp.machine.misc.SmallCheckBox;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/// Presses all check boxes and hovers one of them.
@SuppressWarnings("UnstableApiUsage")
public final class AdvPumpGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "adv_pump";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().advPumpBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        var before = settingsOnServer(singleplayer);

        // Press all check boxes. All of them must be toggled.
        for (int i = 0; i < 3; i++) {
            GuiClientTestHelper.clickWidget(context, w -> w instanceof SmallCheckBox, i, 0.5);
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_adv_pump_1_checkbox_pressed");
        var after = settingsOnServer(singleplayer);
        assertEquals(before.stream().map(b -> !b).toList(), after, "Settings (frame, delete, search downward) before=" + before);

        // Hover the second check box ("delete fluid") to show the outline.
        GuiClientTestHelper.moveCursorToWidget(context, w -> w instanceof SmallCheckBox, 1, 0.5);
        context.waitTicks(5);
        context.takeScreenshot("quarryplus_adv_pump_2_checkbox_hovered");
    }

    /// @return placeFrame, deleteFluid, searchDownward
    private static List<Boolean> settingsOnServer(TestSingleplayerContext singleplayer) {
        var settings = new AtomicReference<List<Boolean>>();
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var pump = assertInstanceOf(AdvPumpEntity.class, server.getLevel(Level.OVERWORLD).getBlockEntity(pos));
            settings.set(List.of(pump.placeFrame, pump.deleteFluid, pump.searchDownward));
        });
        return settings.get();
    }
}
