package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpBlock;

import java.util.function.Supplier;

public final class FlexibleMarkerGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "flexible_marker";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().flexibleMarkerBlock();
    }
}
