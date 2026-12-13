package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.PlatformAccess;
import com.yogpc.qp.machine.Area;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.marker.ChunkMarkerEntity;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.level.Level;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/// Closes the GUI to see the area, changes the size and the height of the area with the buttons, and closes the GUI to see the changed area each time.
///
/// The size is changed in chunk (16 blocks) by "+" and "-". The height is changed by "Top+", "Top-", "Bottom+" and "Bottom-".
@SuppressWarnings("UnstableApiUsage")
public final class ChunkMarkerGuiClientTest implements GuiBlockClientTest {
    @Override
    public String blockName() {
        return "chunk_marker";
    }

    @Override
    public Supplier<? extends QpBlock> block() {
        return PlatformAccess.getAccess().registerObjects().chunkMarkerBlock();
    }

    @Override
    public void afterGuiOpened(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        var initial = areaOnServer(singleplayer);
        GuiClientTestHelper.closeGui(context);
        context.takeScreenshot("quarryplus_chunk_marker_1_area_initial");

        // Expand the size by 1 chunk, the top and the bottom by 1.
        GuiClientTestHelper.reopenGui(context);
        press(context, "+");
        press(context, "Top+");
        press(context, "Bottom-");
        context.waitTicks(WAIT_TICKS);
        GuiClientTestHelper.closeGui(context);
        context.takeScreenshot("quarryplus_chunk_marker_2_expanded");
        var expanded = areaOnServer(singleplayer);
        LOGGER.info("Area of the chunk marker. initial={}, expanded={}", initial, expanded);
        var message = "initial=" + initial + ", after=" + expanded;
        assertEquals(sizeX(initial) + 16, sizeX(expanded), "Size X after +. " + message);
        assertEquals(sizeZ(initial) + 16, sizeZ(expanded), "Size Z after +. " + message);
        assertEquals(initial.maxY() + 1, expanded.maxY(), "Top after Top+. " + message);
        assertEquals(initial.minY() - 1, expanded.minY(), "Bottom after Bottom-. " + message);

        // Raise the top by 16, and shrink the size by 1 chunk.
        GuiClientTestHelper.reopenGui(context);
        for (int i = 0; i < 16; i++) {
            press(context, "Top+");
        }
        press(context, "-");
        context.waitTicks(WAIT_TICKS);
        GuiClientTestHelper.closeGui(context);
        context.takeScreenshot("quarryplus_chunk_marker_3_top_plus_16");
        var raised = areaOnServer(singleplayer);
        LOGGER.info("Area of the chunk marker. raised={}", raised);
        assertEquals(expanded.maxY() + 16, raised.maxY(), "Top after 16 times of Top+. " + raised);
        assertEquals(sizeX(initial), sizeX(raised), "Size X after -. " + raised);
    }

    private static void press(ClientGameTestContext context, String text) {
        GuiClientTestHelper.clickWidget(context, GuiClientTestHelper.isButton(text), 0, 0.5);
        context.waitTick();
    }

    private static int sizeX(Area area) {
        return area.maxX() - area.minX();
    }

    private static int sizeZ(Area area) {
        return area.maxZ() - area.minZ();
    }

    private static Area areaOnServer(TestSingleplayerContext singleplayer) {
        var area = new AtomicReference<Area>();
        singleplayer.getServer().runOnServer(server -> {
            var pos = GuiBlockClientTest.targetPos(GuiBlockClientTest.firstPlayer(server));
            var marker = assertInstanceOf(ChunkMarkerEntity.class, server.getLevel(Level.OVERWORLD).getBlockEntity(pos));
            area.set(marker.getLink().orElseThrow().area());
        });
        return area.get();
    }
}
