package com.yogpc.qp.neoforge;

import com.yogpc.qp.machine.GeneralScreenHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Nullable;

public record NeoForgeMenuProvider<T extends AbstractContainerMenu>(
    GeneralScreenHandler<T> handler
) implements MenuProvider {
    @Override
    public Component getDisplayName() {
        return handler.getDisplayName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return handler.createMenu(containerId, inventory, player);
    }

    /**
     * Pass block pos to client.
     */
    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(handler.pos());
    }
}
