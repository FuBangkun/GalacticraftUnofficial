package micdoodle8.mods.galacticraft.api.util;

import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.core.util.DimensionLookup;
import micdoodle8.mods.galacticraft.core.util.DimensionRegistry;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Stable API-surface entry point for the dimension-query helpers that addon
 * developers and sub-modules commonly need. Extracted from the now-removed
 * monolithic {@code WorldUtil}; see the decoupling plan.
 * <p>
 * Addons should depend on this class (in the {@code api} package) rather than
 * on the internal {@code core.util} implementations, so that the core
 * internals can continue to be refactored without breaking addons.
 */
public class GalacticraftDimensionUtil {

    public static World getWorldForDimensionServer(int id) {
        return DimensionLookup.getWorldForDimensionServer(id);
    }

    public static WorldProvider getProviderForDimensionServer(int id) {
        return DimensionLookup.getProviderForDimensionServer(id);
    }

    public static WorldProvider getProviderForNameServer(String name) {
        return DimensionRegistry.getProviderForNameServer(name);
    }

    @SideOnly(Side.CLIENT)
    public static WorldProvider getProviderForDimensionClient(int id) {
        return DimensionLookup.getProviderForDimensionClient(id);
    }

    public static DimensionType getDimensionTypeById(int id) {
        return DimensionLookup.getDimensionTypeById(id);
    }

    public static String getDimensionName(WorldProvider wp) {
        return DimensionLookup.getDimensionName(wp);
    }

    public static CelestialNode getReachableCelestialBodiesForDimensionID(int id) {
        return DimensionLookup.getReachableCelestialBodiesForDimensionID(id);
    }

    public static CelestialNode getReachableCelestialBodiesForName(String name) {
        return DimensionLookup.getReachableCelestialBodiesForName(name);
    }

    public static java.util.List<Integer> getRegisteredPlanets() {
        return DimensionRegistry.getRegisteredPlanets();
    }

    public static java.util.Map<Integer, Integer> getRegisteredSpaceStations() {
        return DimensionRegistry.getRegisteredSpaceStations();
    }
}
