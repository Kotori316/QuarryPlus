package com.yogpc.qp.fabric.client.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Moves an enchantment from a pickaxe to a quarry in the mover GUI.
///
/// The enchantments shown in the GUI are sorted by the registered name (`MoverEntity#getMovable`),
/// so the order is always `efficiency`, `fortune`, `unbreaking`.
@SuppressWarnings("UnstableApiUsage")
public final class MoverGuiClientTest implements GuiBlockClientTest {
    /// Same as the layout of `MoverContainer` and `MoverScreen`.
    private static final int IMAGE_WIDTH = 176;
    private static final int IMAGE_HEIGHT = 186;
    private static final int LEFT_SLOT = 0;
    private static final int RIGHT_SLOT = 1;
    private static final int RIGHT_SLOT_X = 8 + 144;
    private static final int RIGHT_SLOT_Y = 40;

    @Override
    public String blockName() {
        return "mover";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().moverBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        // Put the enchanted pickaxe to the left slot and the quarry to the right slot.
        singleplayer.getServer().runOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            var enchantments = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
            pickaxe.enchant(enchantments.getOrThrow(Enchantments.EFFICIENCY), 5);
            pickaxe.enchant(enchantments.getOrThrow(Enchantments.UNBREAKING), 3);
            pickaxe.enchant(enchantments.getOrThrow(Enchantments.FORTUNE), 3);
            var menu = player.containerMenu;
            LOGGER.info("Menu in server: {}", menu.getClass().getSimpleName());
            menu.getSlot(LEFT_SLOT).set(pickaxe);
            menu.getSlot(RIGHT_SLOT).set(new ItemStack(PlatformAccess.getAccess().registerObjects().quarryBlock().get().blockItem));
        });
        context.waitTicks(WAIT_TICKS); // wait until the slots and the enchantment list are synced
        context.takeScreenshot("quarryplus_mover_1_items_set");

        // Press the right arrow twice: efficiency -> fortune -> unbreaking
        clickWidget(context, isArrow(), 1, 0.5);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_2_next_1");
        clickWidget(context, isArrow(), 1, 0.5);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_3_next_2");

        // Press the enchantment button to move it. The shown enchantment is unbreaking.
        // Click the top edge because the center is covered by the slot group.
        clickWidget(context, w -> w.getClass().getSimpleName().equals("IndexedButton"), 0, 0.03);
        context.waitTicks(WAIT_TICKS);
        assertMoved(singleplayer);

        // Show the tooltip of the quarry in the right slot.
        moveCursorToSlot(context, RIGHT_SLOT_X, RIGHT_SLOT_Y);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_4_tooltip");
    }

    /// Check on the server that unbreaking moved from the pickaxe to the quarry.
    private static void assertMoved(TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runOnServer(server -> {
            var menu = server.getPlayerList().getPlayers().getFirst().containerMenu;
            var left = EnchantmentHelper.getEnchantmentsForCrafting(menu.getSlot(LEFT_SLOT).getItem());
            var right = EnchantmentHelper.getEnchantmentsForCrafting(menu.getSlot(RIGHT_SLOT).getItem());
            LOGGER.info("Enchantments after moved. left={}, right={}", left, right);
            var levels = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var unbreaking = levels.getOrThrow(Enchantments.UNBREAKING);
            var fortune = levels.getOrThrow(Enchantments.FORTUNE);
            var efficiency = levels.getOrThrow(Enchantments.EFFICIENCY);
            assertEquals(2, left.getLevel(unbreaking), "Unbreaking of the pickaxe");
            assertEquals(3, left.getLevel(fortune), "Fortune of the pickaxe");
            assertEquals(5, left.getLevel(efficiency), "Efficiency of the pickaxe");
            assertEquals(1, right.getLevel(unbreaking), "Unbreaking of the quarry");
            assertEquals(1, right.size(), "Enchantments of the quarry: " + right);
        });
    }

    private static Predicate<AbstractWidget> isArrow() {
        return w -> w.getClass().getSimpleName().equals("ArrowButton");
    }

    /// Click the widget horizontally at the center and vertically at `yFraction` of the height.
    /// The center of the enchantment button is covered by the bounds of the slot group (the slots in the both sides),
    /// which swallows the click. So the top edge of the button is clicked. The widgets matching the predicate are sorted by x and the `index`-th one is used.
    private static void clickWidget(ClientGameTestContext context, Predicate<AbstractWidget> predicate, int index, double yFraction) {
        var position = new AtomicReference<double[]>();
        context.runOnClient(client -> {
            var screen = client.gui.screen();
            List<AbstractWidget> widgets = screen.children().stream()
                .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(predicate)
                .sorted(Comparator.comparingInt(AbstractWidget::getX))
                .toList();
            var widget = widgets.get(index);
            LOGGER.info("Click {} at gui({}, {}) active={}", widget.getClass().getSimpleName(), widget.getX(), widget.getY(), widget.active);
            position.set(toWindowPosition(client.getWindow(), widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() * yFraction));
        });
        context.getInput().setCursorPos(position.get()[0], position.get()[1]);
        context.waitTick();
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
    }

    /// Move the cursor to the slot. Slot position is relative to the left top of the screen.
    private static void moveCursorToSlot(ClientGameTestContext context, int slotX, int slotY) {
        var position = new AtomicReference<double[]>();
        context.runOnClient(client -> {
            var window = client.getWindow();
            // Same as AbstractContainerScreen#init
            int leftPos = (window.getGuiScaledWidth() - IMAGE_WIDTH) / 2;
            int topPos = (window.getGuiScaledHeight() - IMAGE_HEIGHT) / 2;
            position.set(toWindowPosition(window, leftPos + slotX + 8, topPos + slotY + 8));
        });
        context.getInput().setCursorPos(position.get()[0], position.get()[1]);
    }

    /// Cursor position is in the window coordinate, not in the gui scaled one.
    private static double[] toWindowPosition(com.mojang.blaze3d.platform.Window window, double guiX, double guiY) {
        return new double[]{
            guiX * window.getScreenWidth() / window.getGuiScaledWidth(),
            guiY * window.getScreenHeight() / window.getGuiScaledHeight()
        };
    }
}
