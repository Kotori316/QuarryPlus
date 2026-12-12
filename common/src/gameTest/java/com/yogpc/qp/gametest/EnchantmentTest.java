package com.yogpc.qp.gametest;

import com.yogpc.qp.enchantment.QuarryPickaxeEnchantment;
import com.yogpc.qp.InCreativeTabs;
import com.yogpc.qp.QuarryPlus;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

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

    private static void assertCreativeTabItems(GameTestHelper helper, String blockName) {
        var block = helper.getLevel().registryAccess().lookupOrThrow(Registries.BLOCK)
            .getOrThrow(QuarryPlus.blockKey(blockName)).value();
        var items = InCreativeTabs.enchantedCreativeTabItems(block, helper.getLevel().registryAccess()).toList();
        var efficiency = GameTestFunctions.getEnchantment(helper, net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
        var unbreaking = GameTestFunctions.getEnchantment(helper, net.minecraft.world.item.enchantment.Enchantments.UNBREAKING);
        var fortune = GameTestFunctions.getEnchantment(helper, net.minecraft.world.item.enchantment.Enchantments.FORTUNE);
        var silkTouch = GameTestFunctions.getEnchantment(helper, net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH);

        assertEquals(4, items.size());
        assertTrue(items.stream().allMatch(stack -> stack.getItem() == block.asItem()));
        assertTrue(items.get(0).getEnchantments().isEmpty());
        assertEnchantmentLevels(items.get(1), efficiency, 5, unbreaking, 0, fortune, 0, silkTouch, 0);
        assertEnchantmentLevels(items.get(2), efficiency, 5, unbreaking, 3, fortune, 3, silkTouch, 0);
        assertEnchantmentLevels(items.get(3), efficiency, 5, unbreaking, 3, fortune, 0, silkTouch, 1);
    }

    private static void assertEnchantmentLevels(ItemStack stack,
                                                 net.minecraft.core.Holder<Enchantment> efficiency, int efficiencyLevel,
                                                 net.minecraft.core.Holder<Enchantment> unbreaking, int unbreakingLevel,
                                                 net.minecraft.core.Holder<Enchantment> fortune, int fortuneLevel,
                                                 net.minecraft.core.Holder<Enchantment> silkTouch, int silkTouchLevel) {
        var enchantments = stack.getEnchantments();
        assertEquals(efficiencyLevel, enchantments.getLevel(efficiency));
        assertEquals(unbreakingLevel, enchantments.getLevel(unbreaking));
        assertEquals(fortuneLevel, enchantments.getLevel(fortune));
        assertEquals(silkTouchLevel, enchantments.getLevel(silkTouch));
    }
}
