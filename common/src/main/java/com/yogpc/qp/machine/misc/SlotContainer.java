package com.yogpc.qp.machine.misc;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SlotContainer extends Slot {
    private final boolean canTake;

    /// Slots in the same section are grouped and the group covers the bounding box of them.
    /// Use different sections not to cover the button between the slots.
    public SlotContainer(Container container, int slot, int x, int y, Slot.Section section, boolean canTake) {
        super(container, slot, x, y, section);
        this.canTake = canTake;
    }

    public SlotContainer(Container container, int slot, int x, int y) {
        this(container, slot, x, y, Slot.Section.CONTAINER, true);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return container.canPlaceItem(getContainerSlot(), stack);
    }

    @Override
    public boolean mayPickup(Player pPlayer) {
        return canTake;
    }
}
