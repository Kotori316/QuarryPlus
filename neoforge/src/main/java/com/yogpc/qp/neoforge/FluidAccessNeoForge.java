package com.yogpc.qp.neoforge;

import com.yogpc.qp.FluidStackLike;
import com.yogpc.qp.FluidStackLikeUnit;
import com.yogpc.qp.PlatformAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;

public final class FluidAccessNeoForge implements PlatformAccess.FluidAccess {
    @Override
    public boolean isWater(FluidState state) {
        return state.is(Tags.Fluids.WATER);
    }

    @Override
    public FluidStackLike getFluidInItem(ItemStack stack) {
        if (stack.getItem() instanceof BucketItem bucketItem && !stack.is(Items.BUCKET)) {
            return new FluidStackLike(bucketItem.getContent(), FluidStackLikeUnit.ONE_BUCKET, DataComponentPatch.EMPTY);
        }
        return FluidStackLike.EMPTY;
    }

    @Override
    public Component getFluidName(FluidStackLike stack) {
        var s = new FluidStack(stack.fluid(), stack.amount().neoForgeAmount());
        return s.getHoverName();
    }
}
