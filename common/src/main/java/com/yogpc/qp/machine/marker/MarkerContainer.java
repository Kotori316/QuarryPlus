package com.yogpc.qp.machine.marker;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.QpEntity;
import com.yogpc.qp.packet.ClientSync;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public final class MarkerContainer extends AbstractContainerMenu {
    public static final String FLEXIBLE_NAME = "gui_flexible_marker";
    public static final String CHUNK_NAME = "gui_chunk_marker";

    final Player player;
    final BlockPos pos;
    final QpEntity entity;

    private MarkerContainer(MenuType<? extends MarkerContainer> type, int id, Inventory inventory, BlockPos pos, int inventoryX, int inventoryY) {
        super(type, id);
        this.player = inventory.player;
        this.pos = pos;
        this.entity = ((QpEntity) player.level().getBlockEntity(pos));
        addStandardInventorySlots(inventory, inventoryX, inventoryY);
        if (entity instanceof ClientSync sync) {
            sync.syncToClient();
        }
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return pos.closerToCenterThan(playerIn.position(), 8);
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        return ItemStack.EMPTY;
    }

    public static MarkerContainer createFlexibleMarkerContainer(int id, Inventory inventory, BlockPos pos) {
        return new MarkerContainer(PlatformAccess.getAccess().registerObjects().flexibleMarkerContainer().get(), id, inventory, pos, 29, 139);
    }

    public static MarkerContainer createChunkMarkerContainer(int id, Inventory inventory, BlockPos pos) {
        return new MarkerContainer(PlatformAccess.getAccess().registerObjects().chunkMarkerContainer().get(), id, inventory, pos, 29, 107);
    }
}
