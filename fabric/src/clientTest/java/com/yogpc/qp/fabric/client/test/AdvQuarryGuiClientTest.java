package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;

import java.util.function.Supplier;

public final class AdvQuarryGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "adv_quarry";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().advQuarryBlock();
    }
}
