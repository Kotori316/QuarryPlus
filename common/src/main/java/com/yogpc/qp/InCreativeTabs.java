package com.yogpc.qp;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ItemLike;

import java.util.stream.Stream;

public interface InCreativeTabs {

    default Stream<ItemStack> creativeTabItem(CreativeModeTab.ItemDisplayParameters parameters) {
        return Stream.of(new ItemStack((ItemLike) this));
    }

    static Stream<ItemStack> enchantedCreativeTabItems(ItemLike item, HolderLookup.Provider holders) {
        Stream.Builder<ItemStack> builder = Stream.builder();
        var stack = new ItemStack(item);
        builder.add(stack);

        var lookup = holders.lookupOrThrow(Registries.ENCHANTMENT);
        var efficiency = lookup.getOrThrow(Enchantments.EFFICIENCY);
        var unbreaking = lookup.getOrThrow(Enchantments.UNBREAKING);
        var fortune = lookup.getOrThrow(Enchantments.FORTUNE);
        var silkTouch = lookup.getOrThrow(Enchantments.SILK_TOUCH);
        {
            var e = stack.copy();
            e.enchant(efficiency, 5);
            builder.add(e);
        }
        {
            var e = stack.copy();
            e.enchant(efficiency, 5);
            e.enchant(unbreaking, 3);
            e.enchant(fortune, 3);
            builder.add(e);
        }
        {
            var e = stack.copy();
            e.enchant(efficiency, 5);
            e.enchant(unbreaking, 3);
            e.enchant(silkTouch, 1);
            builder.add(e);
        }
        return builder.build();
    }
}
