package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;

import java.util.function.Supplier;

public final class SolidFuelQuarryGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "solid_fuel_quarry";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().solidFuelQuarryBlock();
    }
}
