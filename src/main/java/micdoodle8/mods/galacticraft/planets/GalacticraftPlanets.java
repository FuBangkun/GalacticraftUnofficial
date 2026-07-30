/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;
import micdoodle8.mods.galacticraft.planets.mars.MarsModule;
import micdoodle8.mods.galacticraft.planets.moon.MoonModule;
import micdoodle8.mods.galacticraft.planets.sol.SolModule;
import micdoodle8.mods.galacticraft.planets.venus.VenusModule;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Planets module handler. This is no longer a standalone {@code @Mod} - the
 * planets content is merged into the core Galacticraft mod and driven from
 * {@code Galacticraft}'s event handlers.
 */
public final class GalacticraftPlanets {
    public static final List<IPlanetsModule> commonModules = new ArrayList<>();
    public static final List<IPlanetsModuleClient> clientModules = new ArrayList<>();

    private static PlanetsProxy proxy;

    private GalacticraftPlanets() {
    }

    public static PlanetsProxy getProxy() {
        if (proxy == null) {
            proxy = FMLCommonHandler.instance().getSide() == Side.CLIENT ? new PlanetsProxyClient() : new PlanetsProxy();
        }
        return proxy;
    }

    public static void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData) {
        clientModules.forEach(module -> module.spawnParticle(particleID, position, motion, extraData));
    }

    public static void preInit(FMLPreInitializationEvent event) {
        commonModules.addAll(List.of(
                new MoonModule(),
                new MarsModule(),
                new AsteroidsModule(),
                new VenusModule(),
                new SolModule()
        ));

        getProxy().preInit(event);
    }

    public static void init(FMLInitializationEvent event) {
        getProxy().init(event);
    }

    public static void postInit(FMLPostInitializationEvent event) {
        getProxy().postInit(event);
    }

    public static void serverStarting(FMLServerStartingEvent event) {
        getProxy().serverStarting(event);
    }

    public static void serverInit(FMLServerStartedEvent event) {
        getProxy().serverInit(event);
    }
}