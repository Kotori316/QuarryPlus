package com.yogpc.qp.neoforge;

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
import com.yogpc.qp.neoforge.render.*;
import com.yogpc.qp.render.RenderAdvQuarry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = QuarryPlus.modID, dist = Dist.CLIENT)
public final class QuarryPlusClientNeoForge {
    private static final DeferredRegister<BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERER_REGISTER = DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, QuarryPlus.modID);
    private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> MENU_SCREEN_REGISTER = DeferredRegister.create(ClientRegistries.MENU_SCREEN, QuarryPlus.modID);

    static {
        blockEntity(PlatformAccessNeoForge.RegisterObjectsNeoForge.QUARRY_ENTITY_TYPE, RenderQuarryNeoForge::new);
        blockEntity(PlatformAccessNeoForge.RegisterObjectsNeoForge.SOLID_FUEL_QUARRY_ENTITY_TYPE, RenderSolidFuelQuarryNeoForge::new);
        blockEntity(PlatformAccessNeoForge.RegisterObjectsNeoForge.MARKER_ENTITY_TYPE, RenderMarkerNeoForge::new);
        blockEntity(PlatformAccessNeoForge.RegisterObjectsNeoForge.FLEXIBLE_MARKER_ENTITY_TYPE, RenderFlexibleMarkerNeoForge::new);
        blockEntity(PlatformAccessNeoForge.RegisterObjectsNeoForge.CHUNK_MARKER_ENTITY_TYPE, RenderChunkMarkerNeoForge::new);
        blockEntity(PlatformAccessNeoForge.RegisterObjectsNeoForge.ADV_QUARRY_ENTITY_TYPE, RenderAdvQuarry::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.Y_SET_MENU_TYPE, YSetterScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.MOVER_MENU_TYPE, MoverScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.MODULE_MENU_TYPE, ModuleScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.FLEXIBLE_MARKER_MENU_TYPE, FlexibleMarkerScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.CHUNK_MARKER_MENU_TYPE, ChunkMarkerScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.DEBUG_STORAGE_MENU_TYPE, DebugStorageScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.SOLID_FUEL_QUARRY_MENU_TYPE, SolidFuelQuarryScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.ADV_QUARRY_MENU_TYPE, AdvQuarryScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.ADV_PUMP_MENU_TYPE, AdvPumpScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.FILTER_MODULE_MENU_TYPE, FilterModuleScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.PLACER_MENU_TYPE, PlacerScreen::new);
        menu(PlatformAccessNeoForge.RegisterObjectsNeoForge.REMOTE_PLACER_MENU_TYPE, RemotePlacerScreen::new);
    }

    public QuarryPlusClientNeoForge(IEventBus modBus, ModContainer container) {
        modBus.register(QuarryPlusClientNeoForge.class);
        BLOCK_ENTITY_RENDERER_REGISTER.register(modBus);
        MENU_SCREEN_REGISTER.register(modBus);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void clientInit(FMLClientSetupEvent event) {
        QuarryPlus.LOGGER.info("Initialize Client({})", event.getClass().getSimpleName());
        QuarryPlus.LOGGER.info("Initialize Client finished");
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(DeferredHolder<BlockEntityType<?>, ? extends BlockEntityType<? extends T>> type, BlockEntityRendererProvider<T, S> provider) {
        // The renderer is registered with the same name as the block entity type.
        BLOCK_ENTITY_RENDERER_REGISTER.register(type.getId().getPath(), () -> provider);
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menu(DeferredHolder<MenuType<?>, ? extends MenuType<? extends M>> type, MenuScreens.ScreenConstructor<M, U> constructor) {
        // The screen is registered with the same name as the menu type.
        MENU_SCREEN_REGISTER.register(type.getId().getPath(), () -> constructor);
    }
}
