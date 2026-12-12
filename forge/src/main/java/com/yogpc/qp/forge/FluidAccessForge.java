package com.yogpc.qp.forge;

import com.yogpc.qp.PlatformAccess;
import net.minecraftforge.common.Tags;
import net.minecraft.world.level.material.FluidState;

public final class FluidAccessForge implements PlatformAccess.FluidAccess {
    @Override
    public boolean isWater(FluidState state) {
        return state.is(Tags.Fluids.WATER);
    }
}
