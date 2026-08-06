package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.SpaceStationData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: update space station client ID.
 */
public class PacketStationClientId extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private String data;

    public PacketStationClientId() {
        super();
    }

    public PacketStationClientId(World world, String data) {
        super(world);
        this.data = data;
    }

    public String data() {
        return data;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, data);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.data = C_STR.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        ClientProxyCore.clientSpaceStationID = SpaceStationData.stringToSpaceStationData(data);
    }
}
