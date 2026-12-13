package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.Area;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.advquarry.AdvQuarryEntity;
import com.yogpc.qp.machine.misc.SmallCheckBox;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.level.Level;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/// Changes the area with all "+" buttons, closes the GUI and opens it again, then operates the check boxes.
@SuppressWarnings("UnstableApiUsage")
public final class AdvQuarryGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "adv_quarry";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().advQuarryBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        var initial = areaOnServer(singleplayer);

        // Press all "+" buttons to expand the area in every direction by 16 blocks, regardless of the facing of the machine.
        // The buttons are sorted by x, so the indices are the same as the number of the buttons: west, north/south, north/south, east.
        for (int i = 0; i < 4; i++) {
            GuiClientTestHelper.clickWidget(context, w -> w instanceof Button b && !(w instanceof SmallCheckBox) && b.getMessage().getString().equals("+"), i, 0.5);
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_adv_quarry_1_area_expanded");
        var expanded = areaOnServer(singleplayer);
        var message = "before=" + initial + ", after=" + expanded;
        assertEquals(initial.minX() - 16, expanded.minX(), "min X. " + message);
        assertEquals(initial.maxX() + 16, expanded.maxX(), "max X. " + message);
        assertEquals(initial.minZ() - 16, expanded.minZ(), "min Z. " + message);
        assertEquals(initial.maxZ() + 16, expanded.maxZ(), "max Z. " + message);

        // Close the GUI. The yellow lines of the area in the world must be the changed one.
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitFor(client -> client.gui.screen() == null, 40);
        context.waitTicks(WAIT_TICKS);
        GuiBlockClientTest.clearToasts(context);
        context.takeScreenshot("quarryplus_adv_quarry_2_closed");

        // Open it again. The area in the GUI must be the changed one.
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
        context.waitFor(client -> client.gui.screen() != null, 40);
        context.waitTicks(WAIT_TICKS);
        GuiBlockClientTest.clearToasts(context);
        prepareGuiScreenshot(context);
        context.takeScreenshot("quarryplus_adv_quarry_3_reopened");

        // Press all check boxes. All of them must be toggled.
        for (int i = 0; i < 3; i++) {
            GuiClientTestHelper.clickWidget(context, w -> w instanceof SmallCheckBox, i, 0.5);
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_adv_quarry_4_checkbox_pressed");

        // Hover the second check box ("chunk by chunk") to show the outline.
        GuiClientTestHelper.moveCursorToWidget(context, w -> w instanceof SmallCheckBox, 1, 0.5);
        context.waitTicks(5);
        context.takeScreenshot("quarryplus_adv_quarry_5_checkbox_hovered");
    }

    private static Area areaOnServer(TestSingleplayerContext singleplayer) {
        var area = new AtomicReference<Area>();
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var entity = assertInstanceOf(AdvQuarryEntity.class, server.getLevel(Level.OVERWORLD).getBlockEntity(pos));
            area.set(entity.getArea());
        });
        return area.get();
    }
}
