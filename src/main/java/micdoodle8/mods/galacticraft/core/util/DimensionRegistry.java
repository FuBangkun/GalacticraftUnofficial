package micdoodle8.mods.galacticraft.core.util;

import com.google.common.collect.MapMaker;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ReferenceMap;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Owns the global dimension-registration state and the lifecycle methods that
 * mutate it. Extracted from the monolithic {@code WorldUtil}; see the
 * decoupling plan.
 * <p>
 * The four registration collections are kept {@code private}: all access from
 * other classes goes through the accessors below so that the invariants (e.g.
 * {@code registeredPlanets} is never {@code null} after the first
 * registration) stay in one place.
 */
public class DimensionRegistry {

    /**
     * Dimension IDs and providers (providers are -26 or -27 by default)
     */
    private static HashMap<Integer, Integer> registeredSpaceStations;

    /**
     * Dimension IDs and provider names
     */
    private static final Map<Integer, String> dimNames = new TreeMap<>();
    private static final Map<EntityPlayerMP, HashMap<String, Integer>> celestialMapCache = new MapMaker().weakKeys().makeMap();
    private static List<Integer> registeredPlanets;

    // ---------------------------------------------------------------------
    // Accessors
    // ---------------------------------------------------------------------

    public static HashMap<Integer, Integer> getRegisteredSpaceStations() {
        return registeredSpaceStations;
    }

    public static void setRegisteredSpaceStations(HashMap<Integer, Integer> value) {
        DimensionRegistry.registeredSpaceStations = value;
    }

    public static Map<Integer, String> getDimNames() {
        return dimNames;
    }

    public static Map<EntityPlayerMP, HashMap<String, Integer>> getCelestialMapCache() {
        return celestialMapCache;
    }

    public static List<Integer> getRegisteredPlanets() {
        return registeredPlanets;
    }

    public static void setRegisteredPlanets(List<Integer> value) {
        DimensionRegistry.registeredPlanets = value;
    }

    // ---------------------------------------------------------------------
    // Name-based provider lookups
    // ---------------------------------------------------------------------

    public static WorldProvider getProviderForNameServer(String par1String) {
        String nameToFind = par1String;
        if (par1String.contains("$")) {
            final String[] twoDimensions = par1String.split("\\$");
            nameToFind = twoDimensions[0];
        }
        if (nameToFind == null) {
            return null;
        }

        for (Map.Entry<Integer, String> element : dimNames.entrySet()) {
            if (nameToFind.equalsIgnoreCase(element.getValue())) {
                return DimensionLookup.getProviderForDimensionServer(element.getKey());
            }
        }

        Galacticraft.LOGGER.info("Failed to find matching world for '{}'", par1String);
        return null;
    }

    @SideOnly(Side.CLIENT)
    public static WorldProvider getProviderForNameClient(String par1String) {
        String nameToFind = par1String;
        if (par1String.contains("$")) {
            final String[] twoDimensions = par1String.split("\\$");
            nameToFind = twoDimensions[0];
        }
        if (nameToFind == null) {
            return null;
        }

        for (Map.Entry<Integer, String> element : dimNames.entrySet()) {
            if (nameToFind.equalsIgnoreCase(element.getValue())) {
                return DimensionLookup.getProviderForDimensionClient(element.getKey());
            }
        }

        Galacticraft.LOGGER.info("Failed to find matching world for '{}'", par1String);
        return null;
    }

    public static void initialiseDimensionNames() {
        WorldProvider provider = DimensionLookup.getProviderForDimensionServer(ConfigManagerCore.dimensions.idDimensionEarth);
        dimNames.put(ConfigManagerCore.dimensions.idDimensionEarth, provider.getDimensionType().getName());
    }

    // ---------------------------------------------------------------------
    // Space station registration
    // ---------------------------------------------------------------------

