package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderSpaceStation;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: update space station spin state.
 */
public class PacketStationSpin extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Float> C_FLOAT = PacketCodec.FLOAT;
    private static final PacketCodec<Boolean> C_BOOL = PacketCodec.BOOLEAN;

    private float angularVelocity;
    private boolean thrustersFiring;

    public PacketStationSpin() {
        super();
    }

    public PacketStationSpin(World world, float angularVelocity, boolean thrustersFiring) {
        super(world);
        this.angularVelocity = angularVelocity;
        this.thrustersFiring = thrustersFiring;
    }

    public float angularVelocity() {
        return angularVelocity;
    }

    public boolean thrustersFiring() {
        return thrustersFiring;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_FLOAT.encode(buffer, angularVelocity);
        C_BOOL.encode(buffer, thrustersFiring);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.angularVelocity = C_FLOAT.decode(buffer);
        this.thrustersFiring = C_BOOL.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        if (resolveWorld(Side.CLIENT, player).provider instanceof WorldProviderSpaceStation provider) {
            provider.getSpinManager().setSpinRate(angularVelocity, thrustersFiring);
        }
    }
}
