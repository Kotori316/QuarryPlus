package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

/// Operations on the widgets of the opened screen, shared by the GUI tests.
@SuppressWarnings("UnstableApiUsage")
final class GuiClientTestHelper {
    private GuiClientTestHelper() {
    }

    /// Move the cursor to the widget. Horizontally at the center and vertically at `yFraction` of the height (0.5 is the center).
    /// The widgets matching the predicate are sorted by x, then y, and the `index`-th one is used.
    static void moveCursorToWidget(ClientGameTestContext context, Predicate<AbstractWidget> predicate, int index, double yFraction) {
        var position = new AtomicReference<double[]>();
        context.runOnClient(client -> {
            var screen = client.gui.screen();
            var widgets = screen.children().stream()
                .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(predicate)
                .sorted(Comparator.comparingInt(AbstractWidget::getX).thenComparingInt(AbstractWidget::getY))
                .toList();
            var widget = widgets.get(index);
            GuiBlockClientTest.LOGGER.info("Target {} at gui({}, {}) active={}", widget.getClass().getSimpleName(), widget.getX(), widget.getY(), widget.active);
            position.set(toWindowPosition(client.getWindow(), widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() * yFraction));
        });
        context.getInput().setCursorPos(position.get()[0], position.get()[1]);
        context.waitTick();
    }

    static void clickWidget(ClientGameTestContext context, Predicate<AbstractWidget> predicate, int index, double yFraction) {
        moveCursorToWidget(context, predicate, index, yFraction);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
    }

    /// Close the screen by ESC and wait until the world is shown.
    static void closeGui(ClientGameTestContext context) {
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitFor(client -> client.gui.screen() == null, 40);
        context.waitTicks(GuiBlockClientTest.WAIT_TICKS);
        GuiBlockClientTest.clearToasts(context);
    }

    /// Open the screen of the block under the crosshair by a right-click.
    static void reopenGui(ClientGameTestContext context) {
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
        context.waitFor(client -> client.gui.screen() != null, 40);
        context.waitTicks(GuiBlockClientTest.WAIT_TICKS);
        GuiBlockClientTest.clearToasts(context);
    }

    static Predicate<AbstractWidget> isButton(String text) {
        return w -> w instanceof Button b && b.getMessage().getString().equals(text);
    }

    /// Cursor position is in the window coordinate, not in the gui scaled one.
    static double[] toWindowPosition(Window window, double guiX, double guiY) {
        return new double[]{
            guiX * window.getScreenWidth() / window.getGuiScaledWidth(),
            guiY * window.getScreenHeight() / window.getGuiScaledHeight()
        };
    }
}
