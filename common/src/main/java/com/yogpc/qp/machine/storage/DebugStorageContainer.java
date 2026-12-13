package com.yogpc.qp.machine.storage;

import com.yogpc.qp.PlatformAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

public final class DebugStorageContainer extends AbstractContainerMenu {
    public static final String NAME = "gui_" + DebugStorageBlock.NAME;
    final DebugStorageEntity storage;

    public DebugStorageContainer(int syncId, Inventory inventory, BlockPos pos) {
        super(PlatformAccess.getAccess().registerObjects().debugStorageContainer().get(), syncId);
        storage = Objects.requireNonNull((DebugStorageEntity) inventory.player.level().getBlockEntity(pos));
        addStandardInventorySlots(inventory, 29, 107);
        storage.startOpen(inventory.player);
        storage.syncToClient();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return storage.getBlockPos().closerToCenterThan(player.position(), 8);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        storage.stopOpen(player);
    }
}
