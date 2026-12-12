package com.yogpc.qp.fabric.machine.quarry;

import com.yogpc.qp.machine.GeneralScreenHandler;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryBlock;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryMenu;

public final class SolidFuelQuarryBlockFabric extends SolidFuelQuarryBlock {
    public SolidFuelQuarryBlockFabric() {
        super(QuarryItemFabric::new);
    }

    @Override
    protected GeneralScreenHandler.ContainerFactory<?> menuFactory() {
        return SolidFuelQuarryMenu::new;
    }
}
