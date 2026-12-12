package com.yogpc.qp.forge.machine.quarry;

import com.yogpc.qp.machine.GeneralScreenHandler;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryBlock;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryMenu;

public final class SolidFuelQuarryBlockForge extends SolidFuelQuarryBlock {
    public SolidFuelQuarryBlockForge() {
        super(QuarryItemForge::new);
    }

    @Override
    protected GeneralScreenHandler.ContainerFactory<?> menuFactory() {
        return SolidFuelQuarryMenu::new;
    }
}
