package com.yogpc.qp.fabric;

import com.mojang.serialization.MapCodec;
import com.yogpc.qp.*;
import com.yogpc.qp.config.ConfigHolder;
import com.yogpc.qp.config.EnableMap;
import com.yogpc.qp.config.QuarryConfig;
import com.yogpc.qp.fabric.config.QuarryConfigFabric;
import com.yogpc.qp.fabric.machine.advpump.AdvPumpEntityFabric;
import com.yogpc.qp.fabric.machine.advquarry.AdvQuarryBlockFabric;
import com.yogpc.qp.fabric.machine.advquarry.AdvQuarryEntityFabric;
import com.yogpc.qp.fabric.machine.misc.CheckerItemFabric;
import com.yogpc.qp.fabric.machine.misc.YSetterItemFabric;
import com.yogpc.qp.fabric.machine.quarry.*;
import com.yogpc.qp.fabric.packet.PacketHandler;
import com.yogpc.qp.machine.GeneralScreenHandler;
import com.yogpc.qp.machine.MachineLootFunction;
import com.yogpc.qp.machine.QpBlock;
import com.yogpc.qp.machine.QpItem;
import com.yogpc.qp.machine.advpump.AdvPumpBlock;
import com.yogpc.qp.machine.advpump.AdvPumpContainer;
import com.yogpc.qp.machine.advquarry.AdvQuarryBlock;
import com.yogpc.qp.machine.advquarry.AdvQuarryContainer;
import com.yogpc.qp.machine.exp.ExpModuleItem;
import com.yogpc.qp.machine.marker.*;
import com.yogpc.qp.machine.misc.*;
import com.yogpc.qp.machine.module.*;
import com.yogpc.qp.machine.mover.MoverBlock;
import com.yogpc.qp.machine.mover.MoverContainer;
import com.yogpc.qp.machine.mover.MoverEntity;
import com.yogpc.qp.machine.placer.*;
import com.yogpc.qp.machine.quarry.QuarryBlock;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryBlock;
import com.yogpc.qp.machine.quarry.SolidFuelQuarryMenu;
import com.yogpc.qp.machine.storage.DebugStorageBlock;
import com.yogpc.qp.machine.storage.DebugStorageContainer;
import com.yogpc.qp.machine.storage.DebugStorageEntity;
import com.yogpc.qp.recipe.FilterModuleExpandRecipe;
import com.yogpc.qp.recipe.InstallBedrockModuleRecipe;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.util.Lazy;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public final class PlatformAccessFabric implements PlatformAccess, ServerLifecycleEvents.ServerStopped {
    private final Lazy<RegisterObjects> itemsLazy = Lazy.lazy(RegisterObjectsFabric::new);
    private final Lazy<PacketHandler> packetHandlerLazy = Lazy.lazy(PacketHandler::new);
    private final Lazy<TransferFabric> transferLazy = Lazy.lazy(TransferFabric::new);
    private final Lazy<ItemAccessFabric> itemAccessLazy = Lazy.lazy(ItemAccessFabric::new);
    private final Lazy<FluidAccessFabric> fluidAccessLazy = Lazy.lazy(FluidAccessFabric::new);
    private final ConfigHolder configLazy = new ConfigHolder(this::modified);
    private final Lazy<Mining> miningLazy = Lazy.lazy(MiningFabric::new);

    public static final class RegisterObjectsFabric implements RegisterObjects {
        public static final QuarryBlockFabric QUARRY_BLOCK = new QuarryBlockFabric();
        public static final BlockEntityType<QuarryEntityFabric> QUARRY_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(QuarryEntityFabric::new, QUARRY_BLOCK).build();
        public static final MenuType<QuarryMenuFabric> QUARRY_MENU = new ExtendedMenuType<>(QuarryMenuFabric::new, BlockPos.STREAM_CODEC);
        public static final SolidFuelQuarryBlockFabric SOLID_FUEL_QUARRY_BLOCK = new SolidFuelQuarryBlockFabric();
        public static final BlockEntityType<SolidFuelQuarryEntityFabric> SOLID_FUEL_QUARRY_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(SolidFuelQuarryEntityFabric::new, SOLID_FUEL_QUARRY_BLOCK).build();
        public static final MenuType<SolidFuelQuarryMenu> SOLID_FUEL_QUARRY_MENU = new ExtendedMenuType<>(SolidFuelQuarryMenu::new, BlockPos.STREAM_CODEC);
        public static final AdvQuarryBlockFabric ADV_QUARRY_BLOCK = new AdvQuarryBlockFabric();
        public static final BlockEntityType<AdvQuarryEntityFabric> ADV_QUARRY_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(AdvQuarryEntityFabric::new, ADV_QUARRY_BLOCK).build();
        public static final MenuType<AdvQuarryContainer> ADV_QUARRY_MENU = new ExtendedMenuType<>(AdvQuarryContainer::new, BlockPos.STREAM_CODEC);
        public static final AdvPumpBlock ADV_PUMP_BLOCK = new AdvPumpBlock();
        public static final BlockEntityType<AdvPumpEntityFabric> ADV_PUMP_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(AdvPumpEntityFabric::new, ADV_PUMP_BLOCK).build();
        public static final MenuType<AdvPumpContainer> ADV_PUMP_MENU = new ExtendedMenuType<>(AdvPumpContainer::new, BlockPos.STREAM_CODEC);
        public static final FrameBlock FRAME_BLOCK = new FrameBlock();
        public static final SoftBlock SOFT_BLOCK = new SoftBlock();
        public static final GeneratorBlock GENERATOR_BLOCK = new GeneratorBlock();
        public static final BlockEntityType<GeneratorEntity> GENERATOR_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(GeneratorEntity::new, GENERATOR_BLOCK).build();
        public static final CheckerItemFabric CHECKER_ITEM = new CheckerItemFabric();
        public static final NormalMarkerBlock MARKER_BLOCK = new NormalMarkerBlock();
        public static final BlockEntityType<NormalMarkerEntity> MARKER_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(NormalMarkerEntity::new, MARKER_BLOCK).build();
        public static final YSetterItemFabric Y_SET_ITEM = new YSetterItemFabric();
        public static final MenuType<YSetterContainer> Y_SET_MENU = new ExtendedMenuType<>(YSetterContainer::new, BlockPos.STREAM_CODEC);
        public static final MoverBlock MOVER_BLOCK = new MoverBlock();
        public static final BlockEntityType<MoverEntity> MOVER_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(MoverEntity::new, MOVER_BLOCK).build();
        public static final MenuType<MoverContainer> MOVER_MENU = new ExtendedMenuType<>(MoverContainer::new, BlockPos.STREAM_CODEC);
        public static final PumpModuleItem PUMP_MODULE_ITEM = new PumpModuleItem();
        public static final MenuType<ModuleContainer> MODULE_MENU = new ExtendedMenuType<>(ModuleContainer::new, BlockPos.STREAM_CODEC);
        public static final BedrockModuleItem BEDROCK_MODULE_ITEM = new BedrockModuleItem();
        public static final ExpModuleItem EXP_MODULE_ITEM = new ExpModuleItem();
        public static final FlexibleMarkerBlock FLEXIBLE_MARKER_BLOCK = new FlexibleMarkerBlock();
        public static final BlockEntityType<FlexibleMarkerEntity> FLEXIBLE_MARKER_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(FlexibleMarkerEntity::new, FLEXIBLE_MARKER_BLOCK).build();
        public static final ChunkMarkerBlock CHUNK_MARKER_BLOCK = new ChunkMarkerBlock();
        public static final BlockEntityType<ChunkMarkerEntity> CHUNK_MARKER_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(ChunkMarkerEntity::new, CHUNK_MARKER_BLOCK).build();
        public static final MenuType<MarkerContainer> FLEXIBLE_MARKER_MENU = new ExtendedMenuType<>(MarkerContainer::createFlexibleMarkerContainer, BlockPos.STREAM_CODEC);
        public static final MenuType<MarkerContainer> CHUNK_MARKER_MENU = new ExtendedMenuType<>(MarkerContainer::createChunkMarkerContainer, BlockPos.STREAM_CODEC);
        public static final RepeatTickModuleItem REPEAT_TICK_MODULE_ITEM = new RepeatTickModuleItem();
        public static final DebugStorageBlock DEBUG_STORAGE_BLOCK = new DebugStorageBlock();
        public static final BlockEntityType<DebugStorageEntity> DEBUG_STORAGE_TYPE = FabricBlockEntityTypeBuilder.create(DebugStorageEntity::new, DEBUG_STORAGE_BLOCK).build();
        public static final MenuType<DebugStorageContainer> DEBUG_STORAGE_MENU = new ExtendedMenuType<>(DebugStorageContainer::new, BlockPos.STREAM_CODEC);
        public static final FilterModuleItem FILTER_MODULE_ITEM = new FilterModuleItem();
        public static final MenuType<FilterModuleContainer> FILTER_MODULE_MENU = new ExtendedMenuType<>((i, inventory, pos) -> new FilterModuleContainer(i, inventory, inventory.getSelectedItem()), BlockPos.STREAM_CODEC);
        public static final PlacerBlock PLACER_BLOCK = new PlacerBlock();
        public static final BlockEntityType<PlacerEntity> PLACER_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(PlacerEntity::new, PLACER_BLOCK).build();
        public static final MenuType<PlacerContainer> PLACER_MENU_TYPE = new ExtendedMenuType<>(PlacerContainer::createPlacerContainer, BlockPos.STREAM_CODEC);
        public static final RemotePlacerBlock REMOTE_PLACER_BLOCK = new RemotePlacerBlock();
        public static final BlockEntityType<RemotePlacerEntity> REMOTE_PLACER_ENTITY_TYPE = FabricBlockEntityTypeBuilder.create(RemotePlacerEntity::new, REMOTE_PLACER_BLOCK).build();
        public static final MenuType<PlacerContainer> REMOTE_PLACER_MENU_TYPE = new ExtendedMenuType<>(PlacerContainer::createRemotePlacerContainer, BlockPos.STREAM_CODEC);

        public static final MapCodec<MachineLootFunction> MACHINE_LOOT_FUNCTION = MachineLootFunction.SERIALIZER;

        private static final Map<Identifier, InCreativeTabs> TAB_ITEMS = new LinkedHashMap<>();
        public static final CreativeModeTab TAB = QuarryPlus.buildCreativeModeTab(FabricCreativeModeTab.builder(), (itemDisplayParameters, output) ->
            PlatformAccess.getAccess().registerObjects().allItems()
                .map(Map.Entry::getValue)
                .map(Supplier::get)
                .flatMap(inCreativeTabs -> inCreativeTabs.creativeTabItem(itemDisplayParameters))
                .forEach(output::accept)).build();
        private static final Map<Class<? extends QpBlock>, BlockEntityType<?>> BLOCK_ENTITY_TYPES = new HashMap<>();
        private static final Map<String, EnableMap.EnableOrNot> ENABLE_MAP = new HashMap<>();

        static void registerAll() {
            // Machine
            registerEntityBlock(QUARRY_BLOCK, QUARRY_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            registerEntityBlock(SOLID_FUEL_QUARRY_BLOCK, SOLID_FUEL_QUARRY_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            registerEntityBlock(ADV_QUARRY_BLOCK, ADV_QUARRY_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            registerEntityBlock(ADV_PUMP_BLOCK, ADV_PUMP_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            registerEntityBlock(GENERATOR_BLOCK, GENERATOR_ENTITY_TYPE, EnableMap.EnableOrNot.ALWAYS_ON);
            registerEntityBlock(MOVER_BLOCK, MOVER_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            registerEntityBlock(PLACER_BLOCK, PLACER_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            registerEntityBlock(REMOTE_PLACER_BLOCK, REMOTE_PLACER_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_OFF);
            // Marker
            registerEntityBlock(MARKER_BLOCK, MARKER_ENTITY_TYPE, EnableMap.EnableOrNot.ALWAYS_ON);
            registerEntityBlock(FLEXIBLE_MARKER_BLOCK, FLEXIBLE_MARKER_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            registerEntityBlock(CHUNK_MARKER_BLOCK, CHUNK_MARKER_ENTITY_TYPE, EnableMap.EnableOrNot.CONFIG_ON);
            // Module
            registerItem(PUMP_MODULE_ITEM, EnableMap.EnableOrNot.ALWAYS_OFF);
            registerItem(BEDROCK_MODULE_ITEM, EnableMap.EnableOrNot.CONFIG_OFF);
            registerItem(EXP_MODULE_ITEM, EnableMap.EnableOrNot.ALWAYS_OFF);
            registerItem(REPEAT_TICK_MODULE_ITEM, EnableMap.EnableOrNot.ALWAYS_OFF);
            registerItem(FILTER_MODULE_ITEM, EnableMap.EnableOrNot.ALWAYS_OFF);
            // Misc
            registerItem(CHECKER_ITEM, EnableMap.EnableOrNot.ALWAYS_ON);
            registerItem(Y_SET_ITEM, EnableMap.EnableOrNot.ALWAYS_ON);
            registerBlockItem(FRAME_BLOCK);
            registerBlockItem(SOFT_BLOCK, Identifier.fromNamespaceAndPath(QuarryPlus.modID, SoftBlock.NAME), softBlock -> softBlock.blockItem);
            registerEntityBlock(DEBUG_STORAGE_BLOCK, DEBUG_STORAGE_TYPE, EnableMap.EnableOrNot.ALWAYS_ON);
            Registry.register(BuiltInRegistries.MENU, QuarryMenuFabric.GUI_ID, QUARRY_MENU);
            Registry.register(BuiltInRegistries.MENU, YSetterContainer.GUI_ID, Y_SET_MENU);
            Registry.register(BuiltInRegistries.MENU, MoverContainer.GUI_ID, MOVER_MENU);
            Registry.register(BuiltInRegistries.MENU, ModuleContainer.GUI_ID, MODULE_MENU);
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(QuarryPlus.modID, MarkerContainer.FLEXIBLE_NAME), FLEXIBLE_MARKER_MENU);
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(QuarryPlus.modID, MarkerContainer.CHUNK_NAME), CHUNK_MARKER_MENU);
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(QuarryPlus.modID, DebugStorageContainer.NAME), DEBUG_STORAGE_MENU);
            Registry.register(BuiltInRegistries.MENU, SolidFuelQuarryMenu.GUI_ID, SOLID_FUEL_QUARRY_MENU);
            Registry.register(BuiltInRegistries.MENU, AdvQuarryContainer.GUI_ID, ADV_QUARRY_MENU);
            Registry.register(BuiltInRegistries.MENU, AdvPumpContainer.GUI_ID, ADV_PUMP_MENU);
            Registry.register(BuiltInRegistries.MENU, FilterModuleContainer.GUI_ID, FILTER_MODULE_MENU);
            Registry.register(BuiltInRegistries.MENU, PlacerContainer.PLACER_GUI_ID, PLACER_MENU_TYPE);
            Registry.register(BuiltInRegistries.MENU, PlacerContainer.REMOTE_PLACER_GUI_ID, REMOTE_PLACER_MENU_TYPE);
            Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, Identifier.fromNamespaceAndPath(QuarryPlus.modID, MachineLootFunction.NAME), MACHINE_LOOT_FUNCTION);
            Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(QuarryPlus.modID, QuarryPlus.modID), TAB);
            for (Map.Entry<Identifier, DataComponentType<?>> entry : QuarryDataComponents.ALL.entrySet()) {
                Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, entry.getKey(), entry.getValue());
            }
            Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath(QuarryPlus.modID, InstallBedrockModuleRecipe.NAME), InstallBedrockModuleRecipe.SERIALIZER);
            Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, FilterModuleExpandRecipe.LOCATION, FilterModuleExpandRecipe.SERIALIZER);
        }

        private static void registerEntityBlock(QpBlock block, BlockEntityType<?> entityType, EnableMap.EnableOrNot enable) {
            if (!entityType.isValid(block.defaultBlockState())) {
                throw new IllegalArgumentException("Invalid block entity type (%s) for %s".formatted(entityType, block.getClass().getSimpleName()));
            }
            registerBlockItem(block);
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, block.name, entityType);
            BLOCK_ENTITY_TYPES.put(block.getClass(), entityType);
            ENABLE_MAP.put(block.name.getPath(), enable);
        }

        private static void registerBlockItem(QpBlock block) {
            registerBlockItem(block, block.name, b -> b.blockItem);
        }

        private static <T extends Block & InCreativeTabs> void registerBlockItem(T block, Identifier name, Function<T, ? extends BlockItem> itemGetter) {
            Registry.register(BuiltInRegistries.BLOCK, name, block);
            registerItem(itemGetter.apply(block), name);
            TAB_ITEMS.put(name, block);
        }

        private static void registerItem(QpItem item, EnableMap.EnableOrNot enable) {
            registerItem(item, item.name);
            ENABLE_MAP.put(item.name.getPath(), enable);
        }

        private static void registerItem(Item item, Identifier name) {
            Registry.register(BuiltInRegistries.ITEM, name, item);
            if (item instanceof InCreativeTabs c) {
                TAB_ITEMS.put(name, c);
            }
            if (item instanceof BlockItem blockItem) {
                blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
            }
        }

        @Override
        public Supplier<? extends QuarryBlock> quarryBlock() {
            return Lazy.value(QUARRY_BLOCK);
        }

        @Override
        public Supplier<? extends FrameBlock> frameBlock() {
            return Lazy.value(FRAME_BLOCK);
        }

        @Override
        public Supplier<? extends GeneratorBlock> generatorBlock() {
            return Lazy.value(GENERATOR_BLOCK);
        }

        @Override
        public Supplier<? extends NormalMarkerBlock> markerBlock() {
            return Lazy.value(MARKER_BLOCK);
        }

        @Override
        public Supplier<? extends MoverBlock> moverBlock() {
            return Lazy.value(MOVER_BLOCK);
        }

        @Override
        public Supplier<? extends FlexibleMarkerBlock> flexibleMarkerBlock() {
            return Lazy.value(FLEXIBLE_MARKER_BLOCK);
        }

        @Override
        public Supplier<? extends ChunkMarkerBlock> chunkMarkerBlock() {
            return Lazy.value(CHUNK_MARKER_BLOCK);
        }

        @Override
        public Supplier<? extends DebugStorageBlock> debugStorageBlock() {
            return Lazy.value(DEBUG_STORAGE_BLOCK);
        }

        @Override
        public Supplier<? extends SolidFuelQuarryBlock> solidFuelQuarryBlock() {
            return Lazy.value(SOLID_FUEL_QUARRY_BLOCK);
        }

        @Override
        public Supplier<? extends AdvQuarryBlock> advQuarryBlock() {
            return Lazy.value(ADV_QUARRY_BLOCK);
        }

        @Override
        public Supplier<? extends AdvPumpBlock> advPumpBlock() {
            return Lazy.value(ADV_PUMP_BLOCK);
        }

        @Override
        public Supplier<? extends SoftBlock> softBlock() {
            return Lazy.value(SOFT_BLOCK);
        }

        @Override
        public Supplier<? extends PlacerBlock> placerBlock() {
            return Lazy.value(PLACER_BLOCK);
        }

        @Override
        public Supplier<? extends RemotePlacerBlock> remotePlacerBlock() {
            return Lazy.value(REMOTE_PLACER_BLOCK);
        }

        @Override
        public Optional<BlockEntityType<?>> getBlockEntityType(QpBlock block) {
            var t = BLOCK_ENTITY_TYPES.get(block.getClass());
            if (t == null) {
                QuarryPlus.LOGGER.warn("Unknown block type: {}", block.name);
                return Optional.empty();
            }
            return Optional.of(t);
        }

        @Override
        public Map<String, EnableMap.EnableOrNot> defaultEnableSetting() {
            return ENABLE_MAP;
        }

        @Override
        public Supplier<? extends BedrockModuleItem> bedrockModuleItem() {
            return Lazy.value(BEDROCK_MODULE_ITEM);
        }

        @Override
        public Supplier<? extends FilterModuleItem> filterModuleItem() {
            return Lazy.value(FILTER_MODULE_ITEM);
        }

        @Override
        public Stream<Map.Entry<Identifier, Supplier<? extends InCreativeTabs>>> allItems() {
            return TAB_ITEMS.entrySet().stream().map(t -> Pair.of(t.getKey(), t::getValue));
        }

        @Override
        public Supplier<MenuType<? extends YSetterContainer>> ySetterContainer() {
            return Lazy.value(Y_SET_MENU);
        }

        @Override
        public Supplier<MenuType<? extends MoverContainer>> moverContainer() {
            return Lazy.value(MOVER_MENU);
        }

        @Override
        public Supplier<MenuType<? extends ModuleContainer>> moduleContainer() {
            return Lazy.value(MODULE_MENU);
        }

        @Override
        public Supplier<MenuType<? extends MarkerContainer>> flexibleMarkerContainer() {
            return Lazy.value(FLEXIBLE_MARKER_MENU);
        }

        @Override
        public Supplier<MenuType<? extends MarkerContainer>> chunkMarkerContainer() {
            return Lazy.value(CHUNK_MARKER_MENU);
        }

        @Override
        public Supplier<MenuType<? extends DebugStorageContainer>> debugStorageContainer() {
            return Lazy.value(DEBUG_STORAGE_MENU);
        }

        @Override
        public Supplier<MenuType<? extends SolidFuelQuarryMenu>> solidFuelQuarryContainer() {
            return Lazy.value(SOLID_FUEL_QUARRY_MENU);
        }

        @Override
        public Supplier<MenuType<? extends AdvQuarryContainer>> advQuarryContainer() {
            return Lazy.value(ADV_QUARRY_MENU);
        }

        @Override
        public Supplier<MenuType<? extends AdvPumpContainer>> advPumpContainer() {
            return Lazy.value(ADV_PUMP_MENU);
        }

        @Override
        public Supplier<MenuType<? extends FilterModuleContainer>> filterModuleContainer() {
            return Lazy.value(FILTER_MODULE_MENU);
        }

        @Override
        public Supplier<MenuType<? extends PlacerContainer>> placerContainer() {
            return Lazy.value(PLACER_MENU_TYPE);
        }

        @Override
        public Supplier<MenuType<? extends PlacerContainer>> remotePlacerContainer() {
            return Lazy.value(REMOTE_PLACER_MENU_TYPE);
        }

    }

    @Override
    public ModdingPlatform platformName() {
        return ModdingPlatform.FABRIC;
    }

    @Override
    public RegisterObjects registerObjects() {
        return itemsLazy.get();
    }

    @Override
    public Packet packetHandler() {
        return packetHandlerLazy.get();
    }

    @Override
    public Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("%s.toml".formatted(QuarryPlus.modID));
    }

    @Override
    public boolean isInDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Supplier<? extends QuarryConfig> getConfig() {
        return configLazy;
    }

    @Override
    public Transfer transfer() {
        return transferLazy.get();
    }

    @Override
    public ItemAccess itemAccess() {
        return itemAccessLazy.get();
    }

    @Override
    public FluidAccess fluidAccess() {
        return fluidAccessLazy.get();
    }

    @Override
    public FluidStackLike getFluidInItem(ItemStack stack) {
        var storage = FluidStorage.ITEM.find(stack, ContainerItemContext.withConstant(stack));
        if (storage == null) {
            return FluidStackLike.EMPTY;
        }
        var extracted = StorageUtil.findExtractableContent(storage, null);
        if (extracted == null) {
            return FluidStackLike.EMPTY;
        }
        return new FluidStackLike(extracted.resource().getFluid(), FluidStackLikeUnit.fromFabric(extracted.amount()), extracted.resource().getComponentsPatch());
    }

    @Override
    public Component getFluidName(FluidStackLike stack) {
        return FluidVariantAttributes.getName(FluidVariant.of(stack.fluid(), stack.patch()));
    }

    @Override
    public <T extends AbstractContainerMenu> void openGui(ServerPlayer player, GeneralScreenHandler<T> handler) {
        player.openMenu(new ExtendedGeneralScreenHandler<>(handler));
    }

    @Override
    public Mining mining() {
        return miningLazy.get();
    }

    @Override
    public void onServerStopped(MinecraftServer server) {
        configLazy.reset();
    }

    private QuarryConfig modified() {
        return QuarryConfigFabric.load(configPath(), this::isInDevelopmentEnvironment, this::platformName);
    }
}
