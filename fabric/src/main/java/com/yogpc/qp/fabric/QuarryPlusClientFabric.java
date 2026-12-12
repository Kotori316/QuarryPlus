package com.yogpc.qp.fabric;

import com.yogpc.qp.QuarryPlus;
import net.minecraft.resources.Identifier;
import com.yogpc.qp.machine.placer.PlacerContainer;
import com.yogpc.qp.machine.module.FilterModuleContainer;
import com.yogpc.qp.machine.advpump.AdvPumpContainer;
import com.yogpc.qp.machine.advquarry.AdvQuarryContainer;
import com.yogpc.qp.machine.storage.DebugStorageContainer;
import com.yogpc.qp.machine.marker.MarkerContainer;
import com.yogpc.qp.machine.module.ModuleContainer;
import com.yogpc.qp.machine.mover.MoverContainer;
import com.yogpc.qp.machine.misc.YSetterContainer;
import com.yogpc.qp.fabric.machine.quarry.QuarryMenuFabric;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryMenu;
import com.yogpc.qp.fabric.machine.quarry.QuarryScreenFabric;
import com.yogpc.qp.fabric.packet.PacketHandler;
import com.yogpc.qp.machine.advpump.AdvPumpScreen;
import com.yogpc.qp.machine.advquarry.AdvQuarryScreen;
import com.yogpc.qp.machine.marker.ChunkMarkerScreen;
import com.yogpc.qp.machine.marker.FlexibleMarkerScreen;
import com.yogpc.qp.machine.misc.YSetterScreen;
import com.yogpc.qp.machine.module.FilterModuleScreen;
import com.yogpc.qp.machine.module.ModuleScreen;
import com.yogpc.qp.machine.mover.MoverScreen;
import com.yogpc.qp.machine.placer.PlacerScreen;
import com.yogpc.qp.machine.placer.RemotePlacerScreen;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryScreen;
import com.yogpc.qp.machine.storage.DebugStorageScreen;
import com.yogpc.qp.render.*;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

public final class QuarryPlusClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        QuarryPlus.LOGGER.info("Initialize Client");
        PacketHandler.Client.initClient();
        blockEntity(PlatformAccessFabric.RegisterObjectsFabric.QUARRY_BLOCK.name, RenderQuarry::new);
        blockEntity(PlatformAccessFabric.RegisterObjectsFabric.SOLID_FUEL_QUARRY_BLOCK.name, RenderSolidFuelQuarry::new);
        blockEntity(PlatformAccessFabric.RegisterObjectsFabric.MARKER_BLOCK.name, RenderMarker::new);
        blockEntity(PlatformAccessFabric.RegisterObjectsFabric.FLEXIBLE_MARKER_BLOCK.name, RenderFlexibleMarker::new);
        blockEntity(PlatformAccessFabric.RegisterObjectsFabric.CHUNK_MARKER_BLOCK.name, RenderChunkMarker::new);
        blockEntity(PlatformAccessFabric.RegisterObjectsFabric.ADV_QUARRY_BLOCK.name, RenderAdvQuarry::new);
        menu(Identifier.parse(QuarryMenuFabric.GUI_ID), QuarryScreenFabric::new);
        menu(Identifier.parse(YSetterContainer.GUI_ID), YSetterScreen::new);
        menu(Identifier.parse(MoverContainer.GUI_ID), MoverScreen::new);
        menu(Identifier.parse(ModuleContainer.GUI_ID), ModuleScreen::new);
        menu(Identifier.fromNamespaceAndPath(QuarryPlus.modID, MarkerContainer.FLEXIBLE_NAME), FlexibleMarkerScreen::new);
        menu(Identifier.fromNamespaceAndPath(QuarryPlus.modID, MarkerContainer.CHUNK_NAME), ChunkMarkerScreen::new);
        menu(Identifier.fromNamespaceAndPath(QuarryPlus.modID, DebugStorageContainer.NAME), DebugStorageScreen::new);
        menu(Identifier.parse(SolidFuelQuarryMenu.GUI_ID), SolidFuelQuarryScreen::new);
        menu(Identifier.parse(AdvQuarryContainer.GUI_ID), AdvQuarryScreen::new);
        menu(Identifier.parse(AdvPumpContainer.GUI_ID), AdvPumpScreen::new);
        menu(Identifier.parse(FilterModuleContainer.GUI_ID), FilterModuleScreen::new);
        menu(Identifier.parse(PlacerContainer.PLACER_GUI_ID), PlacerScreen::new);
        menu(Identifier.parse(PlacerContainer.REMOTE_PLACER_GUI_ID), RemotePlacerScreen::new);
        QuarryPlus.LOGGER.info("Initialize Client finished");
    }

    /// Used to fix the type of `provider`
    private static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(Identifier name, BlockEntityRendererProvider<T, S> provider) {
        var key = ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, name);
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, key, provider);
    }

    /// Used to fix the type of `constructor`
    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menu(Identifier name, MenuScreens.ScreenConstructor<M, @NotNull U> constructor) {
        var key = ResourceKey.create(ClientRegistries.MENU_SCREEN, name);
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, key, constructor);
    }
}
