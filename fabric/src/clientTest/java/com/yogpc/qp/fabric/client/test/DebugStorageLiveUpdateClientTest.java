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

/// Adds an item and a fluid in the server while the GUI is opened. The list in the GUI must be updated.
@SuppressWarnings("UnstableApiUsage")
public final class DebugStorageLiveUpdateClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "debug_storage_live";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().debugStorageBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        assertEquals(0, DebugStorageClientTestHelper.rowCount(context));

        DebugStorageClientTestHelper.addItem(singleplayer, new ItemStack(Items.APPLE, 3));
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_debug_storage_live_1_item_added");
        assertEquals(1, DebugStorageClientTestHelper.rowCount(context), "The item must be shown while the GUI is opened.");

        // The count of the existing item is updated.
        DebugStorageClientTestHelper.addItem(singleplayer, new ItemStack(Items.APPLE, 4));
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_debug_storage_live_2_item_count_updated");
        assertEquals(1, DebugStorageClientTestHelper.rowCount(context));

        DebugStorageClientTestHelper.addFluid(singleplayer, Fluids.LAVA, 2);
        context.waitTicks(WAIT_TICKS);
        context.takeScreenshot("quarryplus_debug_storage_live_3_fluid_added");
        assertEquals(2, DebugStorageClientTestHelper.rowCount(context), "The fluid must be shown while the GUI is opened.");
    }
}
