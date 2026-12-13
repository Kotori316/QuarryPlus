package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Puts the items that can't be stacked: the same one is merged into a row, the ones with different components are in different rows.
/// Then puts more kinds and scrolls the list.
@SuppressWarnings("UnstableApiUsage")
public final class DebugStorageStackClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "debug_storage_stack";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().debugStorageBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        // Pickaxes can't be stacked, but the same pickaxes are counted together.
        for (int i = 0; i < 3; i++) {
            DebugStorageClientTestHelper.addItem(singleplayer, new ItemStack(Items.DIAMOND_PICKAXE));
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_debug_storage_stack_1_same_items");
        assertEquals(1, DebugStorageClientTestHelper.rowCount(context), "Same items must be in a row.");

        // Same component: Efficiency 5 x 2
        for (int i = 0; i < 2; i++) {
            DebugStorageClientTestHelper.addItem(singleplayer,
                DebugStorageClientTestHelper.enchanted(singleplayer, new ItemStack(Items.DIAMOND_PICKAXE), Enchantments.EFFICIENCY, 5));
        }
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_debug_storage_stack_2_same_component");
        assertEquals(2, DebugStorageClientTestHelper.rowCount(context), "The enchanted pickaxes are in a row, and the plain ones are in another row.");

        // Different components: Efficiency 4 and Unbreaking 5
        DebugStorageClientTestHelper.addItem(singleplayer,
            DebugStorageClientTestHelper.enchanted(singleplayer, new ItemStack(Items.DIAMOND_PICKAXE), Enchantments.EFFICIENCY, 4));
        DebugStorageClientTestHelper.addItem(singleplayer,
            DebugStorageClientTestHelper.enchanted(singleplayer, new ItemStack(Items.DIAMOND_PICKAXE), Enchantments.UNBREAKING, 5));
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_debug_storage_stack_3_different_components");
        assertEquals(4, DebugStorageClientTestHelper.rowCount(context), "Different enchantments are in different rows.");

        // More kinds to make the list scrollable.
        for (var item : new Item[]{Items.APPLE, Items.COAL, Items.STICK, Items.DIAMOND_SWORD, Items.IRON_INGOT, Items.GOLD_INGOT}) {
            DebugStorageClientTestHelper.addItem(singleplayer, new ItemStack(item, 5));
        }
        context.waitTicks(WAIT_TICKS);
        assertEquals(10, DebugStorageClientTestHelper.rowCount(context));
        DebugStorageClientTestHelper.moveCursorToRow(context, 1);
        context.takeScreenshot("quarryplus_debug_storage_stack_4_many_rows");
        assertEquals(0, DebugStorageClientTestHelper.scrollAmount(context), 0.001);

        // Scroll to the bottom.
        for (int i = 0; i < 5; i++) {
            context.getInput().scroll(-1);
            context.waitTick();
        }
        context.waitTicks(5);
        context.takeScreenshot("quarryplus_debug_storage_stack_5_scrolled");
        assertTrue(DebugStorageClientTestHelper.scrollAmount(context) > 0, "The list must be scrolled.");
    }
}
