package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

/**
 * Dimension / world query helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 */
public class GCDimensionUtil {

    public static int getDimensionID(World world) {
        return world.provider.getDimension();
    }

    public static int getDimensionID(WorldProvider provider) {
        return provider.getDimension();
    }

    public static int getDimensionID(TileEntity tileEntity) {
        return tileEntity.getWorld().provider.getDimension();
    }

    public static WorldServer[] getWorldServerList() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) {
            return server.worlds;
        }
        return new WorldServer[0];
    }

    public static WorldServer[] getWorldServerList(World world) {
        if (world instanceof WorldServer) {
            return world.getMinecraftServer().worlds;
        }
        return getWorldServerList();
    }
}
