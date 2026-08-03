package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Network packet-sending helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 */
public class GCNetworkUtil {

    public static void sendToAllDimensions(EnumSimplePacket packetType, Object[] data) {
        for (WorldServer world : GCDimensionUtil.getWorldServerList()) {
            int id = GCDimensionUtil.getDimensionID(world);
            Galacticraft.packetPipeline.sendToDimension(new PacketSimple(packetType, id, data), id);
        }
    }

    public static void sendToAllAround(PacketSimple packet, World world, int dimID, BlockPos pos, double radius) {
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;
        double r2 = radius * radius;
        for (EntityPlayer playerMP : world.playerEntities) {
            if (playerMP.dimension == dimID) {
                final double dx = x - playerMP.posX;
                final double dy = y - playerMP.posY;
                final double dz = z - playerMP.posZ;

                if (dx * dx + dy * dy + dz * dz < r2) {
                    Galacticraft.packetPipeline.sendTo(packet, (EntityPlayerMP) playerMP);
                }
            }
        }
    }
}
