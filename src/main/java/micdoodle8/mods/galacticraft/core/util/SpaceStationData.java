package micdoodle8.mods.galacticraft.core.util;

import com.google.common.collect.Maps;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.recipe.SpaceStationRecipe;
import micdoodle8.mods.galacticraft.api.world.SpaceStationType;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import java.util.*;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

/**
 * Space-station lifecycle + serialization helpers extracted from the monolithic
 * {@code WorldUtil}; see the decoupling plan.
 */
public class SpaceStationData {

    public static SpaceStationWorldData bindSpaceStationToNewDimension(World world, EntityPlayerMP player, int homePlanetID) {
        int dynamicProviderID = -1;
        int staticProviderID = -1;
        for (CelestialNode spaceStation : GalaxyRegistry.getSpaceStations()) {
            CelestialNode parent = spaceStation.getParent();
            if (parent != null && parent.getDimensionID() == homePlanetID) {
                LandableTrait land = spaceStation.getTrait(LandableTrait.class);
                if (land != null) {
                    dynamicProviderID = land.getDimensionId();
                    staticProviderID = land.getDimensionIdStatic();
                }
            }
        }
        if (dynamicProviderID == -1 || staticProviderID == -1) {
            throw new RuntimeException("Space station being bound on bad provider IDs!");
        }
        int newID = DimensionManager.getNextFreeDimId();
        SpaceStationWorldData data = createSpaceStation(world, newID, homePlanetID, dynamicProviderID, staticProviderID, player);
        DimensionRegistry.getDimNames().put(newID, "Space Station " + newID);
        GCPlayerStats stats = GCPlayerStats.get(player);
        stats.getSpaceStationDimensionData().put(homePlanetID, newID);
        Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_CLIENT_ID, GCDimensionUtil.getDimensionID(player.world), new Object[]
                {spaceStationDataToString(stats.getSpaceStationDimensionData())}), player);
        return data;
    }

    public static SpaceStationWorldData createSpaceStation(World world, int dimID, int homePlanetID, int dynamicProviderID, int staticProviderID, EntityPlayerMP player) {
        if (!DimensionManager.isDimensionRegistered(dimID)) {
            if (ConfigManagerCore.dimensions.keepLoadedNewSpaceStations) {
                ConfigManagerCore.setLoaded(dimID);
            }

            int id = Arrays.binarySearch(ConfigManagerCore.dimensions.staticLoadDimensions, dimID);

            if (id >= 0) {
                DimensionManager.registerDimension(dimID, DimensionLookup.getDimensionTypeById(staticProviderID));
                DimensionRegistry.getRegisteredSpaceStations().put(dimID, staticProviderID);
            } else {
                DimensionManager.registerDimension(dimID, DimensionLookup.getDimensionTypeById(dynamicProviderID));
                DimensionRegistry.getRegisteredSpaceStations().put(dimID, dynamicProviderID);
            }
        } else {
            Galacticraft.LOGGER.error("Dimension already registered to another mod: unable to register space station dimension {}", dimID);
        }

        for (WorldServer server : world.getMinecraftServer().worlds) {
            Galacticraft.packetPipeline.sendToDimension(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_LIST, GCDimensionUtil.getDimensionID(server), getSpaceStationList()),
                    GCDimensionUtil.getDimensionID(server));
        }
        return SpaceStationWorldData.getStationData(world, dimID, homePlanetID, dynamicProviderID, staticProviderID, player);
    }

    public static SpaceStationRecipe getSpaceStationRecipe(int planetID) {
        for (SpaceStationType type : GalacticraftRegistry.getSpaceStationData()) {
            if (type.getWorldToOrbitID() == planetID) {
                return type.getRecipeForSpaceStation();
            }
        }

        return null;
    }

    /**
     * This must return planets in the same order their provider IDs were
     * registered in GalacticraftRegistry by Galacticraft.
     */
    public static List<Object> getPlanetList() {
        List<Object> objList = new ArrayList<>();
        objList.add(getPlanetListInts());
        return objList;
    }

    public static Integer[] getPlanetListInts() {
        Integer[] iArray = new Integer[DimensionRegistry.getRegisteredPlanets().size()];

        for (int i = 0; i < iArray.length; i++) {
            iArray[i] = DimensionRegistry.getRegisteredPlanets().get(i);
        }

        return iArray;
    }

    /**
     * What's important here is that Galacticraft and the server both register
     * the same reachable Galacticraft planets (and their provider types) in the
     * same order. See DimensionRegistry.registerPlanet().
     * <p>
     * Even if there are dimension conflicts or other problems, the planets must
     * be registered in the same order on both client and server. This should
     * happen automatically if Galacticraft versions match, and if planets
     * modules match (including Galacticraft-Planets and any other sub-mods).
     * <p>
     * It is NOT a good idea for sub-mods to make the registration order of
     * planets variable or dependent on configs.
     */
    public static void decodePlanetsListClient(List<Object> data) {
        try {
            if (ConfigManagerCore.general.enableDebug) {
                Galacticraft.LOGGER.info("GC connecting to server: received planets dimension ID list.");
            }
            if (DimensionRegistry.getRegisteredPlanets() != null) {
                for (Integer registeredID : DimensionRegistry.getRegisteredPlanets()) {
                    if (DimensionManager.isDimensionRegistered(registeredID)) {
                        DimensionManager.unregisterDimension(registeredID);
                    }
                }
            }
            DimensionRegistry.setRegisteredPlanets(new ArrayList<>());

            StringBuilder ids = new StringBuilder();
            if (!data.isEmpty()) {
                // Start the provider index at offset 2 to skip the two
                // Overworld Orbit dimensions
                // (this will be iterating through
                // GalacticraftRegistry.worldProviderIDs)
                int providerIndex = GalaxyRegistry.getSpaceStations().size() * 2;
                if (data.getFirst() instanceof Integer) {
                    for (Object o : data) {
                        DimensionRegistry.registerPlanetClient((Integer) o, providerIndex);
                        providerIndex++;
                        ids.append(((Integer) o).toString()).append(" ");
                    }
                } else if (data.getFirst() instanceof Integer[]) {
                    for (Integer o : (Integer[]) data.getFirst()) {
                        DimensionRegistry.registerPlanetClient(o, providerIndex);
                        providerIndex++;
                        ids.append(o.toString()).append(" ");
                    }
                }
            }
            if (ConfigManagerCore.general.enableDebug) {
                Galacticraft.LOGGER.debug("GC clientside planet dimensions registered: {}", ids);
                WorldProvider dimMoon = DimensionRegistry.getProviderForNameClient("moon.moon");
                if (dimMoon != null) {
                    Galacticraft.LOGGER.debug("Crosscheck: Moon is {}", GCDimensionUtil.getDimensionID(dimMoon));
                }
                WorldProvider dimMars = DimensionRegistry.getProviderForNameClient("planet.mars");
                if (dimMars != null) {
                    Galacticraft.LOGGER.debug("Crosscheck: Mars is {}", GCDimensionUtil.getDimensionID(dimMars));
                }
                WorldProvider dimAst = DimensionRegistry.getProviderForNameClient("planet.asteroids");
                if (dimAst != null) {
                    Galacticraft.LOGGER.debug("Crosscheck: Asteroids is {}", GCDimensionUtil.getDimensionID(dimAst));
                }
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Object> getSpaceStationList() {
        List<Object> objList = new ArrayList<>();
        objList.add(getSpaceStationListInts());
        return objList;
    }

    public static Integer[] getSpaceStationListInts() {
        Integer[] iArray = new Integer[DimensionRegistry.getRegisteredSpaceStations().size() * 2];

        int i = 0;
        for (Map.Entry<Integer, Integer> e : DimensionRegistry.getRegisteredSpaceStations().entrySet()) {
            iArray[i] = e.getKey();
            iArray[i + 1] = e.getValue();
            i += 2;
        }

        //        for (int i = 0; i < iArray.length; i++)
        //        {
        //            iArray[i] = DimensionRegistry.getRegisteredSpaceStations().get(i);
        //        }

        return iArray;
    }

    public static void decodeSpaceStationListClient(List<Object> data) {
        try {
            if (DimensionRegistry.getRegisteredSpaceStations() != null) {
                for (Integer registeredID : DimensionRegistry.getRegisteredSpaceStations().keySet()) {
                    DimensionManager.unregisterDimension(registeredID);
                }
            }
            DimensionRegistry.setRegisteredSpaceStations(Maps.newHashMap());

            if (!data.isEmpty()) {
                if (data.getFirst() instanceof Integer) {
                    for (int i = 0; i < data.size(); i += 2) {
                        registerSSdim((Integer) data.get(i), (Integer) data.get(i + 1));
                    }
                    //                    for (Object dimID : data)
                    //                    {
                    //                        registerSSdim((Integer) dimID);
                    //                    }
                } else if (data.getFirst() instanceof Integer[] array) {
                    for (int i = 0; i < array.length; i += 2) {
                        registerSSdim(array[i], array[i + 1]);
                    }
                    //                    for (Object dimID : (Integer[]) data.get(0))
                    //                    {
                    //                        registerSSdim((Integer) dimID);
                    //                    }
                }
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    private static void registerSSdim(Integer dimID, Integer providerKey) {
        if (!DimensionRegistry.getRegisteredSpaceStations().containsKey(dimID)) {
            if (!DimensionManager.isDimensionRegistered(dimID)) {
                DimensionRegistry.getRegisteredSpaceStations().put(dimID, providerKey);
                DimensionManager.registerDimension(dimID, DimensionLookup.getDimensionTypeById(providerKey));
            } else {
                Galacticraft.LOGGER.error("Dimension already registered on client: unable to register space station dimension {}", dimID);
            }
        }
    }

    public static String spaceStationDataToString(HashMap<Integer, Integer> data) {
        StringBuilder builder = new StringBuilder();
        Iterator<Map.Entry<Integer, Integer>> it = data.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Integer> e = it.next();
            builder.append(e.getKey());
            builder.append("$");
            builder.append(e.getValue());
            if (it.hasNext()) {
                builder.append("?");
            }
        }
        return builder.toString();
    }

    public static HashMap<Integer, Integer> stringToSpaceStationData(String input) {
        HashMap<Integer, Integer> data = Maps.newHashMap();
        if (!input.isEmpty()) {
            String[] str0 = input.split("\\?");
            for (String element : str0) {
                String[] str1 = element.split("\\$");
                data.put(Integer.parseInt(str1[0]), Integer.parseInt(str1[1]));
            }
        }
        return data;
    }
}
