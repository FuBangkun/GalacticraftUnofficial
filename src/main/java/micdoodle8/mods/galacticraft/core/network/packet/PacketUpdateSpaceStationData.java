package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Server → Client: update space station data.
 */
public class PacketUpdateSpaceStationData extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<NBTTagCompound> C_NBT = PacketCodec.NBT;

    private int dimID;
    private NBTTagCompound stationData;

    public PacketUpdateSpaceStationData() {
        super();
    }

    public PacketUpdateSpaceStationData(World world, int dimID, NBTTagCompound stationData) {
        super(world);
        this.dimID = dimID;
        this.stationData = stationData;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, dimID);
        C_NBT.encode(buffer, stationData);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.dimID = C_INT.decode(buffer);
        this.stationData = C_NBT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        SpaceStationWorldData data = SpaceStationWorldData.getMPSpaceStationData(world, dimID, player);
        if (data != null) {
            data.readFromNBT(stationData);
        }
    }
}