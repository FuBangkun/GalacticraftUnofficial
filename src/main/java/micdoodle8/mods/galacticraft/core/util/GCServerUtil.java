package micdoodle8.mods.galacticraft.core.util;

import lombok.Getter;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Server / effective-side helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 */
public class GCServerUtil {

    @Getter
    private static boolean deobfuscated;
    private static MinecraftServer serverCached;

    static {
        try {
            deobfuscated = Launch.classLoader.getClassBytes("net.minecraft.world.World") != null;
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Custom getEffectiveSide method, covering more cases than FMLCommonHandler
     */
    public static Side getEffectiveSide() {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER || Thread.currentThread().getName().startsWith("Netty Epoll Server IO")) {
            return Side.SERVER;
        }

        return Side.CLIENT;
    }

    public static MinecraftServer getServer() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            // This may be called from a different thread e.g. MapUtil
            // If on a different thread,
            // FMLCommonHandler.instance().getMinecraftServerInstance() can
            // return null on LAN servers
            // (I think because the FMLCommonHandler wrongly picks the client
            // proxy if it's not in the Integrated Server thread)
            return serverCached;
        }
        return server;
    }

    public static void notifyStarted(MinecraftServer server) {
        serverCached = server;
    }
}
