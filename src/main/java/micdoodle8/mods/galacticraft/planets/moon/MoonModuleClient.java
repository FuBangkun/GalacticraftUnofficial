package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.moon.event.EventHandlerClientMoon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

public class MoonModuleClient implements IPlanetsModuleClient {
	public static void registerBlockRenderers() {
		ClientUtil.registerBlockJson(GalacticraftPlanets.TEXTURE_PREFIX, MoonBlocks.blockMoon, 0, "ore_copper_moon");
		ClientUtil.registerBlockJson(GalacticraftPlanets.TEXTURE_PREFIX, MoonBlocks.blockMoon, 1, "ore_tin_moon");
		ClientUtil.registerBlockJson(GalacticraftPlanets.TEXTURE_PREFIX, MoonBlocks.blockMoon, 2, "moon_dirt_moon");
		ClientUtil.registerBlockJson(GalacticraftPlanets.TEXTURE_PREFIX, MoonBlocks.blockMoon, 3, "basic_block_moon");
		ClientUtil.registerBlockJson(GalacticraftPlanets.TEXTURE_PREFIX, MoonBlocks.blockMoon, 4, "moon_turf");
		ClientUtil.registerBlockJson(GalacticraftPlanets.TEXTURE_PREFIX, MoonBlocks.moonStoneStairs);
	}

	@Override
	public void preInit(FMLPreInitializationEvent event) {

	}

	@Override
	public void registerVariants() {
		addPlanetVariants("basic_block_moon", "ore_copper_moon", "ore_tin_moon", "moon_dirt_moon", "basic_block_moon", "moon_turf");
	}

	@Override
	public void init(FMLInitializationEvent event) {
		MinecraftForge.EVENT_BUS.register(new EventHandlerClientMoon());
		registerBlockRenderers();
	}

	@Override
	public void postInit(FMLPostInitializationEvent event) {

	}

	@Override
	public void getGuiIDs(List<Integer> idList) {

	}

	@Override
	public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
		return null;
	}

	@Override
	public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData) {

	}
}
