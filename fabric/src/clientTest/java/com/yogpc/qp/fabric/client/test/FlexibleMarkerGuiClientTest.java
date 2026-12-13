package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.Area;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.marker.FlexibleMarkerEntity;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.level.Level;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/// Closes the GUI to see the area, expands the area to the bottom, top, left and right by 1, then the bottom and top by 16, and closes the GUI to see the changed area each time.
@SuppressWarnings("UnstableApiUsage")
public final class FlexibleMarkerGuiClientTest implements GuiBlockClientTest {
    /// Index of the buttons of the same text, sorted by x then y.
    private static final int LEFT = 0;
    private static final int UP = 1;
    private static final int DOWN = 3;
    private static final int RIGHT = 4;

    @Override
    public String blockName() {
        return "flexible_marker";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().flexibleMarkerBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        var initial = areaOnServer(singleplayer);
        closeGui(context);
        context.takeScreenshot("quarryplus_flexible_marker_1_area_initial");

        // Expand the area to the bottom, the top, the left and the right by 1.
        reopenGui(context);
        for (var button : new int[]{DOWN, UP, LEFT, RIGHT}) {
            press(context, "+", button);
        }
        context.waitTicks(WAIT_TICKS);
        closeGui(context);
        context.takeScreenshot("quarryplus_flexible_marker_2_plus_1");
        var plus1 = areaOnServer(singleplayer);
        LOGGER.info("Area of the flexible marker. initial={}, plus1={}", initial, plus1);
        var message = "initial=" + initial + ", after=" + plus1;
        assertEquals(initial.minY() - 1, plus1.minY(), "Bottom after +1. " + message);
        assertEquals(initial.maxY() + 1, plus1.maxY(), "Top after +1. " + message);
        assertEquals(initial.minX() - 1, plus1.minX(), "West after +1. " + message);
        assertEquals(initial.maxX() + 1, plus1.maxX(), "East after +1. " + message);

        // Expand the area to the bottom and the top by 16. The bottom is limited by the bottom of the world.
        reopenGui(context);
        press(context, "++", DOWN);
        press(context, "++", UP);
        context.waitTicks(WAIT_TICKS);
        closeGui(context);
        context.takeScreenshot("quarryplus_flexible_marker_3_plus_16");
        var plus16 = areaOnServer(singleplayer);
        LOGGER.info("Area of the flexible marker. plus16={}", plus16);
        assertTrue(plus16.minY() < plus1.minY(), "Bottom must go down. before=" + plus1 + ", after=" + plus16);
        assertEquals(plus1.maxY() + 16, plus16.maxY(), "Top after +16. before=" + plus1 + ", after=" + plus16);
    }

    private static void reopenGui(ClientGameTestContext context) {
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
        context.waitFor(client -> client.gui.screen() != null, 40);
        context.waitTicks(WAIT_TICKS);
        GuiBlockClientTest.clearToasts(context);
    }

    /// There are 5 buttons of the same text, sorted by x then y.
    private static void press(ClientGameTestContext context, String text, int index) {
        GuiClientTestHelper.clickWidget(context, isButton(text), index, 0.5);
    }

    private static void closeGui(ClientGameTestContext context) {
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitFor(client -> client.gui.screen() == null, 40);
        context.waitTicks(WAIT_TICKS);
        GuiBlockClientTest.clearToasts(context);
    }

    private static Predicate<AbstractWidget> isButton(String text) {
        return w -> w instanceof Button b && b.getMessage().getString().equals(text);
    }

    private static Area areaOnServer(TestSingleplayerContext singleplayer) {
        var area = new AtomicReference<Area>();
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var marker = assertInstanceOf(FlexibleMarkerEntity.class, server.getLevel(Level.OVERWORLD).getBlockEntity(pos));
            area.set(marker.getLink().orElseThrow().area());
        });
        return area.get();
    }
}
