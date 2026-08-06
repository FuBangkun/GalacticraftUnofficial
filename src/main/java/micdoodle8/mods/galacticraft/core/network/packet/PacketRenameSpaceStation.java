package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: rename space station.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_RENAME_SPACE_STATION}.
 */
public class PacketRenameSpaceStation extends PacketBase {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private String newName;
    private int stationID;

    public PacketRenameSpaceStation() {
        super();
    }

    public PacketRenameSpaceStation(World world, String newName, int stationID) {
        super(world);
        this.newName = newName;
        this.stationID = stationID;
    }

    public String newName() {
        return newName;
    }

    public int stationID() {
        return stationID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, newName);
        C_INT.encode(buffer, stationID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.newName = C_STR.decode(buffer);
        this.stationID = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        World world = resolveWorld(Side.SERVER, player);
        SpaceStationWorldData data = SpaceStationWorldData.getStationData(world, stationID, player);
        if (data != null && data.getOwner().equalsIgnoreCase(PlayerUtil.getName(player))) {
            data.setSpaceStationName(newName);
            data.setDirty(true);
        }
    }
}
