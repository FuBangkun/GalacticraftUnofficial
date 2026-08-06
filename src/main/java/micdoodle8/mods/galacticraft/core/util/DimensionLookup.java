package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Stateless dimension lookup helpers. Extracted from the monolithic
 * {@code WorldUtil}; see the decoupling plan. These methods resolve a
 * provider / world / dimension-type from an id or resolve the celestial body
 * for a dimension, without mutating any global registration state.
 */
public class DimensionLookup {

    /**
     * CAUTION: this loads the dimension if it is not already loaded. This can
     * cause server load if used too frequently or with a list of multiple
     * dimensions.
     */
    public static World getWorldForDimensionServer(int id) {
        MinecraftServer theServer = GCServerUtil.getServer();
        if (theServer == null) {
            Galacticraft.LOGGER.debug("Called DimensionLookup server side method but FML returned no server - is this a bug?");
            return null;
        }
        return theServer.getWorld(id);
    }

    /**
     * Get the client-side World for a dimension ID.
     * On client side, only the current dimension's world is loaded.
     * Returns null if the requested dimension is not the active client dimension.
     */
    @SideOnly(Side.CLIENT)
    public static World getWorldForDimensionClient(int id) {
        World clientWorld = ClientProxyCore.mc.world;
        if (clientWorld != null && GCDimensionUtil.getDimensionID(clientWorld) == id) {
            return clientWorld;
        }
        return null;
    }

    /**
     * CAUTION: this loads the dimension if it is not already loaded. This can
     * cause server load if used too frequently or with a list of multiple
     * dimensions.
     */
    public static WorldProvider getProviderForDimensionServer(int id) {
        World ws = getWorldForDimensionServer(id);
        if (ws != null) {
            return ws.provider;
        }
        return null;
    }

    @SideOnly(Side.CLIENT)
    public static WorldProvider getProviderForDimensionClient(int id) {
        World ws = ClientProxyCore.mc.world;
        if (ws != null && GCDimensionUtil.getDimensionID(ws) == id) {
            return ws.provider;
        }
        return DimensionManager.createProviderFor(id);
    }

    public static DimensionType getDimensionTypeById(int id) {
        for (DimensionType dimensiontype : DimensionType.values()) {
            if (dimensiontype.getId() == id) {
                return dimensiontype;
            }
        }

        Galacticraft.LOGGER.error("There was a problem getting WorldProvider type {}", id);
        Galacticraft.LOGGER.error("(possibly this is a conflict, check Galacticraft config.)");
        return null;
    }

    public static String getDimensionName(WorldProvider wp) {
        if (wp instanceof IGalacticraftWorldProvider) {
            CelestialNode cb = ((IGalacticraftWorldProvider) wp).getCelestialBody();
            if (cb != null) {
                if (!GalaxyRegistry.isSpaceStation(cb)) {
                    return cb.getTranslationKey();
                }
            }
        }

        if (GCDimensionUtil.getDimensionID(wp) == ConfigManagerCore.dimensions.idDimensionEarth) {
            return "overworld";
        }

        return wp.getDimensionType().getName();
    }

    public static CelestialNode getReachableCelestialBodiesForDimensionID(int id) {
        for (CelestialNode n : UniversalRegistry.getAllReachableNodes()) {
            if (n.getDimensionID() == id) {
                return n;
            }
        }
        return null;
    }

    public static CelestialNode getReachableCelestialBodiesForName(String name) {
        for (CelestialNode n : UniversalRegistry.getAllReachableNodes()) {
            if (name.equals(n.getName())) {
                return n;
            }
        }
        return null;
    }
}
