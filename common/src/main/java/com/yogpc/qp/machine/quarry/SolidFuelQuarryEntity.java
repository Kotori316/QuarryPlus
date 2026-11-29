package com.yogpc.qp.machine.quarry;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.PowerMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.stream.Stream;

public abstract class SolidFuelQuarryEntity extends QuarryEntity {
    /**
     * Total energy in FE per 1 tick of burn time of a fuel. (e.g. Coal: 1600 ticks -> 6400 FE)
     * It is 10 FE, same as general thermal generators, multiplied by 0.4, the efficiency of this machine.
     * This value is independent of {@link PowerMap.SolidFuelQuarry#generationSpeed()}, so the total energy of a fuel is fixed even if the speed is changed.
     * The running time of a fuel is {@code burnTime * TOTAL_FE_PER_BURN_TICK / generationSpeed} ticks.
     */
    static final double TOTAL_FE_PER_BURN_TICK = 10d * 0.4d;
    final SimpleContainer fuelContainer;
    int fuelCount;

    protected SolidFuelQuarryEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.fuelContainer = new FuelContainer(1, this);
    }

    @Override
    protected PowerMap.SolidFuelQuarry powerMap() {
        return PlatformAccess.config().powerMap().solidFuelQuarry();
    }

    public int getFuelCount() {
        return fuelCount;
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        fuelContainer.storeAsItemList(output.list("fuelContainer", ItemStack.CODEC));
        output.putInt("fuelCount", fuelCount);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        fuelContainer.fromItemList(input.listOrEmpty("fuelContainer", ItemStack.CODEC));
        fuelCount = input.getIntOr("fuelCount", 0);
    }

    /**
     * To drop items in fuel slots
     */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState blockState) {
        super.preRemoveSideEffects(pos, blockState);
        if (level != null) {
            Containers.dropContents(level, pos, fuelContainer);
        }
    }

    @Override
    public Stream<MutableComponent> checkerLogs() {
        return Stream.concat(
            super.checkerLogs(),
            Stream.of(detail(ChatFormatting.GREEN, "FuelCount", String.valueOf(fuelCount)))
        );
    }

    /**
     * No enchantments are supported.
     */
    @Override
    @NotNull
    public ItemEnchantments getEnchantments() {
        return ItemEnchantments.EMPTY;
    }

    @Override
    public void setEnchantments(@NotNull ItemEnchantments enchantments) {
        // Do nothing
    }

    @Override
    protected long getMaxReceive() {
        // This machine doesn't accept energy from outside.
        return 0;
    }

    /**
     * Burn time of the stack as a fuel. In 26.3 or later, it is defined by {@link DataComponents#COOKING_FUEL} and resolved with a loot context.
     * The context is the same as the one of furnaces, except for the platform specific parameters.
     *
     * @return the burn time in tick. 0 if the stack is not a fuel.
     */
    int burnTime(ServerLevel level, ItemStack stack) {
        var context = new LootContext.Builder(
            new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
                .withParameter(LootContextParams.BLOCK_ENTITY, this)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()))
                .withParameter(LootContextParams.CONTAINER, this.fuelContainer)
                .create(LootContextParamSets.CONTAINER_PROCESS)
        ).create(Optional.empty());
        return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
    }

    @SuppressWarnings("unused")
    static void tickFuel(Level level, BlockPos pos, BlockState state, SolidFuelQuarryEntity quarry) {
        if (!(level instanceof ServerLevel serverLevel) || !quarry.enabled) return;
        var generationSpeed = quarry.powerMap().generationSpeed();
        if (generationSpeed <= 0) return;
        var tickEnergy = (long) (generationSpeed * ONE_FE);
        if (quarry.fuelCount <= 0) {
            var fuel = quarry.fuelContainer.getItem(0);
            int burnTime = quarry.burnTime(serverLevel, fuel);
            if (burnTime > 0) {
                // fuelCount is the number of ticks to generate energy: (total energy of the fuel) / (energy generated in a tick)
                quarry.fuelCount += (int) (burnTime * TOTAL_FE_PER_BURN_TICK / generationSpeed);
                var remaining = PlatformAccess.getAccess().itemAccess().getCraftingRemainingItem(fuel);
                if (!remaining.isEmpty() && fuel.getCount() == 1) {
                    // e.g. Lava bucket -> Bucket
                    quarry.fuelContainer.setItem(0, remaining);
                } else {
                    fuel.shrink(1);
                    quarry.fuelContainer.setChanged();
                    if (!remaining.isEmpty()) {
                        // The slot is still used by the fuel, so the remaining item has no place to go. Store it as the last resort.
                        quarry.storage.addItem(remaining);
                    }
                }
            }
        }
        if (quarry.fuelCount > 0 && quarry.getMaxEnergy() - quarry.getEnergy() >= tickEnergy) {
            quarry.setEnergy(quarry.getEnergy() + tickEnergy, true);
            quarry.fuelCount -= 1;
            quarry.setChanged();
        }
    }

    private static class FuelContainer extends SimpleContainer {
        private final SolidFuelQuarryEntity entity;

        FuelContainer(int size, SolidFuelQuarryEntity entity) {
            super(size);
            this.entity = entity;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            entity.setChanged();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            if (entity.level instanceof ServerLevel serverLevel) {
                return entity.burnTime(serverLevel, stack) > 0;
            }
            // In client, the burn time can't be resolved because it requires a loot context. So the existence of the component is used instead.
            return stack.has(DataComponents.COOKING_FUEL);
        }
    }
}
