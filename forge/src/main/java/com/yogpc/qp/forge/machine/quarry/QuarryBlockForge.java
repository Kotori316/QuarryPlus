package com.yogpc.qp.forge.machine.quarry;

import com.yogpc.qp.machine.GeneralScreenHandler;
import com.yogpc.qp.machine.module.ModuleContainer;
import com.yogpc.qp.machine.quarry.QuarryBlock;

public final class QuarryBlockForge extends QuarryBlock {
    public QuarryBlockForge() {
        super(QuarryItemForge::new);
    }

    @Override
    protected GeneralScreenHandler.ContainerFactory<?> menuFactory() {
        return ModuleContainer::new;
    }
}
