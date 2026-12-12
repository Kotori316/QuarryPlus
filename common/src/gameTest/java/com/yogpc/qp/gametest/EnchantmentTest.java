package com.yogpc.qp.gametest;

import com.yogpc.qp.enchantment.QuarryPickaxeEnchantment;
import com.yogpc.qp.InCreativeTabs;
import com.yogpc.qp.QuarryPlus;
import com.yogpc.qp.machine.advpump.AdvPumpBlock;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public final class EnchantmentTest {
    public static void findEnchantment(GameTestHelper helper) {
        var enchantment = assertDoesNotThrow(() -> GameTestFunctions.getEnchantment(helper, QuarryPickaxeEnchantment.KEY));
        assertInstanceOf(Enchantment.class, enchantment.value());
        helper.succeed();
    }

    public static void enchantmentTag(GameTestHelper helper) {
        var enchantment = GameTestFunctions.getEnchantment(helper, QuarryPickaxeEnchantment.KEY);
        assertTrue(enchantment.is(EnchantmentTags.PREVENTS_INFESTED_SPAWNS));
        helper.succeed();
    }

    public static void quarryCreativeTabItems(GameTestHelper helper) {
        assertCreativeTabItems(helper, "quarry");
        assertCreativeTabItems(helper, "adv_quarry");
        helper.succeed();
    }

    public static void advPumpCreativeTabItems(GameTestHelper helper) {
        var block = helper.getLevel().registryAccess().lookupOrThrow(Registries.BLOCK)
            .getOrThrow(QuarryPlus.blockKey("adv_pump")).value();
        var advPump = assertInstanceOf(AdvPumpBlock.class, block);
        var parameters = new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, false, helper.getLevel().registryAccess());
        var items = advPump.creativeTabItem(parameters).toList();
        var silkTouch = GameTestFunctions.getEnchantment(helper, Enchantments.SILK_TOUCH);
        var unbreaking = GameTestFunctions.getEnchantment(helper, Enchantments.UNBREAKING);
        var efficiency = GameTestFunctions.getEnchantment(helper, Enchantments.EFFICIENCY);

        assertEquals(2, items.size());
        assertTrue(items.stream().allMatch(stack -> stack.getItem() == block.asItem()));
        assertTrue(items.get(0).getEnchantments().isEmpty());
        assertEnchantmentLevels(items.get(1), Map.of(
            silkTouch, silkTouch.value().getMaxLevel(),
            unbreaking, unbreaking.value().getMaxLevel(),
            efficiency, efficiency.value().getMaxLevel()));
        helper.succeed();
    }

    private static void assertCreativeTabItems(GameTestHelper helper, String blockName) {
        var block = helper.getLevel().registryAccess().lookupOrThrow(Registries.BLOCK)
            .getOrThrow(QuarryPlus.blockKey(blockName)).value();
        var items = InCreativeTabs.enchantedCreativeTabItems(block, helper.getLevel().registryAccess()).toList();
        var efficiency = GameTestFunctions.getEnchantment(helper, Enchantments.EFFICIENCY);
        var unbreaking = GameTestFunctions.getEnchantment(helper, Enchantments.UNBREAKING);
        var fortune = GameTestFunctions.getEnchantment(helper, Enchantments.FORTUNE);
        var silkTouch = GameTestFunctions.getEnchantment(helper, Enchantments.SILK_TOUCH);

        assertEquals(4, items.size());
        assertTrue(items.stream().allMatch(stack -> stack.getItem() == block.asItem()));
        assertTrue(items.get(0).getEnchantments().isEmpty());
        assertEnchantmentLevels(items.get(1), Map.of(efficiency, 5));
        assertEnchantmentLevels(items.get(2), Map.of(efficiency, 5, unbreaking, 3, fortune, 3));
        assertEnchantmentLevels(items.get(3), Map.of(efficiency, 5, unbreaking, 3, silkTouch, 1));
    }

    private static void assertEnchantmentLevels(ItemStack stack, Map<Holder<Enchantment>, Integer> expected) {
        var enchantments = stack.getEnchantments();
        assertEquals(expected.size(), enchantments.size());
        expected.forEach((enchantment, level) -> assertEquals(level.intValue(), enchantments.getLevel(enchantment)));
    }
}
