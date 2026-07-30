package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.moon.event.EventHandlerClientMoon;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

public class MoonModuleClient implements IPlanetsModuleClient {
    public static void registerBlockRenderers() {
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 0, "ore_copper_moon");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 1, "ore_tin_moon");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 2, "moon_dirt_moon");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 3, "basic_block_moon");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 4, "moon_turf");
        ClientUtil.registerBlockJson(MoonBlocks.moonStoneStairs);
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
}