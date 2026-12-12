package com.yogpc.qp.gametest;

import com.google.common.base.CaseFormat;
import com.kotori316.testutil.common.TestFunction;
import com.yogpc.qp.FluidStackLike;
import com.yogpc.qp.FluidStackLikeUnit;
import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.QuarryPlus;
import com.yogpc.qp.machine.MachineStorage;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class AccessFluidTest {
    public static Stream<TestFunction> empty(String batchName, String structureName) {
        return Stream.of(
            Identifier.fromNamespaceAndPath("minecraft", "bucket"),
            Identifier.fromNamespaceAndPath("minecraft", "air"),
            Identifier.fromNamespaceAndPath("minecraft", "cobblestone")
        ).map(location -> {
            var name = "AccessFluidTestEmpty_%s".formatted(location.getPath());
            return TestFunction.createWithStructure(QuarryPlus.modID, batchName, CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, name), structureName, g -> emptyBucket(g, location));
        });
    }

    private static void emptyBucket(GameTestHelper helper, Identifier location) {
        var item = BuiltInRegistries.ITEM.getValue(location);
        var access = PlatformAccess.getAccess();
        var fluid = access.getFluidInItem(new ItemStack(item));
        assertEquals(FluidStackLike.EMPTY, fluid);
        helper.succeed();
    }

    public static void waterBucket(GameTestHelper helper) {
        var access = PlatformAccess.getAccess();
        var fluid = access.getFluidInItem(new ItemStack(Items.WATER_BUCKET));
        var expected = new FluidStackLike(Fluids.WATER, FluidStackLikeUnit.ONE_BUCKET, DataComponentPatch.EMPTY);
        assertEquals(expected, fluid);
        helper.succeed();
    }

    public static void lavaBucket(GameTestHelper helper) {
        var access = PlatformAccess.getAccess();
        var fluid = access.getFluidInItem(new ItemStack(Items.LAVA_BUCKET));
        var expected = new FluidStackLike(Fluids.LAVA, FluidStackLikeUnit.ONE_BUCKET, DataComponentPatch.EMPTY);
        assertEquals(expected, fluid);
        helper.succeed();
    }

    public static void isWaterTrue(GameTestHelper helper) {
        var access = PlatformAccess.getAccess().fluidAccess();
        assertTrue(access.isWater(Fluids.WATER.defaultFluidState()));
        helper.succeed();
    }

    public static void isWaterFalse(GameTestHelper helper) {
        var access = PlatformAccess.getAccess().fluidAccess();
        assertFalse(access.isWater(Fluids.LAVA.defaultFluidState()));
        assertFalse(access.isWater(Fluids.EMPTY.defaultFluidState()));
        helper.succeed();
    }
}