    public static void unregisterSpaceStations() {
        if (registeredSpaceStations != null) {
            for (Integer registeredID : registeredSpaceStations.keySet()) {
                DimensionManager.unregisterDimension(registeredID);
            }

            registeredSpaceStations = null;
        }
    }

    public static void registerSpaceStations(MinecraftServer theServer, File spaceStationList) {
        // registeredSpaceStations = getExistingSpaceStationList(spaceStationList);
        registeredSpaceStations = Maps.newHashMap();
        if (theServer == null || !spaceStationList.exists() && !spaceStationList.isDirectory()) {
            return;
        }

        final File[] var2 = spaceStationList.listFiles();

        if (var2 != null) {
            for (File var5 : var2) {
                if (var5.getName().startsWith("spacestation_") && var5.getName().endsWith(".dat")) {
                    try {
                        // Note: this is kind of a hacky way of doing this,
                        // loading the NBT from each space station file
                        // during dimension registration, to find out what each
                        // space station's provider IDs are.

                        String name = var5.getName();
                        SpaceStationWorldData worldDataTemp = new SpaceStationWorldData(name);
                        name = name.substring(13, name.length() - 4);
                        int registeredID = Integer.parseInt(name);

                        FileInputStream fileinputstream = new FileInputStream(var5);
                        NBTTagCompound nbttagcompound = CompressedStreamTools.readCompressed(fileinputstream);
                        fileinputstream.close();
                        worldDataTemp.readFromNBT(nbttagcompound.getCompoundTag("data"));

                        // Search for id in server-defined statically loaded
                        // dimensions
                        int index = Arrays.binarySearch(ConfigManagerCore.dimensions.staticLoadDimensions, registeredID);

                        int providerID = index >= 0 ? worldDataTemp.getDimensionIdStatic() : worldDataTemp.getDimensionIdDynamic();
                        boolean registrationOK = false;
                        if (!DimensionManager.isDimensionRegistered(registeredID)) {
                            DimensionManager.registerDimension(registeredID, DimensionLookup.getDimensionTypeById(providerID));
                            registrationOK = true;
                        } else if (GalacticraftRegistry.isDimensionTypeIDRegistered(providerID)) {
                            registrationOK = DimensionManager.getProviderType(registeredID).getId() == providerID;
                            if (!registrationOK) {
                                try {
                                    Class sponge = Class.forName("org.spongepowered.common.world.WorldManager");
                                    Field dtDI = sponge.getDeclaredField("dimensionTypeByDimensionId");
                                    dtDI.setAccessible(true);
                                    Int2ReferenceMap<DimensionType> result = (Int2ReferenceMap<DimensionType>) dtDI.get(null);
                                    if (result != null) {
                                        result.put(registeredID, DimensionLookup.getDimensionTypeById(providerID));
                                        Galacticraft.LOGGER.info("Re-registered dimension type {}", providerID);
                                    }
                                    registrationOK = true;
                                } catch (ClassNotFoundException ignore) {
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        if (registrationOK) {
                            registeredSpaceStations.put(registeredID, providerID);
                            if (index >= 0) {
                                theServer.getWorld(registeredID);
                            }
                            dimNames.put(registeredID, "Space Station " + registeredID);
                        } else {
                            Galacticraft.LOGGER.error("Dimension already registered to another mod: unable to register space station dimension {}", registeredID);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Planet registration
    // ---------------------------------------------------------------------

    /**
     * Call this on FMLServerStartingEvent to register a planet which has a
     * dimension ID. Now returns a boolean to indicate whether registration was
     * successful.
     * <p>
     * NOTE: Planets and Moons dimensions should normally be initialized at
     * server init. If you do not do this, you must find your own way to
     * register the dimension in DimensionManager and you must find your own way
     * to include the cached provider name in {@link #getDimNames()}.
     * <p>
     * IMPORTANT: GalacticraftRegistry.registerDimension() must always be
     * called in parallel with this meaning the CelestialBodies are iterated in
     * the same order when registered there and here.
     * <p>
     * The defaultID should be 0, and the id should be both a dimension ID and
     * a DimensionType id.
     */
    public static boolean registerPlanet(int id, boolean initialiseDimensionAtServerInit, int defaultID) {
        if (registeredPlanets == null) {
            registeredPlanets = new ArrayList<>();
        }

        if (initialiseDimensionAtServerInit) {
            if (!DimensionManager.isDimensionRegistered(id)) {
                DimensionType dtReg = DimensionLookup.getDimensionTypeById(id);
                Galacticraft.LOGGER.info("Registering planet dimension: id={} DimensionType={}", id, dtReg != null ? dtReg.getName() : "NULL");
                DimensionManager.registerDimension(id, dtReg);
                Galacticraft.LOGGER.info("Registered Dimension: {}", id);
                registeredPlanets.add(id);
            } else if (DimensionManager.getProviderType(id).getId() == id && GalacticraftRegistry.isDimensionTypeIDRegistered(id)) {
                Galacticraft.LOGGER.info("Re-registered dimension: {}", id);
                registeredPlanets.add(id);
            } else {
                Galacticraft.LOGGER.error("Dimension already registered: unable to register planet dimension {}", id);
                registeredPlanets.add(defaultID);
                return false;
            }
            DimensionType dt = DimensionLookup.getDimensionTypeById(id);
            WorldProvider wp = dt.createDimension();
            dimNames.put(id, DimensionLookup.getDimensionName(wp));

            CelestialNode node = GalaxyRegistry.getNodeFromDimensionId(id);
            if (node != null) {
                LandableTrait land = node.getTrait(LandableTrait.class);
                if (land != null && land.getProviderClass() != null && wp != null) {
                    Class<? extends WorldProvider> expectedProvider = land.getProviderClass();
                    Class<? extends WorldProvider> actualProvider = wp.getClass();
                    if (!expectedProvider.equals(actualProvider)) {
                        Galacticraft.LOGGER.error(
                                "CRITICAL PROVIDER MISMATCH for dim {} node={}! Expected={} Actual={}",
                                id, node.getTranslationKey(),
                                expectedProvider.getName(), actualProvider.getName());
                        Galacticraft.LOGGER.error(
                                "This dimension (-{}) will behave as {} (weather, terrain, sounds) instead of {}!",
                                id, actualProvider.getSimpleName(), expectedProvider.getSimpleName());
                    } else {
                        Galacticraft.LOGGER.info(
                                "Planet provider verified OK: dim={} node={} provider={}",
                                id, node.getTranslationKey(), actualProvider.getName());
                    }
                }
            }
            return true;
        }

        registeredPlanets.add(id);
        return true;
    }

    public static void unregisterPlanets() {
        if (registeredPlanets != null) {
            for (Integer var1 : registeredPlanets) {
                DimensionManager.unregisterDimension(var1);
                Galacticraft.LOGGER.info("Unregistered Dimension: {}", var1);
            }

            registeredPlanets = null;
        }
        dimNames.clear();
    }

    public static void registerPlanetClient(Integer dimID, int providerIndex) {
        DimensionType dimType = null;

        for (DimensionType dt : DimensionType.values()) {
            if (dt.getId() == dimID) {
                dimType = dt;
                break;
            }
        }

        if (dimType == null) {
            Galacticraft.LOGGER.error("Server dimension {} has no match on client due to earlier registration problem.", dimID);
        } else if (dimID == 0) {
            Galacticraft.LOGGER.error("Client dimension {} has no match on server - probably a server dimension ID conflict problem.", providerIndex);
        } else if (!registeredPlanets.contains(dimID)) {
            registeredPlanets.add(dimID);
            DimensionManager.registerDimension(dimID, dimType);
        } else {
            Galacticraft.LOGGER.error("Dimension already registered to another mod: unable to register planet dimension {}", dimID);
        }
    }
}
