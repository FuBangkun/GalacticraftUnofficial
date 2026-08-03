/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import api.player.server.ServerPlayerAPI;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.*;
import micdoodle8.mods.galacticraft.api.client.IGameScreen;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.BiomeGenBaseGC;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.blocks.BlockGrating;
import micdoodle8.mods.galacticraft.core.client.gui.GuiHandler;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenBasic;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenCelestial;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenText;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.command.*;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.core.dimension.TeleportTypeEarth;
import micdoodle8.mods.galacticraft.core.dimension.TeleportTypeOrbit;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderOverworldOrbit;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.energy.grid.ChunkPowerHandler;
import micdoodle8.mods.galacticraft.core.energy.tile.TileCableIC2Sealed;
import micdoodle8.mods.galacticraft.core.entities.*;
import micdoodle8.mods.galacticraft.core.entities.player.GCCapabilities;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerBaseMP;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.core.event.LootHandlerGC;
import micdoodle8.mods.galacticraft.core.items.ItemSchematic;
import micdoodle8.mods.galacticraft.core.network.ConnectionEvents;
import micdoodle8.mods.galacticraft.core.network.ConnectionPacket;
import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler;
import micdoodle8.mods.galacticraft.core.proxy.CommonProxyCore;
import micdoodle8.mods.galacticraft.core.recipe.RecipeManagerGC;
import micdoodle8.mods.galacticraft.core.schematic.SchematicAdd;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.tile.*;
import micdoodle8.mods.galacticraft.core.util.*;
import micdoodle8.mods.galacticraft.core.world.ChunkLoadingCallback;
import micdoodle8.mods.galacticraft.core.world.gen.BiomeOrbit;
import micdoodle8.mods.galacticraft.core.world.gen.EarthGenerator;
import micdoodle8.mods.galacticraft.core.world.gen.OreGenOtherMods;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.asteroids.recipe.RecipeManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.recipe.RecipeManagerMars;
import micdoodle8.mods.galacticraft.planets.moon.ConfigManagerMoon;
import micdoodle8.mods.galacticraft.planets.moon.dimension.WorldProviderMoon;
import micdoodle8.mods.galacticraft.planets.moon.recipe.RecipeManagerMoon;
import micdoodle8.mods.galacticraft.planets.venus.recipe.RecipeManagerVenus;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryManager;
import net.minecraftforge.server.permission.DefaultPermissionLevel;
import net.minecraftforge.server.permission.PermissionAPI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedList;
import micdoodle8.mods.galacticraft.core.util.GCServerUtil;
import micdoodle8.mods.galacticraft.core.util.GCNetworkUtil;
import micdoodle8.mods.galacticraft.core.util.GCEntityRegistry;
import micdoodle8.mods.galacticraft.core.util.GCItemRegistry;

@Mod(
        modid = Reference.MOD_ID,
        name = Reference.MOD_NAME,
        version = Reference.VERSION,
        acceptedMinecraftVersions = "[1.12.2]"
)
public class Galacticraft {
    @SidedProxy(clientSide = "micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore", serverSide = "micdoodle8.mods.galacticraft.core.proxy.CommonProxyCore")
    public static CommonProxyCore proxy;

    @Instance(Reference.MOD_ID)
    public static Galacticraft instance;

    public static boolean isHeightConflictingModInstalled;

    public static GalacticraftChannelHandler packetPipeline;
    public static GCPlayerHandler handler;

    public static CreativeTabGC galacticraftBlocksTab;
    public static CreativeTabGC galacticraftItemsTab;
    public static CreativeTabGC galacticraftVehiclesTab;

    public static CelestialNode nodeMilkyWay;
    public static CelestialNode nodeSun;
    public static CelestialNode nodeMercury;
    public static CelestialNode nodeEarth;
    public static CelestialNode nodeJupiter;
    public static CelestialNode nodeSaturn;
    public static CelestialNode nodeUranus;
    public static CelestialNode nodeNeptune;
    public static CelestialNode nodeSpaceStationOverworld;

