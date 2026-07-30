/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import com.google.common.collect.Lists;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.client.model.OBJLoaderGC;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModuleClient;
import micdoodle8.mods.galacticraft.planets.mars.MarsModuleClient;
import micdoodle8.mods.galacticraft.planets.moon.MoonModuleClient;
import micdoodle8.mods.galacticraft.planets.sol.SolModuleClient;
import micdoodle8.mods.galacticraft.planets.venus.VenusModuleClient;
import net.minecraft.item.Item;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.util.List;

public class PlanetsProxyClient extends PlanetsProxy {
    private final List<Item> itemsToRegisterJson = Lists.newArrayList();

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        OBJLoaderGC.instance.addDomain(Reference.MOD_ID);

        GalacticraftPlanets.clientModules.addAll(List.of(
                new MoonModuleClient(),
                new MarsModuleClient(),
                new AsteroidsModuleClient(),
                new VenusModuleClient(),
                new SolModuleClient()
        ));

        super.preInit(event);

        GalacticraftPlanets.clientModules.forEach(module -> module.preInit(event));
    }

    @Override
    public void registerVariants() {
        GalacticraftPlanets.clientModules.forEach(IPlanetsModuleClient::registerVariants);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

        GalacticraftPlanets.clientModules.forEach(module -> module.init(event));

        itemsToRegisterJson.forEach(ClientUtil::registerItemJson);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);

        GalacticraftPlanets.clientModules.forEach(module -> module.postInit(event));
    }

    @Override
    public void postRegisterItem(Item item) {
        if (!item.getHasSubtypes()) {
            itemsToRegisterJson.add(item);
        }
    }
}