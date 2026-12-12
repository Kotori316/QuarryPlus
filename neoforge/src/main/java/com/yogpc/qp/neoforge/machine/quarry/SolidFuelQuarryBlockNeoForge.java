package com.yogpc.qp.neoforge.machine.quarry;

import com.yogpc.qp.machine.GeneralScreenHandler;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryBlock;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryMenu;

public final class SolidFuelQuarryBlockNeoForge extends SolidFuelQuarryBlock {
    public SolidFuelQuarryBlockNeoForge() {
        super(QuarryItemNeoForge::new);
    }

    @Override
    protected GeneralScreenHandler.ContainerFactory<?> menuFactory() {
        return SolidFuelQuarryMenu::new;
    }
}
