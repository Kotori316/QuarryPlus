package com.yogpc.qp.neoforge.machine.quarry;

import com.yogpc.qp.machine.GeneralScreenHandler;
import com.yogpc.qp.machine.module.ModuleContainer;
import com.yogpc.qp.machine.quarry.QuarryBlock;

public final class QuarryBlockNeoForge extends QuarryBlock {
    public QuarryBlockNeoForge() {
        super(QuarryItemNeoForge::new);
    }

    @Override
    protected GeneralScreenHandler.ContainerFactory<?> menuFactory() {
        return ModuleContainer::new;
    }
}
