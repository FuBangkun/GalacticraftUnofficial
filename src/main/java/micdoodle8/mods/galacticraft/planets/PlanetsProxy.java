package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.core.util.GCServerUtil;
import micdoodle8.mods.galacticraft.core.util.GCNetworkUtil;
import micdoodle8.mods.galacticraft.planets.venus.tick.VenusTickHandlerServer;
import micdoodle8.mods.galacticraft.planets.venus.tile.SolarModuleNetwork;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;

public class PlanetsProxy implements IGuiHandler {
    public void preInit(FMLPreInitializationEvent event) {
        for (var module : GalacticraftPlanets.commonModules) {
            var fluids = module.getPlanetsFluids();
            if (fluids != null) {
                fluids.registerFluids();
            }

            var blocks = module.getPlanetsBlocks();
            if (blocks != null) {
                blocks.initBlocks();
                blocks.registerBlocks();
                blocks.setHarvestLevels();
            }

            var items = module.getPlanetsItems();
            if (items != null) {
                items.initItems();
                items.registerItems();
                items.registerHarvestLevels();
            }
        }

        GalacticraftPlanets.commonModules.forEach(module -> module.preInit(event));
    }

    public void registerVariants() {
    }

    public void init(FMLInitializationEvent event) {
        for (var module : GalacticraftPlanets.commonModules) {
            module.init(event);

            var blocks = module.getPlanetsBlocks();
            if (blocks != null) {
                blocks.oreDictRegistration();
            }

            var items = module.getPlanetsItems();
            if (items != null) {
                items.oreDictRegistrations();
            }
        }
    }

    public void postInit(FMLPostInitializationEvent event) {
        GalacticraftPlanets.commonModules.forEach(module -> module.postInit(event));
    }

    public void serverStarting(FMLServerStartingEvent event) {
        GalacticraftPlanets.commonModules.forEach(module -> module.serverStarting(event));
    }

    public void serverInit(FMLServerStartedEvent event) {
        GalacticraftPlanets.commonModules.forEach(module -> module.serverInit(event));
    }

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        var guiIDs = new ArrayList<Integer>();
        for (var module : GalacticraftPlanets.commonModules) {
            guiIDs.clear();
            module.getGuiIDs(guiIDs);
            if (guiIDs.contains(ID)) {
                return module.getGuiElement(Side.SERVER, ID, player, world, x, y, z);
            }
        }

        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        var guiIDs = new ArrayList<Integer>();
        for (var module : GalacticraftPlanets.clientModules) {
            guiIDs.clear();
            module.getGuiIDs(guiIDs);
            if (guiIDs.contains(ID)) {
                return module.getGuiElement(Side.CLIENT, ID, player, world, x, y, z);
            }
        }

        return null;
    }

    public void postRegisterItem(Item item) {
    }

    public void unregisterNetwork(SolarModuleNetwork solarNetwork) {
        if (GCServerUtil.getEffectiveSide().isServer()) {
            VenusTickHandlerServer.removeSolarNetwork(solarNetwork);
        }
    }

    public void registerNetwork(SolarModuleNetwork solarNetwork) {
        if (GCServerUtil.getEffectiveSide().isServer()) {
            VenusTickHandlerServer.addSolarNetwork(solarNetwork);
        }
    }
}