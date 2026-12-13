package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertTrue;

/// Puts a lava bucket into the fuel slot. The fuel count (20000 * 10 * 0.4 / 2.0 = 40000) is larger than the max of short,
/// so the GUI must show 32767, which is `Short.MAX_VALUE`.
///
/// The quarry takes the next fuel only if the fuel count is 0, so this is a separate test from the coal one.
@SuppressWarnings("UnstableApiUsage")
public final class SolidFuelQuarryLavaGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "solid_fuel_quarry_lava";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().solidFuelQuarryBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        var fuelCount = SolidFuelQuarryGuiClientTest.putFuel(context, singleplayer, Items.LAVA_BUCKET, "lava_bucket");
        assertTrue(fuelCount > Short.MAX_VALUE, "FuelCount of lava bucket: " + fuelCount);
    }
}
