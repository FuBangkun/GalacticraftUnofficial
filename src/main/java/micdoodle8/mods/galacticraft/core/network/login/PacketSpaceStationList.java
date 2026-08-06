package micdoodle8.mods.galacticraft.core.network.login;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.util.SpaceStationData;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Server → Client: synchronize the space-station dimension ID list on connect.
 */
public class PacketSpaceStationList implements LoginChannel.LoginPacket {
    private int[] data;

    public PacketSpaceStationList() {
    }

    public PacketSpaceStationList(int[] data) {
        this.data = data;
    }

    public int[] data() {
        return data;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        NetworkUtil.writeIntArray(buffer, data);
    }

    public void decodeInto(ByteBuf buffer) {
        this.data = NetworkUtil.readIntArray(buffer);
    }

    public void handleClientSide(EntityPlayer player) {
        SpaceStationData.decodeSpaceStationListClient(data);
    }
}
