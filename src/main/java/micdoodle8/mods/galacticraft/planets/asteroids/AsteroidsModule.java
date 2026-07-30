/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.*;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.command.CommandGCAstroMiner;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.*;
import micdoodle8.mods.galacticraft.planets.asteroids.dimension.TeleportTypeAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.dimension.WorldProviderAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.*;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.player.AsteroidsPlayerHandler;
import micdoodle8.mods.galacticraft.planets.asteroids.event.EventHandlerAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerAstroMinerDock;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.network.PacketSimpleAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.recipe.CanisterRecipes;
import micdoodle8.mods.galacticraft.planets.asteroids.recipe.RecipeManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.schematic.SchematicAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.schematic.SchematicTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.tick.AsteroidsTickHandlerServer;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.*;
import micdoodle8.mods.galacticraft.planets.asteroids.world.gen.BiomeAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.world.gen.ChunkProviderAsteroids;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.RecipeSorter;

import java.util.LinkedList;
import java.util.List;

public class AsteroidsModule implements IPlanetsModule {
    public static CelestialNode nodeAsteroids;
    public static AsteroidsPlayerHandler playerHandler;
    public static Fluid fluidMethaneGas;
    public static Fluid fluidOxygenGas;
    public static Fluid fluidNitrogenGas;
    public static Fluid fluidLiquidMethane;
    public static Fluid fluidLiquidOxygen;
    public static Fluid fluidLiquidNitrogen;
    public static Fluid fluidLiquidArgon;
    public static Fluid fluidAtmosphericGases;

