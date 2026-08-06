package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.SpaceStationData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Server → Client: synchronize space station dimension ID list.
 */
public class PacketSpaceStationList extends PacketBase implements IPacket.Clientbound {
    private int[] dimensionIds;

    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    public PacketSpaceStationList() {
        super();
    }

    public PacketSpaceStationList(int dimensionID, int[] ids) {
        super(dimensionID);
        this.dimensionIds = ids;
    }

    public PacketSpaceStationList(int dimensionID, Integer[] ids) {
        super(dimensionID);
        this.dimensionIds = new int[ids.length];
        for (int i = 0; i < ids.length; i++) {
            this.dimensionIds[i] = ids[i];
        }
    }

    public PacketSpaceStationList(World world, int[] ids) {
        super(world);
        this.dimensionIds = ids;
    }

    public PacketSpaceStationList(World world, Integer[] ids) {
        super(world);
        this.dimensionIds = new int[ids.length];
        for (int i = 0; i < ids.length; i++) {
            this.dimensionIds[i] = ids[i];
        }
    }

    public int[] dimensionIds() {
        return dimensionIds;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        NetworkUtil.writeIntArray(buffer, dimensionIds);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.dimensionIds = NetworkUtil.readIntArray(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        SpaceStationData.decodeSpaceStationListClient(dimensionIds);
    }
}
