package com.yogpc.qp.fabric.client.test;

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

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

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
    /// Top edge of the enchantment button, which is not overlapped with the slots.
    private static final double BUTTON_TOP = 0.03;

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
        GuiClientTestHelper.clickWidget(context, isArrow(), 1, 0.5);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_2_next_1");
        GuiClientTestHelper.clickWidget(context, isArrow(), 1, 0.5);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_3_next_2");

        // Press the enchantment button to move it. The shown enchantment is unbreaking.
        // The first time, press the top edge of the button. (It's outside the slots.)
        GuiClientTestHelper.clickWidget(context, isEnchantmentButton(), 0, BUTTON_TOP);
        context.waitTicks(WAIT_TICKS);
        assertMoved(singleplayer, 2, 1);

        // Show the tooltip of the quarry in the right slot.
        moveCursorToSlot(context, RIGHT_SLOT_X, RIGHT_SLOT_Y);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_4_tooltip");

        // The second time, press the center of the button. The slots must not cover the button.
        GuiClientTestHelper.clickWidget(context, isEnchantmentButton(), 0, 0.5);
        context.waitTicks(WAIT_TICKS);
        assertMoved(singleplayer, 1, 2);

        moveCursorToSlot(context, RIGHT_SLOT_X, RIGHT_SLOT_Y);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_5_tooltip_after_center_click");

        // Move all the enchantments. Unbreaking is the shown one, and it has the last level in the pickaxe.
        var unbreakingName = buttonMessage(context);
        GuiClientTestHelper.clickWidget(context, isEnchantmentButton(), 0, 0.5);
        context.waitTicks(WAIT_TICKS);
        var nextName = buttonMessage(context);
        context.takeScreenshot("quarryplus_mover_6_unbreaking_moved_all");
        assertNotEquals(unbreakingName, nextName, "The shown enchantment must change after all levels of it are moved.");
        assertFalse(nextName.isEmpty(), "Other enchantments remain.");

        // Fortune (3 levels) and efficiency (5 levels) remain.
        for (int i = 0; i < 8; i++) {
            GuiClientTestHelper.clickWidget(context, isEnchantmentButton(), 0, 0.5);
            context.waitTicks(5);
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_mover_7_all_moved");
        assertEquals("", buttonMessage(context), "Nothing to move.");
        singleplayer.getServer().runOnServer(server -> {
            var menu = server.getPlayerList().getPlayers().getFirst().containerMenu;
            var left = EnchantmentHelper.getEnchantmentsForCrafting(menu.getSlot(LEFT_SLOT).getItem());
            var right = EnchantmentHelper.getEnchantmentsForCrafting(menu.getSlot(RIGHT_SLOT).getItem());
            LOGGER.info("Enchantments after all moved. left={}, right={}", left, right);
            assertTrue(left.isEmpty(), "Enchantments of the pickaxe: " + left);
            assertEquals(3, right.size(), "Enchantments of the quarry: " + right);
        });
    }

    /// The text of the enchantment button.
    private static String buttonMessage(ClientGameTestContext context) {
        var message = new AtomicReference<String>();
        context.runOnClient(client -> message.set(client.gui.screen().children().stream()
            .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
            .filter(isEnchantmentButton())
            .findFirst().orElseThrow()
            .getMessage().getString()));
        return message.get();
    }

    /// Check on the server that unbreaking moved from the pickaxe to the quarry.
    private static void assertMoved(TestSingleplayerContext singleplayer, int pickaxeUnbreaking, int quarryUnbreaking) {
        singleplayer.getServer().runOnServer(server -> {
            var menu = server.getPlayerList().getPlayers().getFirst().containerMenu;
            var left = EnchantmentHelper.getEnchantmentsForCrafting(menu.getSlot(LEFT_SLOT).getItem());
            var right = EnchantmentHelper.getEnchantmentsForCrafting(menu.getSlot(RIGHT_SLOT).getItem());
            LOGGER.info("Enchantments after moved. left={}, right={}", left, right);
            var levels = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var unbreaking = levels.getOrThrow(Enchantments.UNBREAKING);
            var fortune = levels.getOrThrow(Enchantments.FORTUNE);
            var efficiency = levels.getOrThrow(Enchantments.EFFICIENCY);
            assertEquals(pickaxeUnbreaking, left.getLevel(unbreaking), "Unbreaking of the pickaxe");
            assertEquals(3, left.getLevel(fortune), "Fortune of the pickaxe");
            assertEquals(5, left.getLevel(efficiency), "Efficiency of the pickaxe");
            assertEquals(quarryUnbreaking, right.getLevel(unbreaking), "Unbreaking of the quarry");
            assertEquals(1, right.size(), "Enchantments of the quarry: " + right);
        });
    }

    private static Predicate<AbstractWidget> isEnchantmentButton() {
        return w -> w.getClass().getSimpleName().equals("IndexedButton");
    }

    private static Predicate<AbstractWidget> isArrow() {
        return w -> w.getClass().getSimpleName().equals("ArrowButton");
    }

    /// Move the cursor to the slot. Slot position is relative to the left top of the screen.
    private static void moveCursorToSlot(ClientGameTestContext context, int slotX, int slotY) {
        var position = new AtomicReference<double[]>();
        context.runOnClient(client -> {
            var window = client.getWindow();
            // Same as AbstractContainerScreen#init
            int leftPos = (window.getGuiScaledWidth() - IMAGE_WIDTH) / 2;
            int topPos = (window.getGuiScaledHeight() - IMAGE_HEIGHT) / 2;
            position.set(GuiClientTestHelper.toWindowPosition(window, leftPos + slotX + 8, topPos + slotY + 8));
        });
        context.getInput().setCursorPos(position.get()[0], position.get()[1]);
    }
}
