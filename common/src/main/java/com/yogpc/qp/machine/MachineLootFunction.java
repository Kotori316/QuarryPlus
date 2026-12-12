package com.yogpc.qp.machine;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;

public final class MachineLootFunction extends LootItemConditionalFunction.ContextUser {
    public static final String NAME = "machine_loot_function";
    public static final MapCodec<MachineLootFunction> SERIALIZER = RecordCodecBuilder.mapCodec(instance ->
        commonFields(instance).apply(instance, MachineLootFunction::new));

    private MachineLootFunction(Optional<Holder<LootItemCondition>> conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        var blockEntity = context.getOptional(LootContextParams.BLOCK_ENTITY);
        process(stack, blockEntity);
        return stack;
    }

    @Override
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(LootContextParams.BLOCK_ENTITY);
    }

    @Override
    public MapCodec<? extends MachineLootFunction> codec() {
        return SERIALIZER;
    }

    public static void process(ItemStack stack, @Nullable BlockEntity entity) {
        if (entity != null) {
            stack.applyComponents(entity.collectComponents());
        }
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return LootItemConditionalFunction.simpleBuilder(MachineLootFunction::new);
    }
}
