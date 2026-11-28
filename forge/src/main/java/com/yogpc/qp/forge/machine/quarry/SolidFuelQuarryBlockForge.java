package com.yogpc.qp.forge.machine.quarry;

import com.yogpc.qp.machine.GeneralScreenHandler;
import com.yogpc.qp.machine.quarry.QuarryEntity;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryBlock;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class SolidFuelQuarryBlockForge extends SolidFuelQuarryBlock {
    public SolidFuelQuarryBlockForge() {
        super(QuarryItemForge::new);
    }

    @Override
    protected void openGui(ServerPlayer player, Level level, BlockPos pos, QuarryEntity quarry) {
        player.openMenu(new GeneralScreenHandler<>(quarry, SolidFuelQuarryMenu::new), pos);
    }
}
