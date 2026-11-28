package com.yogpc.qp.fabric;

import com.yogpc.qp.PlatformAccess;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ItemAccessFabric implements PlatformAccess.ItemAccess {
    @Override
    @NotNull
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        var remainder = stack.getItem().getCraftingRemainder();
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }
}
