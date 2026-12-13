package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.AbstractWidget;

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

    /// Cursor position is in the window coordinate, not in the gui scaled one.
    static double[] toWindowPosition(Window window, double guiX, double guiY) {
        return new double[]{
            guiX * window.getScreenWidth() / window.getGuiScaledWidth(),
            guiY * window.getScreenHeight() / window.getGuiScaledHeight()
        };
    }
}
