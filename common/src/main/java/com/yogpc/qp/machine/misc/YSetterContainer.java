package com.yogpc.qp.machine.misc;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.QuarryPlus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class YSetterContainer extends AbstractContainerMenu {
    public static final String GUI_ID = QuarryPlus.modID + ":gui_y_setter";
    @Nullable
    final YAccessor<?> yAccessor;

    public YSetterContainer(int syncId, Inventory inventory, BlockPos pos) {
        super(PlatformAccess.getAccess().registerObjects().ySetterContainer().get(), syncId);
        var player = inventory.player;
        this.yAccessor = YAccessor.get(player.level().getBlockEntity(pos));

        addStandardInventorySlots(player.getInventory(), 8, 84);

        if (this.yAccessor != null) {
            this.yAccessor.entity().syncToClient();
        }
    }

    @Override
    public boolean stillValid(Player playerIn) {
        if (yAccessor == null) {
            return false;
        }
        return yAccessor.entity().getBlockPos().distToCenterSqr(playerIn.position()) < 64;
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        return ItemStack.EMPTY;
    }
}