    public static LinkedList<ItemStack> itemList = new LinkedList<>();
    public static LinkedList<Item> itemListTrue = new LinkedList<>();
    public static LinkedList<Block> blocksList = new LinkedList<>();
    public static LinkedList<BiomeGenBaseGC> biomesList = new LinkedList<>();

    public static ImageWriter jpgWriter;
    public static ImageWriteParam writeParam;
    public static boolean enableJPEG = false;

    public static Logger LOGGER = LogManager.getLogger(Reference.MOD_NAME);

    static {
        FluidRegistry.enableUniversalBucket();
    }

    private static void registerCoreGameScreens() {
        if (GCServerUtil.getEffectiveSide() == Side.CLIENT) {
            IGameScreen rendererBasic = new GameScreenBasic();
            IGameScreen rendererCelest = new GameScreenCelestial();
            // Type 0 - blank
            GalacticraftRegistry.registerScreen(rendererBasic);
            // Type 1 - local space station view
            GalacticraftRegistry.registerScreen(rendererBasic);
            // Type 2 - solar system
            GalacticraftRegistry.registerScreen(rendererCelest);
            // Type 3 - local planet
            GalacticraftRegistry.registerScreen(rendererCelest);
            // Type 4 - render test
            GalacticraftRegistry.registerScreen(rendererCelest);
        } else {
            GalacticraftRegistry.registerScreensServer(5);
        }
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GCCapabilities.register();

        GCEntityRegistry.resetNextID();

        if (CompatibilityManager.isSmartMovingLoaded || CompatibilityManager.isWitcheryLoaded || CompatibilityManager.isAquaAcrobaticsLoaded) {
            isHeightConflictingModInstalled = true;
        }

        nodeMilkyWay = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "milky_way"))
                .addTrait(new OrbitableTrait()
                        .setOrbitType(OrbitableTrait.OrbitType.STATIC)
                        .setMapPosition(new Vector3(0.0D, 0.0D, 0.0D)));
        UniversalRegistry.register(nodeMilkyWay);
        GalaxyRegistry.register(nodeMilkyWay);

        nodeSun = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "sun"))
                .setUnlocalizedGalaxyName("milky_way")
                .addTrait(new OrbitableTrait()
                        .setOrbitType(OrbitableTrait.OrbitType.STATIC)
                        .setMapPosition(new Vector3(0.0D, 0.0D, 0.0D)));
        UniversalRegistry.register(nodeMilkyWay, nodeSun);
        GalaxyRegistry.register(nodeSun);

        nodeEarth = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "earth"))
                .addTrait(new OrbitableTrait()
                        .setRingColorRGB(0.1F, 0.9F, 0.6F)
                        .setPhaseShift(0.0F));
        UniversalRegistry.register(nodeSun, nodeEarth);
        GalaxyRegistry.register(nodeEarth);

        nodeSpaceStationOverworld = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "spacestation_erath"))
                .addTrait(new SpaceStationTrait())
                .addTrait(new OrbitableTrait()
                        .setRelativeSize(0.2667F)
                        .setRelativeDistance(9F, 9F)
                        .setRelativeOrbitTime(1 / 0.05F));
        UniversalRegistry.register(nodeEarth, nodeSpaceStationOverworld);
        GalaxyRegistry.register(nodeSpaceStationOverworld);

        MinecraftForge.EVENT_BUS.register(new EventHandlerGC());
        handler = new GCPlayerHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        Galacticraft.proxy.preInit(event);

        ConnectionPacket.bus = NetworkRegistry.INSTANCE.newEventDrivenChannel(ConnectionPacket.CHANNEL);
        ConnectionPacket.bus.register(new ConnectionPacket());

        ConfigManagerCore.syncConfig();

        Galacticraft.galacticraftBlocksTab = new CreativeTabGC(CreativeTabs.getNextID(), "galacticraft_blocks", null, null);
        Galacticraft.galacticraftItemsTab = new CreativeTabGC(CreativeTabs.getNextID(), "galacticraft_items", null, null);
        Galacticraft.galacticraftVehiclesTab = new CreativeTabGC(CreativeTabs.getNextID(), "galacticraft_vehicles", null, null);

        GCFluids.registerOilandFuel();

        if (CompatibilityManager.PlayerAPILoaded) {
            ServerPlayerAPI.register(Reference.MOD_ID, GCPlayerBaseMP.class);
        }

        GCBlocks.initBlocks();
        GCItems.initItems();

        GCFluids.registerFluids();

        // Force initialization of GC biome types in preInit (after config load)
        // - this helps BiomeTweaker by initializing mod biomes in a fixed order
        // during mod loading
        Galacticraft.nodeSpaceStationOverworld.setBiomeInfo(BiomeOrbit.space);

        GalacticraftPlanets.preInit(event);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        Galacticraft.galacticraftBlocksTab.setItemForTab(new ItemStack(Item.getItemFromBlock(GCBlocks.machineBase2)));
        Galacticraft.galacticraftItemsTab.setItemForTab(new ItemStack(GCItems.basicItem, 1, 14));

        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            GCBlocks.finalizeSort();
            GCItems.finalizeSort();
            GCItems.finalizeSortVehicle();
        }

        Galacticraft.proxy.init(event);

        Galacticraft.packetPipeline = GalacticraftChannelHandler.init();

        GalacticraftPlanets.init(event);

        nodeSun
                .setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/sun.png"))
                .addTrait(new EnergyEmitterTrait(10.0F))
                .addTrait(new HazardTrait(HazardTrait.HazardType.EXTREME_HEAT, HazardTrait.HazardType.HIGH_RADIATION))
                .addTrait(new micdoodle8.mods.galacticraft.api.celestial.traits.SelfLuminousTrait(1.0F, 1.5F, 0xFFFFFF));

        nodeEarth
                .setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/earth.png"))
                .addTrait(new LandableTrait(ConfigManagerCore.dimensions.idDimensionEarth, WorldProvider.class, 1)
                        .setAutoRegisterDimension(false)
                        .addChecklistKeys("equip_parachute"))
                .addTrait(new AtmosphereTrait(null, false, false, 0.0F, 0.0F, 1.0F)
                        .addGases(EnumAtmosphericGas.NITROGEN, EnumAtmosphericGas.OXYGEN, EnumAtmosphericGas.ARGON, EnumAtmosphericGas.WATER));

        nodeSpaceStationOverworld
                .setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/space_station.png"))
                .addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeOrbit.space))
                .addTrait(new LandableTrait(ConfigManagerCore.dimensions.idDimensionEarthOrbit, WorldProviderOverworldOrbit.class, 1)
                        .setDimensionIdStatic(ConfigManagerCore.dimensions.idDimensionEarthOrbitStatic)
                        .addChecklistKeys("equip_oxygen_suit", "create_grapple"))
                .addTrait(new AtmosphereTrait(false, false, false, 0.0F, 0.1F, 0.02F));
        nodeSpaceStationOverworld.setBiomeInfo(BiomeOrbit.space);

        ForgeChunkManager.setForcedChunkLoadingCallback(this, new ChunkLoadingCallback());
        MinecraftForge.EVENT_BUS.register(new ConnectionEvents());

        SchematicRegistry.registerSchematicRecipe(new SchematicAdd());
        ChunkPowerHandler.initiate();
        EnergyConfigHandler.initGas();
        LootHandlerGC.registerAll();

        this.registerCreatures();
        this.registerOtherEntities();
        this.registerTileEntities();

        // UniversalRegistry.register() already called during node creation
        // Initialize mob spawns for reachable nodes
        for (CelestialNode node : UniversalRegistry.getAllReachableNodes()) {
            node.initialiseMobSpawns();
        }
        GCDimensions.ORBIT = GalacticraftRegistry.registerDimension("Space Station", "_orbit", ConfigManagerCore.dimensions.idDimensionEarthOrbit, WorldProviderOverworldOrbit.class, false);
        if (GCDimensions.ORBIT == null) {
            Galacticraft.LOGGER.error("Failed to register space station dimension type with ID {}", ConfigManagerCore.dimensions.idDimensionEarthOrbit);
        }
        GCDimensions.ORBIT_KEEPLOADED = GalacticraftRegistry.registerDimension("Space Station", "_orbit", ConfigManagerCore.dimensions.idDimensionEarthOrbitStatic, WorldProviderOverworldOrbit.class, true);
        if (GCDimensions.ORBIT_KEEPLOADED == null) {
            Galacticraft.LOGGER.error("Failed to register space station dimension type with ID {}", ConfigManagerCore.dimensions.idDimensionEarthOrbitStatic);
        }
        GalacticraftRegistry.registerTeleportType(WorldProviderSurface.class, new TeleportTypeEarth());
        GalacticraftRegistry.registerTeleportType(WorldProviderOverworldOrbit.class, new TeleportTypeOrbit());
        GalacticraftRegistry.registerRocketGui(WorldProviderOverworldOrbit.class, new ResourceLocation(Reference.MOD_ID, "textures/gui/earth_rocket_gui.png"));
        GalacticraftRegistry.registerRocketGui(WorldProviderSurface.class, new ResourceLocation(Reference.MOD_ID, "textures/gui/earth_rocket_gui.png"));

        if (ConfigManagerCore.worldgen.enableCopperOreGen) {
            GameRegistry.registerWorldGenerator(new EarthGenerator(GCBlocks.basicBlock, 5, 24, 0, 75, 7), 4);
        }

        if (ConfigManagerCore.worldgen.enableTinOreGen) {
            GameRegistry.registerWorldGenerator(new EarthGenerator(GCBlocks.basicBlock, 6, 22, 0, 60, 7), 4);
        }

        if (ConfigManagerCore.worldgen.enableAluminumOreGen) {
            GameRegistry.registerWorldGenerator(new EarthGenerator(GCBlocks.basicBlock, 7, 18, 0, 45, 7), 4);
        }

        if (ConfigManagerCore.worldgen.enableSiliconOreGen) {
            GameRegistry.registerWorldGenerator(new EarthGenerator(GCBlocks.basicBlock, 8, 3, 0, 25, 7), 4);
        }

        registerCoreGameScreens();

        GCFluids.registerLegacyFluids();
        GCFluids.registerDispenserBehaviours();
        if (CompatibilityManager.isBCraftEnergyLoaded()) {
            GCFluids.registerBCFuel();
        }

        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_MASK, EnumExtendedInventorySlot.MASK, GCItems.oxMask);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_GEAR, EnumExtendedInventorySlot.GEAR, GCItems.oxygenGear);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_LIGHT, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxTankLight);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_LIGHT, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxTankLight);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_MEDIUM, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxTankMedium);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_MEDIUM, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxTankMedium);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_HEAVY, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxTankHeavy);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_HEAVY, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxTankHeavy);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_INFINITE, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxygenCanisterInfinite);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_INFINITE, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxygenCanisterInfinite);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_PARACHUTE, EnumExtendedInventorySlot.PARACHUTE, GCItems.parachute);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_FREQUENCY_MODULE, EnumExtendedInventorySlot.FREQUENCY_MODULE, new ItemStack(GCItems.basicItem, 1, 15));

        Galacticraft.proxy.registerFluidTexture(GCFluids.fluidOil, new ResourceLocation(Reference.MOD_ID, "textures/misc/underoil.png"));
        Galacticraft.proxy.registerFluidTexture(GCFluids.fluidFuel, new ResourceLocation(Reference.MOD_ID, "textures/misc/underfuel.png"));

        PermissionAPI.registerNode(Constants.PERMISSION_CREATE_STATION, DefaultPermissionLevel.ALL, "Allows players to create space stations");
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        Galacticraft.nodeMercury = makeDummyNode("mercury", 0.1F, 0.9F, 0.6F, 1.45F, 0.5F, 0.5F, 0.24096385542168674698795180722892F);
        Galacticraft.nodeJupiter = makeDummyNode("jupiter", 0.1F, 0.9F, 0.6F, (float) Math.PI, 1.5F, 1.5F, 11.861993428258488499452354874042F);
        Galacticraft.nodeSaturn = makeDummyNode("saturn", 0.1F, 0.9F, 0.6F, 5.45F, 1.75F, 1.75F, 29.463307776560788608981380065717F);
        Galacticraft.nodeUranus = makeDummyNode("uranus", 0.1F, 0.9F, 0.6F, 1.38F, 2.0F, 2.0F, 84.063526834611171960569550930997F);
        Galacticraft.nodeNeptune = makeDummyNode("neptune", 0.1F, 0.9F, 0.6F, 1.0F, 2.25F, 2.25F, 164.84118291347207009857612267251F);

        MinecraftForge.EVENT_BUS.register(new OreGenOtherMods());

        Galacticraft.proxy.postInit(event);

        GalacticraftPlanets.postInit(event);

        for (CelestialNode node : UniversalRegistry.getAllReachableNodes()) {
            LandableTrait land = node.getTrait(LandableTrait.class);
            if (land == null || !land.shouldAutoRegisterDimension()) {
                continue;
            }

            int dimId = land.getDimensionId();
            if (GalacticraftRegistry.isDimensionTypeIDRegistered(dimId)) {
                Galacticraft.LOGGER.info("DimensionType already registered: node={} id={} - skipping", node.getTranslationKey(), dimId);
                continue;
            }

            int id = Arrays.binarySearch(ConfigManagerCore.dimensions.staticLoadDimensions, dimId);
            Class<? extends net.minecraft.world.WorldProvider> providerClass = land.getProviderClass();
            Galacticraft.LOGGER.info("Registering DimensionType: node={} id={} provider={} suffix={}", node.getTranslationKey(), dimId, providerClass != null ? providerClass.getName() : "NULL", land.getDimensionSuffix());
            DimensionType type = GalacticraftRegistry.registerDimension(
                    node.getTranslationKey(),
                    land.getDimensionSuffix(),
                    dimId,
                    providerClass,
                    land.shouldForceStaticLoad() || id < 0);
            if (type != null) {
                Galacticraft.LOGGER.info("DimensionType REGISTERED OK: node={} id={} typeId={} expectedProvider={}",
                        node.getTranslationKey(), dimId, type.getId(),
                        providerClass != null ? providerClass.getName() : "NULL");
                node.initialiseMobSpawns();
            } else {
                DimensionType conflictType = DimensionLookup.getDimensionTypeById(dimId);
                Galacticraft.LOGGER.error("DIMENSION ID CONFLICT: node={} id={} expectedProvider={} EXISTING typeName={}",
                        node.getTranslationKey(), dimId,
                        providerClass != null ? providerClass.getName() : "NULL",
                        conflictType != null ? conflictType.getName() : "N/A");
            }
        }

        GCDimensions.MOON = DimensionLookup.getDimensionTypeById(ConfigManagerMoon.dimensions.idDimensionMoon);
        if (GCDimensions.MOON != null) {
            Galacticraft.LOGGER.info("GCDimensions.MOON set OK: id={} typeName={} expectedProvider={}",
                    GCDimensions.MOON.getId(),
                    GCDimensions.MOON.getName(),
                    WorldProviderMoon.class.getName());
        } else {
            Galacticraft.LOGGER.error("FATAL: GCDimensions.MOON is NULL! Moon dimension ID {} not found!",
                    ConfigManagerMoon.dimensions.idDimensionMoon);
        }

        CompatibilityManager.checkForCompatibleMods();
        RecipeManagerGC.loadCompatibilityRecipes();
        TileEntityDeconstructor.initialiseRecipeList();
        ItemSchematic.registerSchematicItems();
        NetworkRegistry.INSTANCE.registerGuiHandler(Galacticraft.instance, new GuiHandler());
        MinecraftForge.EVENT_BUS.register(new TickHandlerServer());
        GalaxyRegistry.refreshGalaxies();

        GalacticraftRegistry.registerScreen(new GameScreenText()); // Screen API
        // demo
        // Note: add-ons can register their own screens in postInit by calling
        // GalacticraftRegistry.registerScreen(IGameScreen) like this.
        // [Called on both client and server: do not include any client-specific
        // code in the new game screen's constructor method.]

        try {
            jpgWriter = ImageIO.getImageWritersByFormatName("jpg").next();
            writeParam = jpgWriter.getDefaultWriteParam();
            writeParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            writeParam.setCompressionQuality(1.0f);
            enableJPEG = true;
        } catch (UnsatisfiedLinkError e) {
            Galacticraft.LOGGER.error("Error initialising JPEG compressor - this is likely caused by OpenJDK.");
            e.printStackTrace();
        }
    }

    @EventHandler
    public void serverAboutToStart(FMLServerAboutToStartEvent event) {
        TickHandlerServer.restart();
    }

    @EventHandler
    public void serverInit(FMLServerStartedEvent event) {
        BlockVec3.chunkCacheDim = Integer.MAX_VALUE;
        GalacticraftPlanets.serverInit(event);
    }

    @EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        GCServerUtil.notifyStarted(event.getServer());
        File worldFolder = DimensionManager.getCurrentSaveRootDirectory();
        moveLegacyGCFileLocations(worldFolder);

        event.registerServerCommand(new CommandSpaceStationAddOwner());
        event.registerServerCommand(new CommandSpaceStationChangeOwner());
        event.registerServerCommand(new CommandSpaceStationRemoveOwner());
        event.registerServerCommand(new CommandPlanetTeleport());
        event.registerServerCommand(new CommandKeepDim());
        event.registerServerCommand(new CommandGCInv());
        event.registerServerCommand(new CommandGCKit());
        event.registerServerCommand(new CommandGCHouston());
        event.registerServerCommand(new CommandJoinSpaceRace());

        DimensionRegistry.initialiseDimensionNames();
        DimensionRegistry.registerSpaceStations(event.getServer(), new File(worldFolder, Reference.MOD_ID));

        for (CelestialNode node : UniversalRegistry.getAllReachableNodes()) {
            LandableTrait land = node.getTrait(LandableTrait.class);
            if (land != null && land.shouldAutoRegisterDimension()) {
                if (!DimensionRegistry.registerPlanet(land.getDimensionId(), true, 0)) {
                    // unreachable state tracked internally
                }
            }
        }

        GalacticraftPlanets.serverStarting(event);
    }

    private void moveLegacyGCFileLocations(File worldFolder) {
        File destFolder = new File(worldFolder, Reference.MOD_ID);
        if (!destFolder.exists()) {
            if (!destFolder.mkdirs()) {
                return;
            }
        }
        File dataFolder = new File(worldFolder, "data");
        if (!dataFolder.exists()) {
            return;
        }

        moveGCFile(new File(dataFolder, "GCAsteroidData.dat"), destFolder);
        moveGCFile(new File(dataFolder, "GCSpaceRaceData.dat"), destFolder);
        moveGCFile(new File(dataFolder, "GCSpinData.dat"), destFolder);
        moveGCFile(new File(dataFolder, "GCInv_savefile.dat"), destFolder);
        String[] names = dataFolder.list();
        for (String name : names) {
            if (name.startsWith("spacestation_") && name.endsWith(".dat")) {
                moveGCFile(new File(dataFolder, name), destFolder);
            }
        }
    }

    private void moveGCFile(File file, File destFolder) {
        if (file.exists()) {
            File destPath = new File(destFolder, file.getName());
            if (destPath.exists()) {
                Galacticraft.LOGGER.info("Deleting duplicate Galacticraft data file: {}", file.getName());
                file.delete();
                return;
            }
            try {
                java.nio.file.Files.move(file.toPath(), destPath.toPath());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @EventHandler
    public void onServerStopping(FMLServerStoppingEvent var1) {
        MapUtil.saveMapProgress();
    }

    @EventHandler
    public void onServerStop(FMLServerStoppedEvent var1) {
        // Unregister dimensions
        DimensionRegistry.unregisterPlanets();
        DimensionRegistry.unregisterSpaceStations();
        GCServerUtil.notifyStarted(null);
    }

    private void registerTileEntities() {
        register(TileEntityOxygenDistributor.class, "gc_air_distributor");
        register(TileEntityOxygenCollector.class, "gc_air_collector");
        register(TileEntityFluidPipe.class, "gc_oxygen_pipe");
        register(TileEntityAirLock.class, "gc_air_lock_frame");
        register(TileEntityRefinery.class, "gc_refinery");
        register(TileEntityNasaWorkbench.class, "gc_nasa_workbench");
        register(TileEntityCompactNasaWorkbench.class, "gc_nasa_workbench_compact");
        register(TileEntityDeconstructor.class, "gc_deconstructor");
        register(TileEntityOxygenCompressor.class, "gc_air_compressor");
        register(TileEntityFuelLoader.class, "gc_fuel_loader");
        register(TileEntityLandingPadSingle.class, "gc_landing_pad");
        register(TileEntityLandingPad.class, "gc_landing_pad_full");
        register(TileEntitySpaceStationBase.class, "gc_space_station");
        register(TileEntityMulti.class, "gc_dummy_block");
        register(TileEntityOxygenSealer.class, "gc_air_sealer");
        register(TileEntityOxygenDetector.class, "gc_oxygen_detector");
        register(TileEntityBuggyFueler.class, "gc_buggy_fueler");
        register(TileEntityBuggyFuelerSingle.class, "gc_buggy_fueler_single");
        register(TileEntityCargoLoader.class, "gc_cargo_loader");
        register(TileEntityCargoUnloader.class, "gc_cargo_unloader");
        register(TileEntityParaChest.class, "gc_parachest_tile");
        register(TileEntitySolar.class, "gc_solar_panel");
        register(TileEntityDish.class, "gc_radio_telescope");
        register(TileEntityCrafting.class, "gc_magnetic_crafting_table");
        register(TileEntityEnergyStorageModule.class, "gc_energy_storage_module");
        register(TileEntityCoalGenerator.class, "gc_coal_generator");
        register(TileEntityElectricFurnace.class, "gc_electric_furnace");
        register(TileEntityAluminumWire.class, "gc_aluminum_wire");
        register(TileEntityAluminumWireSwitch.class, "gc_switchable_aluminum_wire");
        register(TileEntityFallenMeteor.class, "gc_fallen_meteor");
        register(TileEntityIngotCompressor.class, "gc_ingot_compressor");
        register(TileEntityElectricIngotCompressor.class, "gc_electric_ingot_compressor");
        register(TileEntityCircuitFabricator.class, "gc_circuit_fabricator");
        register(TileEntityAirLockController.class, "gc_air_lock_controller");
        register(TileEntityOxygenStorageModule.class, "gc_oxygen_storage_module");
        register(TileEntityOxygenDecompressor.class, "gc_oxygen_decompressor");
        register(TileEntityThruster.class, "gc_space_station_thruster");
        register(TileEntityArclamp.class, "gc_arc_lamp");
        register(TileEntityScreen.class, "gc_view_screen");
        register(TileEntityPanelLight.class, "gc_panel_lighting");
        register(TileEntityTelemetry.class, "gc_telemetry_unit");
        register(TileEntityPainter.class, "gc_painter");
        register(TileEntityFluidTank.class, "gc_fluid_tank");
        register(TileEntityPlayerDetector.class, "gc_player_detector");
        register(TileEntityPlatform.class, "gc_platform");
        register(TileEntityEmergencyBox.class, "gc_emergency_post");
        register(TileEntityNull.class, "gc_null_tile");
        if (CompatibilityManager.isIc2Loaded()) {
            register(TileCableIC2Sealed.class, "gc_sealed_ic2_cable");
        }
    }

    private void register(Class<? extends TileEntity> tileEntityClass, String key) {
        GameRegistry.registerTileEntity(tileEntityClass, new ResourceLocation(Reference.MOD_ID, key));
    }

    private void registerCreatures() {
        GCEntityRegistry.registerGalacticraftCreature(EntityEvolvedSpider.class, "evolved_spider", 3419431, 11013646);
        GCEntityRegistry.registerGalacticraftCreature(EntityEvolvedZombie.class, "evolved_zombie", 44975, 7969893);
        GCEntityRegistry.registerGalacticraftCreature(EntityEvolvedCreeper.class, "evolved_creeper", 894731, 0);
        GCEntityRegistry.registerGalacticraftCreature(EntityEvolvedSkeleton.class, "evolved_skeleton", 12698049, 4802889);
        GCEntityRegistry.registerGalacticraftCreature(EntityEvolvedEnderman.class, "evolved_enderman", 1447446, 0);
        GCEntityRegistry.registerGalacticraftCreature(EntityEvolvedWitch.class, "evolved_witch", 3407872, 5349438);
    }

    private void registerOtherEntities() {
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityBuggy.class, "buggy", 150, 5, true);
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityFlag.class, "gcflag", 150, 5, true);
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityParachest.class, "para_chest", 150, 5, true);
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityLander.class, "lander", 150, 5, false);
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityCelestialFake.class, "celestial_screen", 150, 5, false);
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityHangingSchematic.class, "hanging_schematic", 150, 5, false);
    }

    private CelestialNode makeDummyNode(String name, float ringR, float ringG, float ringB, float phaseShift, float distUnscaled, float distScaled, float orbitTime) {
        ResourceLocation regName = new ResourceLocation(Reference.MOD_ID, name);
        CelestialNode existing = UniversalRegistry.getNode(regName);
        if (existing != null) {
            return existing;
        }
        CelestialNode node = new CelestialNode(regName)
                .setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/" + name + ".png"))
                .addTrait(new OrbitableTrait()
                        .setRingColorRGB(ringR, ringG, ringB)
                        .setPhaseShift(phaseShift)
                        .setRelativeDistance(distUnscaled, distScaled)
                        .setRelativeOrbitTime(orbitTime));
        UniversalRegistry.register(Galacticraft.nodeSun, node);
        GalaxyRegistry.register(node);
        return node;
    }

    @Mod.EventBusSubscriber(modid = Reference.MOD_ID)
    public static class RegistrationHandler {

        @SubscribeEvent
        public static void registerBlocks(RegistryEvent.Register<Block> event) {
            GCBlocks.registerBlocks(event.getRegistry());
            CompatibilityManager.registerMicroBlocks();
        }

        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            // First, the final steps of block registration
            IForgeRegistry<Block> blockRegistry = RegistryManager.ACTIVE.getRegistry(GameData.BLOCKS);
            GCBlocks.doOtherModsTorches(blockRegistry);
            BlockGrating.createForgeFluidVersions(blockRegistry);

            GCItems.registerItems(event.getRegistry());

            // RegisterSorted for blocks cannot be run until all the items have
            // been registered
            if (GCServerUtil.getEffectiveSide() == Side.CLIENT) {
                for (Item item : Galacticraft.itemListTrue) {
                    GCItems.registerSorted(item);
                    GCItems.registerSortedVehicle(item);
                }
                for (Block block : Galacticraft.blocksList) {
                    GCBlocks.registerSorted(block);
                }
            }

            GCBlocks.oreDictRegistrations();
            GCItems.oreDictRegistrations();
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
            RecipeManagerGC.addUniversalRecipes();
            RecipeManagerGC.setConfigurableRecipes();

            // PLANETS
            RecipeManagerMoon.addUniversalRecipes();
            RecipeManagerAsteroids.addUniversalRecipes();
            RecipeManagerMars.addUniversalRecipes();
            RecipeManagerVenus.addUniversalRecipes();
        }

        @SubscribeEvent
        public static void registerModels(ModelRegistryEvent event) {
            proxy.registerVariants();
            GalacticraftPlanets.getProxy().registerVariants();
        }

        @SubscribeEvent
        public static void registerBiomes(RegistryEvent.Register<Biome> event) {
            // First, final steps of item registration
            Galacticraft.handler.registerTorchTypes();

            for (BiomeGenBaseGC biome : Galacticraft.biomesList) {
                event.getRegistry().register(biome);
                if (!ConfigManagerCore.worldgen.disableBiomeTypeRegistrations) {
                    biome.registerTypes(biome);
                }
            }
        }

        @SubscribeEvent
        public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
            if (GCServerUtil.getEffectiveSide() == Side.CLIENT) {
                GCSounds.registerSounds(event.getRegistry());
            }
        }
    }
}
