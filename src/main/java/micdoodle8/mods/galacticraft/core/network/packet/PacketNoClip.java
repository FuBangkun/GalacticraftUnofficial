package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.mixin.early.NetHandlerPlayServerAccessor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/**
 * Client → Server: toggle player no-clip.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_NOCLIP_PLAYER}.
 */
public class PacketNoClip extends PacketBase {
    private static final PacketCodec<Boolean> C_BOOL = PacketCodec.BOOLEAN;

    private boolean noClip;

    public PacketNoClip() {
        super();
    }

    public PacketNoClip(World world, boolean noClip) {
        super(world);
        this.noClip = noClip;
    }

    public boolean noClip() {
        return noClip;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_BOOL.encode(buffer, noClip);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.noClip = C_BOOL.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (player instanceof EntityPlayerMP emp) {
            Galacticraft.proxy.player.setNoClip(emp, noClip);
            if (!noClip) {
                emp.fallDistance = 0.0F;
                ((NetHandlerPlayServerAccessor) emp.connection).setFloatingTickCount(0);
            }
        }
    }
}
