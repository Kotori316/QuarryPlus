package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Puts an item and a fluid to the storage and checks the list. The name of the row is shown by the tooltip when the row is hovered.
@SuppressWarnings("UnstableApiUsage")
public final class DebugStorageGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "debug_storage";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().debugStorageBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        assertEquals(0, DebugStorageClientTestHelper.rowCount(context), "The storage is empty at first.");

        DebugStorageClientTestHelper.addItem(singleplayer, new ItemStack(Items.DIAMOND, 12));
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_debug_storage_1_item");
        assertEquals(1, DebugStorageClientTestHelper.rowCount(context));
        DebugStorageClientTestHelper.moveCursorToRow(context, 0);
        context.takeScreenshot("quarryplus_debug_storage_2_item_hovered");

        DebugStorageClientTestHelper.addFluid(singleplayer, Fluids.WATER, 3);
        context.waitTicks(WAIT_TICKS);
        assertEquals(2, DebugStorageClientTestHelper.rowCount(context));
        DebugStorageClientTestHelper.moveCursorToRow(context, 1);
        context.takeScreenshot("quarryplus_debug_storage_3_fluid_hovered");
    }
}
