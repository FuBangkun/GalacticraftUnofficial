package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.AtmosphereTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.BiomeSpawnTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.OrbitableTrait;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.planets.moon.dimension.TeleportTypeMoon;
import micdoodle8.mods.galacticraft.planets.moon.dimension.WorldProviderMoon;
import micdoodle8.mods.galacticraft.core.entities.*;
import micdoodle8.mods.galacticraft.planets.moon.schematic.SchematicMoonBuggy;
import micdoodle8.mods.galacticraft.planets.moon.schematic.SchematicRocketT1;
import micdoodle8.mods.galacticraft.planets.moon.world.gen.BiomeMoon;
import micdoodle8.mods.galacticraft.planets.IPlanetsModule;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

public class MoonModule implements IPlanetsModule {
	public static CelestialNode moonMoon;
	public static CelestialNode planetMoon;

	@Override
	public void preInit(FMLPreInitializationEvent event) {
		CelestialNode nodeMoon = new CelestialNode(new ResourceLocation(Constants.MOD_ID_CORE, "moon"))
				.setUnlocalizedName("moon.moon")
				.addTrait(new OrbitableTrait()
						.setRelativeSize(0.2667F)
						.setRelativeDistance(13F, 13F)
						.setRelativeOrbitTime(1 / 0.01F))
				.addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeMoon.moonFlat));
		UniversalRegistry.register(GalacticraftCore.planetOverworld, nodeMoon);
		moonMoon = nodeMoon;
		planetMoon = nodeMoon;
		GalaxyRegistry.register(planetMoon);
	}

	@Override
	public void init(FMLInitializationEvent event) {
		SchematicRegistry.registerSchematicRecipe(new SchematicRocketT1());
		SchematicRegistry.registerSchematicRecipe(new SchematicMoonBuggy());

		CelestialNode nodeMoon = moonMoon;
		nodeMoon
				.setBodyIcon(new ResourceLocation(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/moon.png"))
				.addTrait(new LandableTrait(ConfigManagerMoon.dimensions.idDimensionMoon, WorldProviderMoon.class, 1)
						.addChecklistKeys("equip_oxygen_suit"))
				.addTrait(new AtmosphereTrait(false, false, false, 0.0F, 0.0F, 0.0F));
		BiomeSpawnTrait moonBiomeTrait = nodeMoon.getTrait(BiomeSpawnTrait.class);
		if (moonBiomeTrait != null) {
			moonBiomeTrait
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedZombie.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSpider.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSkeleton.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedCreeper.class, 8, 2, 3))
					.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedEnderman.class, 10, 1, 4));
		}
		nodeMoon.biomesToGenerate = new java.util.LinkedList<>(java.util.Collections.singletonList(BiomeMoon.moonFlat));

		GalacticraftRegistry.registerTeleportType(WorldProviderMoon.class, new TeleportTypeMoon());
		GalacticraftRegistry.registerRocketGui(WorldProviderMoon.class, new ResourceLocation(Constants.ASSET_PREFIX, "textures/gui/moon_rocket_gui.png"));
	}

	@Override
	public void postInit(FMLPostInitializationEvent event) {
		LandableTrait land = planetMoon.getTrait(LandableTrait.class);
		if (land != null) {
			String suffix = land.getDimensionSuffix();
			if (suffix == null || suffix.isEmpty()) {
				suffix = "_moon";
			}
			DimensionType type = GalacticraftRegistry.registerDimension(
					planetMoon.getTranslationKey(),
					suffix,
					land.getDimensionId(),
					land.getProviderClass(),
					land.shouldForceStaticLoad());
			if (type != null) {
				GalacticraftCore.logger.info("Moon DimensionType registered OK: id=%d typeName=%s",
						type.getId(), type.getName());
			} else {
				GalacticraftCore.logger.error("FAILED to register Moon DimensionType! id=%d may be already registered",
						land.getDimensionId());
			}
		}
	}

	@Override
	public void serverInit(FMLServerStartedEvent event) {

	}

	@Override
	public void serverStarting(FMLServerStartingEvent event) {

	}

	@Override
	public void getGuiIDs(List<Integer> idList) {

	}

	@Override
	public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
		return null;
	}
}
