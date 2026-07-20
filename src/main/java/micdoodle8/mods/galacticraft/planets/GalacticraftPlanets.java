/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.GalacticLog;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;
import micdoodle8.mods.galacticraft.planets.mars.MarsModule;
import micdoodle8.mods.galacticraft.planets.moon.MoonModule;
import micdoodle8.mods.galacticraft.planets.sol.SolModule;
import micdoodle8.mods.galacticraft.planets.venus.VenusModule;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Planets module handler. This is no longer a standalone {@code @Mod} - the
 * planets content is merged into the core Galacticraft mod and driven from
 * {@code Galacticraft}'s event handlers.
 */
public class GalacticraftPlanets {
	public static final String NAME = "Galacticraft Planets";
	public static final String ASSET_PREFIX = "galacticraft";
	public static final String TEXTURE_PREFIX = ASSET_PREFIX + ":";
	public static List<IPlanetsModule> commonModules = new ArrayList<>();
	public static List<IPlanetsModuleClient> clientModules = new ArrayList<>();
	private static PlanetsProxy proxy;
	public static GalacticLog logger;

	/**
	 * Lazily initialise the sided proxy and logger. This replaces the old
	 * {@code @SidedProxy}/{@code @Instance} injection now that planets is no
	 * longer a {@code @Mod}.
	 */
	private static PlanetsProxy createProxy() {
		if (proxy == null) {
			logger = new GalacticLog(Galacticraft.instance);
			proxy = FMLCommonHandler.instance().getSide() == Side.CLIENT ? new PlanetsProxyClient() : new PlanetsProxy();
		}
		return proxy;
	}

	/**
	 * Public accessor for the planets proxy, lazily initialising it on first
	 * access. Core code calls this for GUI handling and model registration.
	 */
	public static PlanetsProxy getProxy() {
		return proxy == null ? createProxy() : proxy;
	}

	public static void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData) {
		for (IPlanetsModuleClient module : GalacticraftPlanets.clientModules) {
			module.spawnParticle(particleID, position, motion, extraData);
		}
	}

	public static void preInit(FMLPreInitializationEvent event) {
		commonModules.add(new MoonModule());
		commonModules.add(new MarsModule());
		commonModules.add(new AsteroidsModule());
		commonModules.add(new VenusModule());
		commonModules.add(new SolModule());
		createProxy().preInit(event);
	}

	public static void init(FMLInitializationEvent event) {
		createProxy().init(event);
	}

	public static void postInit(FMLPostInitializationEvent event) {
		createProxy().postInit(event);
	}

	public static void serverStarting(FMLServerStartingEvent event) {
		createProxy().serverStarting(event);
	}

	public static void serverInit(FMLServerStartedEvent event) {
		createProxy().serverInit(event);
	}
}
