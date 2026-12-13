package com.yogpc.qp.machine.advpump;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.QuarryPlus;
import com.yogpc.qp.packet.ClientSyncMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

public class AdvPumpContainer extends AbstractContainerMenu {
    public static final String NAME = "gui_" + AdvPumpBlock.NAME;
    public static final String GUI_ID = QuarryPlus.modID + ":" + NAME;
    final AdvPumpEntity pump;
    final int imageWidth;
    final int imageHeight;

    public AdvPumpContainer(int syncId, Inventory inventory, BlockPos pos) {
        super(PlatformAccess.getAccess().registerObjects().advPumpContainer().get(), syncId);
        Player player = inventory.player;
        pump = Objects.requireNonNull((AdvPumpEntity) player.level().getBlockEntity(pos),
            "Tile at %s in %s is null".formatted(pos, player.level().dimension()));
        this.imageWidth = 176;
        this.imageHeight = 166;

        addStandardInventorySlots(player.getInventory(), 8, this.imageHeight - 82);
        if (!player.level().isClientSide()) {
            PlatformAccess.getAccess().packetHandler().sendToClientPlayer(new ClientSyncMessage(pump), (ServerPlayer) player);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return pump.getBlockPos().closerToCenterThan(player.position(), 8);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }
}