    private Fluid registerFluid(String fluidName, int density, int viscosity, int temperature, boolean gaseous) {
        var returnFluid = FluidRegistry.getFluid(fluidName);
        if (returnFluid == null) {
            var texture = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/" + fluidName);
            FluidRegistry.registerFluid(new Fluid(fluidName, texture, texture).setDensity(density).setViscosity(viscosity).setTemperature(temperature).setGaseous(gaseous));
            returnFluid = FluidRegistry.getFluid(fluidName);
        }
        return returnFluid;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        nodeAsteroids = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "asteroids"))
                .addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeAsteroids.asteroid));
        UniversalRegistry.register(Galacticraft.nodeSun, nodeAsteroids);
        GalaxyRegistry.register(nodeAsteroids);

        playerHandler = new AsteroidsPlayerHandler();
        MinecraftForge.EVENT_BUS.register(playerHandler);
        MinecraftForge.EVENT_BUS.register(new EventHandlerAsteroids());
        RecipeSorter.register("galacticraft:canisterRecipe", CanisterRecipes.class, RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");

        registerFluid("methane", 1, 11, 295, true);
        registerFluid("atmosphericgases", 1, 13, 295, true);
        registerFluid("liquidmethane", 450, 120, 109, false);
        registerFluid("liquidoxygen", 1141, 140, 90, false);
        registerFluid("liquidnitrogen", 808, 130, 90, false);
        registerFluid("nitrogen", 1, 12, 295, true);
        registerFluid("carbondioxide", 2, 20, 295, true);
        registerFluid("argon", 1, 4, 295, true);
        registerFluid("liquidargon", 900, 100, 87, false);
        registerFluid("helium", 1, 1, 295, true);

        fluidMethaneGas = FluidRegistry.getFluid("methane");
        fluidAtmosphericGases = FluidRegistry.getFluid("atmosphericgases");
        fluidLiquidMethane = FluidRegistry.getFluid("liquidmethane");
        fluidLiquidOxygen = FluidRegistry.getFluid("liquidoxygen");
        fluidOxygenGas = FluidRegistry.getFluid("oxygen");
        fluidLiquidNitrogen = FluidRegistry.getFluid("liquidnitrogen");
        fluidLiquidArgon = FluidRegistry.getFluid("liquidargon");
        fluidNitrogenGas = FluidRegistry.getFluid("nitrogen");

        ((BiomeAsteroids) BiomeAsteroids.asteroid).resetMonsterListByMode(ConfigManagerCore.challengeMobDropsAndSpawning);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        Galacticraft.galacticraftItemsTab.setItemForTab(new ItemStack(AsteroidsItems.astroMiner));

        registerMicroBlocks();
        SchematicRegistry.registerSchematicRecipe(new SchematicTier3Rocket());
        SchematicRegistry.registerSchematicRecipe(new SchematicAstroMiner());

        Galacticraft.packetPipeline.addDiscriminator(7, PacketSimpleAsteroids.class);

        MinecraftForge.EVENT_BUS.register(new AsteroidsTickHandlerServer());

        registerEntities();
        RecipeManagerAsteroids.loadCompatibilityRecipes();

        nodeAsteroids
                .setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/asteroid.png"))
                .addTrait(new OrbitableTrait()
                        .setRelativeDistance(1.375F, 1.375F)
                        .setRelativeOrbitTime(45.0F)
                        .setPhaseShift((float) (Math.random() * (2 * Math.PI))))
                .addTrait(new LandableTrait(ConfigManagerAsteroids.dimensions.dimensionIDAsteroids, WorldProviderAsteroids.class, 3)
                        .addChecklistKeys("equip_oxygen_suit", "craft_grapple_hook", "thermal_padding"))
                .addTrait(new AtmosphereTrait(false, false, false, -1.5F, 0.05F, 0.0F))
                .addTrait(new HazardTrait(HazardTrait.HazardType.EXTREME_COLD, HazardTrait.HazardType.VACUUM));

        nodeAsteroids.biomesToGenerate = new LinkedList<>(List.of(BiomeAsteroids.asteroid));

        GalacticraftRegistry.registerTeleportType(WorldProviderAsteroids.class, new TeleportTypeAsteroids());

        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_HELMET, EnumExtendedInventorySlot.THERMAL_HELMET, new ItemStack(AsteroidsItems.thermalPadding, 1, 0));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_CHESTPLATE, EnumExtendedInventorySlot.THERMAL_CHESTPLATE, new ItemStack(AsteroidsItems.thermalPadding, 1, 1));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_LEGGINGS, EnumExtendedInventorySlot.THERMAL_LEGGINGS, new ItemStack(AsteroidsItems.thermalPadding, 1, 2));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_BOOTS, EnumExtendedInventorySlot.THERMAL_BOOTS, new ItemStack(AsteroidsItems.thermalPadding, 1, 3));
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        var land = nodeAsteroids.getTrait(LandableTrait.class);
        if (land != null) {
            var suffix = land.getDimensionSuffix();
            if (suffix == null || suffix.isBlank()) {
                suffix = "_asteroids";
            }
            var type = GalacticraftRegistry.registerDimension(
                    nodeAsteroids.getTranslationKey(),
                    suffix,
                    land.getDimensionId(),
                    land.getProviderClass(),
                    land.shouldForceStaticLoad());
            if (type != null) {
                Galacticraft.LOGGER.info("Asteroids DimensionType registered OK: id=%d typeName=%s",
                        type.getId(), type.getName());
            } else {
                Galacticraft.LOGGER.error("FAILED to register Asteroids DimensionType! id=%d may be already registered",
                        land.getDimensionId());
            }
        }

        PlanetsDimensions.ASTEROIDS = WorldUtil.getDimensionTypeById(ConfigManagerAsteroids.dimensions.dimensionIDAsteroids);
        if (PlanetsDimensions.ASTEROIDS != null) {
            Galacticraft.LOGGER.info("PlanetsDimensions.ASTEROIDS set OK: id=%d typeName=%s expectedProvider=%s",
                    PlanetsDimensions.ASTEROIDS.getId(),
                    PlanetsDimensions.ASTEROIDS.getName(),
                    WorldProviderAsteroids.class.getName());
        } else {
            Galacticraft.LOGGER.error("FATAL: PlanetsDimensions.ASTEROIDS is NULL! Asteroids dimension ID %d not registered correctly!",
                    ConfigManagerAsteroids.dimensions.dimensionIDAsteroids);
        }
    }

    @Override
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandGCAstroMiner());
        ChunkProviderAsteroids.reset();
    }

    @Override
    public void serverInit(FMLServerStartedEvent event) {
        AsteroidsTickHandlerServer.restart();
    }

    @Override
    public void getGuiIDs(List<Integer> idList) {
        idList.add(PlanetsGuiIds.MACHINE_ASTEROIDS);
    }

    @Override
    public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (side == Side.SERVER && ID == PlanetsGuiIds.MACHINE_ASTEROIDS) {
            var tile = world.getTileEntity(new BlockPos(x, y, z));

            if (tile instanceof TileEntityShortRangeTelepad telepad) {
                return new ContainerShortRangeTelepad(player.inventory, telepad, player);
            } else if (tile instanceof TileEntityMinerBase minerBase) {
                return new ContainerAstroMinerDock(player.inventory, minerBase);
            }
        }

        return null;
    }

    private void registerEntities() {
        registerNonMobEntities();
        registerTileEntities();
    }

    private void registerNonMobEntities() {
        registerGalacticraftNonMobEntity(EntitySmallAsteroid.class, "small_asteroid", 150, 3, true);
        registerGalacticraftNonMobEntity(EntityGrapple.class, "grapple_hook", 150, 1, true);
        registerGalacticraftNonMobEntity(EntityTier3Rocket.class, "rocket_t3", 150, 1, false);
        registerGalacticraftNonMobEntity(EntityEntryPod.class, "entry_pod", 150, 1, true);
        registerGalacticraftNonMobEntity(EntityAstroMiner.class, "astro_miner", 80, 1, true);
    }

    private void registerMicroBlocks() {
        registerMicroBlock(AsteroidBlocks.blockBasic, 0, "tile.asteroids_block.asteroid_rock_0");
        registerMicroBlock(AsteroidBlocks.blockBasic, 1, "tile.asteroids_block.asteroid_rock_1");
        registerMicroBlock(AsteroidBlocks.blockBasic, 2, "tile.asteroids_block.asteroid_rock_2");
        registerMicroBlock(AsteroidBlocks.blockDenseIce, 0, "tile.dense_ice");
    }

    private void registerTileEntities() {
        register(TileEntityBeamReflector.class, "gc_beam_reflector");
        register(TileEntityBeamReceiver.class, "gc_beam_receiver");
        register(TileEntityShortRangeTelepad.class, "gc_short_range_telepad");
        register(TileEntityTelepadFake.class, "gc_fake_short_range_telepad");
        register(TileEntityMinerBaseSingle.class, "gc_astro_miner_base_builder");
        register(TileEntityMinerBase.class, "gc_astro_miner_base");
    }

    @Override
    public IPlanetsBlocks getPlanetsBlocks() {
        return AsteroidBlocks.INSTANCE;
    }

    @Override
    public IPlanetsItems getPlanetsItems() {
        return AsteroidsItems.INSTANCE;
    }
}