package micdoodle8.mods.galacticraft.core.network.login;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.util.SpaceStationData;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Server → Client: synchronize the planet dimension ID list on connect.
 */
public class PacketDimensionList implements LoginChannel.LoginPacket {
    private int[] dimensionIds;

    public PacketDimensionList() {
    }

    public PacketDimensionList(int[] ids) {
        this.dimensionIds = ids;
    }

    public int[] dimensionIds() {
        return dimensionIds;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        NetworkUtil.writeIntArray(buffer, dimensionIds);
    }

    public void decodeInto(ByteBuf buffer) {
        this.dimensionIds = NetworkUtil.readIntArray(buffer);
    }

    public void handleClientSide(EntityPlayer player) {
        SpaceStationData.decodePlanetsListClient(dimensionIds);
    }
}
