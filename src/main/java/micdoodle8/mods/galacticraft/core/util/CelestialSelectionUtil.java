package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.OrbitableTrait;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.IOrbitDimension;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.server.permission.PermissionAPI;
import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

/**
 * Helpers for building the spaceship-tier destination list and opening the
 * planet-selection GUI. Extracted from the monolithic {@code WorldUtil}; see
 * the decoupling plan.
 */
public class CelestialSelectionUtil {

    /**
     * This will *load* all the GC dimensions which the player has access to
     * (taking account of space station permissions). Loading the dimensions
     * through Forge activates any chunk loaders or forced chunks in that
     * dimension, if the dimension was not previously loaded. This may place
     * load on the server.
     *
     * @param tier       - the rocket tier to test
     * @param playerBase - the player who will be riding the rocket (needed for
     *                   space station permissions)
     * @return a List of integers which are the dimension IDs
     */
    public static List<Integer> getPossibleDimensionsForSpaceshipTier(int tier, EntityPlayerMP playerBase) {
        List<Integer> temp = new ArrayList<>();

        if (!ConfigManagerCore.dimensions.disableRocketsToEarth) {
            temp.add(ConfigManagerCore.dimensions.idDimensionEarth);
        }

        for (Integer element : DimensionRegistry.getRegisteredPlanets()) {
            if (element == ConfigManagerCore.dimensions.idDimensionEarth) {
                continue;
            }
            WorldProvider provider = DimensionLookup.getProviderForDimensionServer(element);

            if (provider != null) {
                if (provider instanceof IGalacticraftWorldProvider) {
                    if (((IGalacticraftWorldProvider) provider).canSpaceshipTierPass(tier)) {
                        temp.add(element);
                    }
                } else {
                    temp.add(element);
                }
            }
        }

        for (Integer element : DimensionRegistry.getRegisteredSpaceStations().keySet()) {
            final SpaceStationWorldData data = SpaceStationWorldData.getStationData(playerBase.world, element, null);

            if (!ConfigManagerCore.server.spaceStationsRequirePermission || data.getAllowedAll() || data.getAllowedPlayers().contains(PlayerUtil.getName(playerBase))
                    || ArrayUtils.contains(playerBase.server.getPlayerList().getOppedPlayerNames(), playerBase.getName())) {
                // Space stations always reachable from their own homeworld or from
                // its other space stations
                int currentWorld = playerBase.dimension;
                // Player is on homeworld
                if (currentWorld == data.getHomePlanet()) {
                    temp.add(element);
                    continue;
                }
                if (playerBase.world.provider instanceof IOrbitDimension) {
                    // Player is currently on another space station around
                    // the same planet
                    final SpaceStationWorldData dataCurrent = SpaceStationWorldData.getStationData(playerBase.world, playerBase.dimension, null);
                    if (dataCurrent.getHomePlanet() == data.getHomePlanet()) {
                        temp.add(element);
                        continue;
                    }
                }

                // Testing dimension is a space station, but with a different
                // homeworld - test its tier
                WorldProvider homeWorld = DimensionLookup.getProviderForDimensionServer(data.getHomePlanet());

                if (homeWorld != null) {
                    if (homeWorld instanceof IGalacticraftWorldProvider) {
                        if (((IGalacticraftWorldProvider) homeWorld).canSpaceshipTierPass(tier)) {
                            temp.add(element);
                        }
                    } else {
                        temp.add(element);
                    }
                }
            }
        }

        final int overworldID = ConfigManagerCore.dimensions.idDimensionEarth;
        temp.sort((a, b) -> {
            if (a == overworldID && b != overworldID) {
                return -1;
            }
            if (b == overworldID && a != overworldID) {
                return 1;
            }
            float distA = getOrbitDistanceForDim(a);
            float distB = getOrbitDistanceForDim(b);
            return Float.compare(distA, distB);
        });

        return temp;
    }

    private static float getOrbitDistanceForDim(int dimID) {
        CelestialNode body = DimensionLookup.getReachableCelestialBodiesForDimensionID(dimID);
        if (body instanceof CelestialNode) {
            OrbitableTrait o = body.getTrait(OrbitableTrait.class);
            if (o != null) {
                return o.getRelativeDistanceUnscaled();
            }
            // Space station - use home planet distance
            if (GalaxyRegistry.isSpaceStation(body) && body.getParent() != null) {
                CelestialNode parent = body.getParent();
                OrbitableTrait po = parent.getTrait(OrbitableTrait.class);
                if (po != null) {
                    return po.getRelativeDistanceUnscaled() + 0.01F;
                }
            }
        }
        return 9999.0F;
    }

