package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.FluidStackLike;
import com.yogpc.qp.FluidStackLikeUnit;
import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.MachineStorage;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/// Operations for the tests of the debug storage GUI.
@SuppressWarnings("UnstableApiUsage")
final class DebugStorageClientTestHelper {
    /// Height of a row in the list of `ItemCountList`.
    private static final int ROW_HEIGHT = 22;

    private DebugStorageClientTestHelper() {
    }

    /// Insert the item to the storage on the server, in the same way as the pipes do.
    static void addItem(TestSingleplayerContext singleplayer, ItemStack stack) {
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            PlatformAccess.getAccess().transfer().transferItem(server.getLevel(Level.OVERWORLD), pos, stack, Direction.UP, false);
        });
    }

    static void addFluid(TestSingleplayerContext singleplayer, Fluid fluid, int buckets) {
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var stack = new FluidStackLike(fluid, FluidStackLikeUnit.fromCommon(MachineStorage.ONE_BUCKET * (long) buckets), DataComponentPatch.EMPTY);
            var remaining = PlatformAccess.getAccess().transfer().transferFluid(server.getLevel(Level.OVERWORLD), pos, stack, Direction.UP, false);
            GuiBlockClientTest.LOGGER.info("Fluid remaining after insertion: {}", remaining);
        });
    }

    /// Make the enchanted item with the registries of the server.
    static ItemStack enchanted(TestSingleplayerContext singleplayer, ItemStack stack, ResourceKey<Enchantment> key, int level) {
        var result = new AtomicReference<ItemStack>();
        singleplayer.getServer().runOnServer(server -> {
            var enchantment = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
            stack.enchant(enchantment, level);
            result.set(stack);
        });
        return result.get();
    }

    /// The number of the rows in the list of the opened debug storage screen.
    static int rowCount(ClientGameTestContext context) {
        var count = new AtomicInteger();
        context.runOnClient(client -> count.set(list(client.gui.screen()).children().size()));
        return count.get();
    }

    static double scrollAmount(ClientGameTestContext context) {
        var amount = new AtomicReference<Double>();
        context.runOnClient(client -> amount.set(list(client.gui.screen()).scrollAmount()));
        return amount.get();
    }

    /// Move the cursor onto the row of the list. The row is counted from the top of the list, ignoring the scroll.
    static void moveCursorToRow(ClientGameTestContext context, int row) {
        GuiClientTestHelper.moveCursorToWidget(context, w -> w.getClass().getSimpleName().equals("ItemCountList"), 0, 0);
        var position = new AtomicReference<double[]>();
        context.runOnClient(client -> {
            var list = list(client.gui.screen());
            // The center of the row. The list has 4 pixels of the padding on the top.
            position.set(GuiClientTestHelper.toWindowPosition(client.getWindow(), list.getX() + list.getWidth() / 2.0 - 30, list.getY() + 4 + row * ROW_HEIGHT + ROW_HEIGHT / 2.0));
        });
        context.getInput().setCursorPos(position.get()[0], position.get()[1]);
        context.waitTicks(5); // The tooltip is shown in the next frame.
    }

    private static AbstractSelectionList<?> list(Screen screen) {
        return screen.children().stream()
            .filter(c -> c.getClass().getSimpleName().equals("ItemCountList"))
            .map(AbstractSelectionList.class::cast)
            .findFirst().orElseThrow();
    }
}
