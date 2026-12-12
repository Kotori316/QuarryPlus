package com.yogpc.qp.forge;

import com.yogpc.qp.QuarryPlus;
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
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class QuarryPlusClientForge {
    private static final DeferredRegister<BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERER_REGISTER = DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, QuarryPlus.modID);
    private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> MENU_SCREEN_REGISTER = DeferredRegister.create(ClientRegistries.MENU_SCREEN, QuarryPlus.modID);

    static {
        blockEntity(PlatformAccessForge.RegisterObjectsForge.QUARRY_ENTITY_TYPE, RenderQuarry::new);
        blockEntity(PlatformAccessForge.RegisterObjectsForge.SOLID_FUEL_QUARRY_ENTITY_TYPE, RenderSolidFuelQuarry::new);
        blockEntity(PlatformAccessForge.RegisterObjectsForge.MARKER_ENTITY_TYPE, RenderMarker::new);
        blockEntity(PlatformAccessForge.RegisterObjectsForge.FLEXIBLE_MARKER_ENTITY_TYPE, RenderFlexibleMarker::new);
        blockEntity(PlatformAccessForge.RegisterObjectsForge.CHUNK_MARKER_ENTITY_TYPE, RenderChunkMarker::new);
        blockEntity(PlatformAccessForge.RegisterObjectsForge.ADV_QUARRY_ENTITY_TYPE, RenderAdvQuarry::new);
        menu(PlatformAccessForge.RegisterObjectsForge.Y_SET_MENU_TYPE, YSetterScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.MOVER_MENU_TYPE, MoverScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.MODULE_MENU_TYPE, ModuleScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.FLEXIBLE_MARKER_MENU_TYPE, FlexibleMarkerScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.CHUNK_MARKER_MENU_TYPE, ChunkMarkerScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.DEBUG_STORAGE_MENU_TYPE, DebugStorageScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.SOLID_FUEL_QUARRY_MENU_TYPE, SolidFuelQuarryScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.ADV_QUARRY_MENU_TYPE, AdvQuarryScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.ADV_PUMP_MENU_TYPE, AdvPumpScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.FILTER_MODULE_MENU_TYPE, FilterModuleScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.PLACER_MENU_TYPE, PlacerScreen::new);
        menu(PlatformAccessForge.RegisterObjectsForge.REMOTE_PLACER_MENU_TYPE, RemotePlacerScreen::new);
    }

    static void registerClientBus(BusGroup modBus) {
        FMLClientSetupEvent.getBus(modBus).addListener(QuarryPlusClientForge::clientInit);
        BLOCK_ENTITY_RENDERER_REGISTER.register(modBus);
        MENU_SCREEN_REGISTER.register(modBus);
    }

    public static void clientInit(FMLClientSetupEvent event) {
        QuarryPlus.LOGGER.info("Initialize Client({})", event.getClass().getSimpleName());
        setRenderLayer();
        QuarryPlus.LOGGER.info("Initialize Client finished");
    }

    private static void setRenderLayer() {
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(RegistryObject<? extends BlockEntityType<? extends T>> type, BlockEntityRendererProvider<T, S> provider) {
        // The renderer is registered with the same name as the block entity type.
        BLOCK_ENTITY_RENDERER_REGISTER.register(type.getId().getPath(), () -> provider);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menu(RegistryObject<? extends MenuType<? extends M>> type, MenuScreens.ScreenConstructor<M, @NotNull U> constructor) {
        // The screen is registered with the same name as the menu type.
        MENU_SCREEN_REGISTER.register(type.getId().getPath(), () -> constructor);
    }
}
