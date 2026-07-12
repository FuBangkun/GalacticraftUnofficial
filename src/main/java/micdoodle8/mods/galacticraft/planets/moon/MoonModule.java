package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.world.AtmosphereInfo;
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
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

public class MoonModule implements IPlanetsModule {
	public static Moon moonMoon;

	@Override
	public void preInit(FMLPreInitializationEvent event) {
		moonMoon = (Moon) new Moon("moon").setParentPlanet(GalacticraftCore.planetOverworld).setRelativeSize(0.2667F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(13F, 13F)).setRelativeOrbitTime(1 / 0.01F);

		moonMoon.setBiomeInfo(BiomeMoon.moonFlat);
	}

	@Override
	public void init(FMLInitializationEvent event) {
		SchematicRegistry.registerSchematicRecipe(new SchematicRocketT1());
		SchematicRegistry.registerSchematicRecipe(new SchematicMoonBuggy());

		moonMoon.setDimensionInfo(ConfigManagerMoon.dimensions.idDimensionMoon, WorldProviderMoon.class).setTierRequired(1);
		moonMoon.setBodyIcon(new ResourceLocation(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/moon.png"));
		moonMoon.setAtmosphere(new AtmosphereInfo(false, false, false, 0.0F, 0.0F, 0.0F));
		moonMoon.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedZombie.class, 8, 2, 3));
		moonMoon.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSpider.class, 8, 2, 3));
		moonMoon.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSkeleton.class, 8, 2, 3));
		moonMoon.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedCreeper.class, 8, 2, 3));
		moonMoon.addMobInfo(new Biome.SpawnListEntry(EntityEvolvedEnderman.class, 10, 1, 4));
		moonMoon.addChecklistKeys("equip_oxygen_suit");

		GalaxyRegistry.register(moonMoon);
		GalacticraftRegistry.registerTeleportType(WorldProviderMoon.class, new TeleportTypeMoon());
		GalacticraftRegistry.registerRocketGui(WorldProviderMoon.class, new ResourceLocation(Constants.ASSET_PREFIX, "textures/gui/moon_rocket_gui.png"));
	}

	@Override
	public void postInit(FMLPostInitializationEvent event) {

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
