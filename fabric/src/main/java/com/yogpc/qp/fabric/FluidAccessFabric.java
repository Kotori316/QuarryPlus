package com.yogpc.qp.fabric;

import com.yogpc.qp.FluidStackLike;
import com.yogpc.qp.FluidStackLikeUnit;
import com.yogpc.qp.PlatformAccess;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalFluidTags;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;

public final class FluidAccessFabric implements PlatformAccess.FluidAccess {
    @Override
    public boolean isWater(FluidState state) {
        return state.is(ConventionalFluidTags.WATER);
    }

    @Override
    public FluidStackLike getFluidInItem(ItemStack stack) {
        var storage = FluidStorage.ITEM.find(stack, ContainerItemContext.withConstant(stack));
        if (storage == null) {
            return FluidStackLike.EMPTY;
        }
        var extracted = StorageUtil.findExtractableContent(storage, null);
        if (extracted == null) {
            return FluidStackLike.EMPTY;
        }
        return new FluidStackLike(extracted.resource().getFluid(), FluidStackLikeUnit.fromFabric(extracted.amount()), extracted.resource().getComponentsPatch());
    }

    @Override
    public Component getFluidName(FluidStackLike stack) {
        return FluidVariantAttributes.getName(FluidVariant.of(stack.fluid(), stack.patch()));
    }
}
