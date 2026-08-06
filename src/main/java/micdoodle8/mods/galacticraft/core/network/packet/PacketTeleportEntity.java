package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.wrappers.ScheduledDimensionChange;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/**
 * Client → Server: request entity teleport to dimension.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_TELEPORT_ENTITY}.
 */
public class PacketTeleportEntity extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int targetDimensionID;

    public PacketTeleportEntity() {
        super();
    }

    public PacketTeleportEntity(World world, int targetDimensionID) {
        super(world);
        this.targetDimensionID = targetDimensionID;
    }

    public int targetDimensionID() {
        return targetDimensionID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, targetDimensionID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.targetDimensionID = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        TickHandlerServer.scheduleNewDimensionChange(
                new ScheduledDimensionChange((EntityPlayerMP) player, targetDimensionID));
    }
}
