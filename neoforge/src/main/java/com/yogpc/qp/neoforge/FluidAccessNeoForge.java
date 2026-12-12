package com.yogpc.qp.neoforge;

import com.yogpc.qp.PlatformAccess;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.world.level.material.FluidState;

public final class FluidAccessNeoForge implements PlatformAccess.FluidAccess {
    @Override
    public boolean isWater(FluidState state) {
        return state.is(Tags.Fluids.WATER);
    }
}
