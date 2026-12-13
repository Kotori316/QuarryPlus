package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryEntity;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Puts a coal into the fuel slot and checks the "FuelCount" shown in the GUI.
/// See {@link SolidFuelQuarryLavaGuiClientTest} for the fuel whose count exceeds the max of short.
@SuppressWarnings("UnstableApiUsage")
public final class SolidFuelQuarryGuiClientTest implements GuiBlockClientTest {
    /// Coal burns 1600 ticks. FuelCount = burnTime * 10 * 0.4 / generationSpeed (2.0).
    private static final int COAL_FUEL_COUNT = 3200;

    @Override
    public String blockName() {
        return "solid_fuel_quarry";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().solidFuelQuarryBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        var fuelCount = putFuel(context, singleplayer, Items.COAL, "coal");
        // The quarry consumes the fuel in each tick, so the count is smaller than the initial value.
        assertTrue(fuelCount > 0 && fuelCount < COAL_FUEL_COUNT, "FuelCount of coal: " + fuelCount);
        // The count is decreased in the following ticks, and the GUI shows it.
        context.waitTicks(40);
        context.takeScreenshot("quarryplus_solid_fuel_quarry_coal_after_40_ticks");
        var after = fuelCountOnServer(singleplayer);
        assertTrue(after < fuelCount, "FuelCount must decrease. before=%d, after=%d".formatted(fuelCount, after));
    }

    /// Set the fuel to the slot of the opened menu, wait for some ticks and take a screenshot.
    ///
    /// @return the fuel count in the server after the ticks
    static int putFuel(ClientGameTestContext context, TestSingleplayerContext singleplayer, Item fuel, String name) {
        singleplayer.getServer().runOnServer(server ->
            server.getPlayerList().getPlayers().getFirst().containerMenu.getSlot(0).set(new ItemStack(fuel)));
        context.waitTicks(10); // the quarry takes the fuel in a tick, then the count is synced
        context.takeScreenshot("quarryplus_solid_fuel_quarry_" + name);
        var fuelCount = fuelCountOnServer(singleplayer);
        LOGGER.info("FuelCount of {}: {}", name, fuelCount);
        return fuelCount;
    }

    static int fuelCountOnServer(TestSingleplayerContext singleplayer) {
        var count = new AtomicInteger();
        singleplayer.getServer().runOnServer(server -> {
            var level = server.getLevel(Level.OVERWORLD);
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var entity = assertInstanceOf(SolidFuelQuarryEntity.class, level.getBlockEntity(pos), "Block entity at " + pos);
            count.set(entity.getFuelCount());
        });
        return count.get();
    }
}
