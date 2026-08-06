package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Client → Server: update build flags.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_BUILDFLAGS_UPDATE}.
 */
public class PacketBuildFlags extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int buildFlags;

    public PacketBuildFlags() {
        super();
    }

    public PacketBuildFlags(World world, int buildFlags) {
        super(world);
        this.buildFlags = buildFlags;
    }

    public int buildFlags() {
        return buildFlags;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, buildFlags);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.buildFlags = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats.get(player).setBuildFlags(buildFlags);
    }
}
