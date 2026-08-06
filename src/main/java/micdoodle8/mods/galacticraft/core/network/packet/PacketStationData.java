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
 * Server → Client: update space station spin center data.
 */
public class PacketStationData extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Double> C_DOUBLE = PacketCodec.DOUBLE;

    private double spinCentreX;
    private double spinCentreZ;

    public PacketStationData() {
        super();
    }

    public PacketStationData(World world, double spinCentreX, double spinCentreZ) {
        super(world);
        this.spinCentreX = spinCentreX;
        this.spinCentreZ = spinCentreZ;
    }

    public double spinCentreX() {
        return spinCentreX;
    }

    public double spinCentreZ() {
        return spinCentreZ;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_DOUBLE.encode(buffer, spinCentreX);
        C_DOUBLE.encode(buffer, spinCentreZ);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.spinCentreX = C_DOUBLE.decode(buffer);
        this.spinCentreZ = C_DOUBLE.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        if (resolveWorld(Side.CLIENT, player).provider instanceof WorldProviderSpaceStation provider) {
            provider.getSpinManager().setSpinCentre(spinCentreX, spinCentreZ);
        }
    }
}
