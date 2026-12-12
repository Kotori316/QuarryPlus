package com.yogpc.qp.fabric;

import com.yogpc.qp.PlatformAccess;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalFluidTags;
import net.minecraft.world.level.material.FluidState;

public final class FluidAccessFabric implements PlatformAccess.FluidAccess {
    @Override
    public boolean isWater(FluidState state) {
        return state.is(ConventionalFluidTags.WATER);
    }
}
