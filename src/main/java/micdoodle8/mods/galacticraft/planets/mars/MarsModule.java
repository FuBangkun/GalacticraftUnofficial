/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.AtmosphereTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.BiomeSpawnTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.OrbitableTrait;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.*;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.*;
import micdoodle8.mods.galacticraft.planets.mars.dimension.TeleportTypeMars;
import micdoodle8.mods.galacticraft.planets.mars.dimension.WorldProviderMars;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityLandingBalloons;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityProjectileTNT;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.event.EventHandlerMars;
import micdoodle8.mods.galacticraft.planets.mars.inventory.*;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemSchematicTier2;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.recipe.RecipeManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.schematic.SchematicCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.schematic.SchematicTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.tile.*;
import micdoodle8.mods.galacticraft.planets.mars.world.gen.BiomeMars;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.LinkedList;
import java.util.List;

public class MarsModule implements IPlanetsModule {
    public static CelestialNode nodeMars;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        nodeMars = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "mars"))
                .addTrait(new OrbitableTrait()
                        .setRingColorRGB(0.67F, 0.1F, 0.1F)
                        .setPhaseShift(0.1667F)
                        .setRelativeSize(0.5319F)
                        .setRelativeDistance(1.25F, 1.25F)
                        .setRelativeOrbitTime(1.8811610076670317634173055859803F))
                .addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeMars.marsFlat));
        UniversalRegistry.register(Galacticraft.nodeSun, nodeMars);
        GalaxyRegistry.register(nodeMars);

        MinecraftForge.EVENT_BUS.register(new EventHandlerMars());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        registerMicroBlocks();
        SchematicRegistry.registerSchematicRecipe(new SchematicTier2Rocket());
        SchematicRegistry.registerSchematicRecipe(new SchematicCargoRocket());

        Galacticraft.packetPipeline.addDiscriminator(6, PacketSimpleMars.class);

        registerTileEntities();
        registerOtherEntities();

        nodeMars.setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/mars.png"))
                .addTrait(new LandableTrait(ConfigManagerMars.dimensions.dimensionIDMars, WorldProviderMars.class, 2)
                        .addChecklistKeys("equip_oxygen_suit", "thermal_padding"))
                .addTrait(new AtmosphereTrait(false, false, false, -1.0F, 0.3F, 0.1F)
                        .addGases(EnumAtmosphericGas.CO2, EnumAtmosphericGas.ARGON, EnumAtmosphericGas.NITROGEN));

        var marsBiomeTrait = nodeMars.getTrait(BiomeSpawnTrait.class);
        if (marsBiomeTrait != null) {
            marsBiomeTrait
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedZombie.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSpider.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSkeleton.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedCreeper.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedEnderman.class, 10, 1, 4));
        }
        nodeMars.biomesToGenerate = new LinkedList<>(List.of(BiomeMars.marsFlat));

        GalacticraftRegistry.registerTeleportType(WorldProviderMars.class, new TeleportTypeMars());
        GalacticraftRegistry.registerRocketGui(WorldProviderMars.class, new ResourceLocation(Reference.MOD_ID, "textures/gui/mars_rocket_gui.png"));
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        RecipeManagerMars.loadCompatibilityRecipes();

        var land = nodeMars.getTrait(LandableTrait.class);
        if (land != null) {
            var suffix = land.getDimensionSuffix();
            if (suffix == null || suffix.isBlank()) {
                suffix = "_mars";
            }
            var type = GalacticraftRegistry.registerDimension(
                    nodeMars.getTranslationKey(),
                    suffix,
                    land.getDimensionId(),
                    land.getProviderClass(),
                    land.shouldForceStaticLoad());
            if (type != null) {
                Galacticraft.LOGGER.info("Mars DimensionType registered OK: id=%d typeName=%s",
                        type.getId(), type.getName());
            } else {
                Galacticraft.LOGGER.error("FAILED to register Mars DimensionType! id=%d may be already registered",
                        land.getDimensionId());
            }
        }

        PlanetsDimensions.MARS = WorldUtil.getDimensionTypeById(ConfigManagerMars.dimensions.dimensionIDMars);
        if (PlanetsDimensions.MARS != null) {
            Galacticraft.LOGGER.info("PlanetsDimensions.MARS set OK: id=%d typeName=%s expectedProvider=%s",
                    PlanetsDimensions.MARS.getId(),
                    PlanetsDimensions.MARS.getName(),
                    WorldProviderMars.class.getName());
        } else {
            Galacticraft.LOGGER.error("FATAL: PlanetsDimensions.MARS is NULL! Mars dimension ID %d not registered correctly!",
                    ConfigManagerMars.dimensions.dimensionIDMars);
        }
        ItemSchematicTier2.registerSchematicItems();
    }

    private void registerMicroBlocks() {
        this.registerMicroBlock(MarsBlocks.marsBlock, 4, "tile.mars.marscobblestone");
        this.registerMicroBlock(MarsBlocks.marsBlock, 5, "tile.mars.marsgrass");
        this.registerMicroBlock(MarsBlocks.marsBlock, 6, "tile.mars.marsdirt");
        this.registerMicroBlock(MarsBlocks.marsBlock, 7, "tile.mars.marsdeco");
        this.registerMicroBlock(MarsBlocks.marsBlock, 8, "tile.mars.marsstone");
    }

    public void registerTileEntities() {
        register(TileEntityTerraformer.class, "gc_planet_terraformer");
        register(TileEntityCryogenicChamber.class, "gc_cryogenic_chamber");
        register(TileEntityGasLiquefier.class, "gc_gas_liquefier");
        register(TileEntityMethaneSynthesizer.class, "gc_methane_synthesizer");
        register(TileEntityElectrolyzer.class, "gc_water_electrolyzer");
        register(TileEntityLaunchController.class, "gc_launch_controller");
    }

    public void registerOtherEntities() {
        registerGalacticraftNonMobEntity(EntityTier2Rocket.class, "rocket_t2", 150, 1, false);
        registerGalacticraftNonMobEntity(EntityProjectileTNT.class, "projectile_tnt", 150, 1, true);
        registerGalacticraftNonMobEntity(EntityLandingBalloons.class, "landing_balloons", 150, 5, true);
        registerGalacticraftNonMobEntity(EntityCargoRocket.class, "rocket_cargo", 150, 1, false);
    }

    @Override
    public void getGuiIDs(List<Integer> idList) {
        idList.add(PlanetsGuiIds.MACHINE_MARS);
    }

    @Override
    public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (side == Side.SERVER && ID == PlanetsGuiIds.MACHINE_MARS) {
            var pos = new BlockPos(x, y, z);
            var tile = world.getTileEntity(pos);

            if (tile instanceof TileEntityTerraformer terraformer) {
                return new ContainerTerraformer(player.inventory, terraformer, player);
            } else if (tile instanceof TileEntityLaunchController launchController) {
                return new ContainerLaunchController(player.inventory, launchController, player);
            } else if (tile instanceof TileEntityElectrolyzer electrolyzer) {
                return new ContainerElectrolyzer(player.inventory, electrolyzer, player);
            } else if (tile instanceof TileEntityGasLiquefier gasLiquefier) {
                return new ContainerGasLiquefier(player.inventory, gasLiquefier, player);
            } else if (tile instanceof TileEntityMethaneSynthesizer methaneSynthesizer) {
                return new ContainerMethaneSynthesizer(player.inventory, methaneSynthesizer, player);
            }
        }

        return null;
    }

    @Override
    public IPlanetsBlocks getPlanetsBlocks() {
        return MarsBlocks.INSTANCE;
    }

    @Override
    public IPlanetsItems getPlanetsItems() {
        return MarsItems.INSTANCE;
    }
}