    /**
     * This will *load* all the GC dimensions which the player has access to
     * (taking account of space station permissions). Loading the dimensions
     * through Forge activates any chunk loaders or forced chunks in that
     * dimension, if the dimension was not previously loaded. This may place
     * load on the server.
     *
     * @param tier       - the rocket tier to test
     * @param playerBase - the player who will be riding the rocket (needed for
     *                   checking space station permissions)
     * @return a Map of the names of the dimension vs. the dimension IDs
     */
    public static HashMap<String, Integer> getArrayOfPossibleDimensions(int tier, EntityPlayerMP playerBase) {
        List<Integer> ids = getPossibleDimensionsForSpaceshipTier(tier, playerBase);
        final HashMap<String, Integer> map = new java.util.LinkedHashMap<>(ids.size(), 1F);

        for (Integer id : ids) {
            CelestialNode celestialBody = DimensionLookup.getReachableCelestialBodiesForDimensionID(id);

            // It's a space station
            if (id > 0 && celestialBody == null) {
                celestialBody = Galacticraft.nodeSpaceStationOverworld;
                // This no longer checks whether a WorldProvider can be created,
                // for performance reasons (that causes the dimension to load
                // unnecessarily at map building stage)
                if (playerBase != null) {
                    final SpaceStationWorldData data = SpaceStationWorldData.getStationData(playerBase.world, id, null);
                    map.put(celestialBody.getName() + "$" + data.getOwner() + "$" + data.getSpaceStationName() + "$" + id + "$" + data.getHomePlanet(), id);
                }
            } else if (celestialBody == Galacticraft.nodeEarth) {
                map.put(celestialBody.getName(), id);
            } else {
                WorldProvider provider = DimensionLookup.getProviderForDimensionServer(id);
                if (celestialBody != null && provider != null) {
                    if (provider instanceof IGalacticraftWorldProvider && !(provider instanceof IOrbitDimension) || GCDimensionUtil.getDimensionID(provider) == 0) {
                        map.put(celestialBody.getName(), GCDimensionUtil.getDimensionID(provider));
                    }
                }
            }
        }

        ArrayList<CelestialNode> cBodyList = new ArrayList<>();
        cBodyList.addAll(GalaxyRegistry.getPlanets());
        cBodyList.addAll(GalaxyRegistry.getMoons());

        for (CelestialNode body : cBodyList) {
            if (!body.isReachable()) {
                map.put(body.getTranslatedName() + "*", body.getDimensionID());
            }
        }

        DimensionRegistry.getCelestialMapCache().put(playerBase, map);
        return map;
    }

    /**
     * Get the cached version of getArrayOfPossibleDimensions() to reduce server
     * load + unwanted dimension loading The cache will be updated every time
     * the 'proper' version of getArrayOfPossibleDimensions is called.
     *
     * @param tier       - the rocket tier to test
     * @param playerBase - the player who will be riding the rocket (needed for
     *                   checking space station permissions)
     * @return a Map of the names of the dimension vs. the dimension IDs
     */
    public static HashMap<String, Integer> getArrayOfPossibleDimensionsAgain(int tier, EntityPlayerMP playerBase) {
        HashMap<String, Integer> map = DimensionRegistry.getCelestialMapCache().get(playerBase);
        if (map != null) {
            return map;
        }
        return getArrayOfPossibleDimensions(tier, playerBase);
    }

    public static void toCelestialSelection(EntityPlayerMP player, GCPlayerStats stats, int tier) {
        player.dismountRidingEntity();
        stats.setSpaceshipTier(tier);

        HashMap<String, Integer> map = getArrayOfPossibleDimensions(tier, player);
        String dimensionList = "";
        int count = 0;
        for (Entry<String, Integer> entry : map.entrySet()) {
            dimensionList = dimensionList.concat(entry.getKey() + (count < map.size() - 1 ? "?" : ""));
            count++;
        }

        boolean canCreateStations = PermissionAPI.hasPermission(player, Constants.PERMISSION_CREATE_STATION);
        Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_DIMENSION_LIST, GCDimensionUtil.getDimensionID(player.world), new Object[]
                {PlayerUtil.getName(player), dimensionList, canCreateStations}), player);
        stats.setUsingPlanetSelectionGui(true);
        stats.setSavedPlanetList(dimensionList);
        Entity fakeEntity = new EntityCelestialFake(player.world, player.posX, player.posY, player.posZ);
        player.world.spawnEntity(fakeEntity);
        player.startRiding(fakeEntity);
    }
}
