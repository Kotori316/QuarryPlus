package com.yogpc.qp.fabric.client.test;

import com.yogpc.qp.QuarryPlus;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/// Minimal client game test. Creates a singleplayer world and takes a screenshot.
@SuppressWarnings("UnstableApiUsage")
public final class LoadClientTest implements FabricClientGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoadClientTest.class);

    @Override
    public void runTest(ClientGameTestContext context) {
        LOGGER.info("Running client test: {} ({})", getClass().getSimpleName(), QuarryPlus.modID);
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            context.takeScreenshot("quarryplus_load");
        }
    }
}
