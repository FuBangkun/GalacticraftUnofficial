/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.AtmosphereTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.BiomeSpawnTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.OrbitableTrait;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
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
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

public class MarsModule implements IPlanetsModule {
	public static CelestialNode planetMars;

	@Override
	public void preInit(FMLPreInitializationEvent event) {
		CelestialNode nodeMars = new CelestialNode(new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "mars"))
				.setUnlocalizedName("planet.mars")
				.addTrait(new OrbitableTrait()
						.setRingColorRGB(0.67F, 0.1F, 0.1F)
						.setPhaseShift(0.1667F)
						.setRelativeSize(0.5319F)
						.setRelativeDistance(1.25F, 1.25F)
						.setRelativeOrbitTime(1.8811610076670317634173055859803F))
				.addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeMars.marsFlat));
		UniversalRegistry.register(GalacticraftCore.solarSystemSol, nodeMars);
		planetMars = nodeMars;
		GalaxyRegistry.register(planetMars);

		MinecraftForge.EVENT_BUS.register(new EventHandlerMars());
	}

	@Override
	public void init(FMLInitializationEvent event) {
		registerMicroBlocks();
		SchematicRegistry.registerSchematicRecipe(new SchematicTier2Rocket());
		SchematicRegistry.registerSchematicRecipe(new SchematicCargoRocket());

		GalacticraftCore.packetPipeline.addDiscriminator(6, PacketSimpleMars.class);

		registerTileEntities();
		registerCreatures();
		registerOtherEntities();

		CelestialNode nodeMars = planetMars;
		nodeMars
				.setBodyIcon(new ResourceLocation(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/mars.png"))
				.addTrait(new LandableTrait(ConfigManagerMars.dimensions.dimensionIDMars, WorldProviderMars.class, 2)
						.addChecklistKeys("equip_oxygen_suit", "thermal_padding"))
				.addTrait(new AtmosphereTrait(false, false, false, -1.0F, 0.3F, 0.1F)
						.addGases(EnumAtmosphericGas.CO2, EnumAtmosphericGas.ARGON, EnumAtmosphericGas.NITROGEN));
		BiomeSpawnTrait marsBiomeTrait = nodeMars.getTrait(BiomeSpawnTrait.class);
		if (marsBiomeTrait != null) {
			marsBiomeTrait
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedZombie.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSpider.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSkeleton.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedCreeper.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedEnderman.class, 10, 1, 4));
		}
		nodeMars.biomesToGenerate = new java.util.LinkedList<>(java.util.Collections.singletonList(BiomeMars.marsFlat));

		GalacticraftRegistry.registerTeleportType(WorldProviderMars.class, new TeleportTypeMars());
		GalacticraftRegistry.registerRocketGui(WorldProviderMars.class, new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/mars_rocket_gui.png"));
	}

	@Override
	public void postInit(FMLPostInitializationEvent event) {
		RecipeManagerMars.loadCompatibilityRecipes();

		LandableTrait land = planetMars.getTrait(LandableTrait.class);
		if (land != null) {
			String suffix = land.getDimensionSuffix();
			if (suffix == null || suffix.isEmpty()) {
				suffix = "_mars";
			}
			DimensionType type = GalacticraftRegistry.registerDimension(
					planetMars.getTranslationKey(),
					suffix,
					land.getDimensionId(),
					land.getProviderClass(),
					land.shouldForceStaticLoad());
			if (type != null) {
				GalacticraftPlanets.logger.info("Mars DimensionType registered OK: id=%d typeName=%s",
						type.getId(), type.getName());
			} else {
				GalacticraftPlanets.logger.error("FAILED to register Mars DimensionType! id=%d may be already registered",
						land.getDimensionId());
			}
		}

		GCPlanetDimensions.MARS = WorldUtil.getDimensionTypeById(ConfigManagerMars.dimensions.dimensionIDMars);
		if (GCPlanetDimensions.MARS != null) {
			GalacticraftPlanets.logger.info("GCPlanetDimensions.MARS set OK: id=%d typeName=%s expectedProvider=%s",
					GCPlanetDimensions.MARS.getId(),
					GCPlanetDimensions.MARS.getName(),
					WorldProviderMars.class.getName());
		} else {
			GalacticraftPlanets.logger.error("FATAL: GCPlanetDimensions.MARS is NULL! Mars dimension ID %d not registered correctly!",
					ConfigManagerMars.dimensions.dimensionIDMars);
		}
		ItemSchematicTier2.registerSchematicItems();
	}

	@Override
	public void serverStarting(FMLServerStartingEvent event) {
	}

	@Override
	public void serverInit(FMLServerStartedEvent event) {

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

	public void registerCreatures() {
	}

	public void registerOtherEntities() {
		registerGalacticraftNonMobEntity(EntityTier2Rocket.class, "rocket_t2", 150, 1, false);
		registerGalacticraftNonMobEntity(EntityProjectileTNT.class, "projectile_tnt", 150, 1, true);
		registerGalacticraftNonMobEntity(EntityLandingBalloons.class, "landing_balloons", 150, 5, true);
		registerGalacticraftNonMobEntity(EntityCargoRocket.class, "rocket_cargo", 150, 1, false);
	}

	@Override
	public void getGuiIDs(List<Integer> idList) {
		idList.add(GuiIdsPlanets.MACHINE_MARS);
	}

	@Override
	public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
		if (side == Side.SERVER) {
			BlockPos pos = new BlockPos(x, y, z);
			TileEntity tile = world.getTileEntity(pos);

			if (ID == GuiIdsPlanets.MACHINE_MARS) {
				if (tile instanceof TileEntityTerraformer) {
					return new ContainerTerraformer(player.inventory, (TileEntityTerraformer) tile, player);
				}
				if (tile instanceof TileEntityLaunchController) {
					return new ContainerLaunchController(player.inventory, (TileEntityLaunchController) tile, player);
				} else if (tile instanceof TileEntityElectrolyzer) {
					return new ContainerElectrolyzer(player.inventory, (TileEntityElectrolyzer) tile, player);
				} else if (tile instanceof TileEntityGasLiquefier) {
					return new ContainerGasLiquefier(player.inventory, (TileEntityGasLiquefier) tile, player);
				} else if (tile instanceof TileEntityMethaneSynthesizer) {
					return new ContainerMethaneSynthesizer(player.inventory, (TileEntityMethaneSynthesizer) tile, player);
				}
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
