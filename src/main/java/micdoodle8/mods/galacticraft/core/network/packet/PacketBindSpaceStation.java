package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.SpaceStationData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: bind space station to dimension.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_BIND_SPACE_STATION_ID}.
 */
public class PacketBindSpaceStation extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int homePlanetID;

    public PacketBindSpaceStation() {
        super();
    }

    public PacketBindSpaceStation(World world, int homePlanetID) {
        super(world);
        this.homePlanetID = homePlanetID;
    }

    public int homePlanetID() {
        return homePlanetID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, homePlanetID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.homePlanetID = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        GCPlayerStats stats = GCPlayerStats.get(player);
        if ((!stats.getSpaceStationDimensionData().containsKey(homePlanetID)
                || stats.getSpaceStationDimensionData().get(homePlanetID) == -1
                || stats.getSpaceStationDimensionData().get(homePlanetID) == 0)
                && !ConfigManagerCore.server.disableSpaceStationCreation) {
            if (player instanceof EntityPlayerMP emp && (player.capabilities.isCreativeMode
                    || SpaceStationData.getSpaceStationRecipe(homePlanetID).matches(player, true))) {
                SpaceStationData.bindSpaceStationToNewDimension(resolveWorld(Side.SERVER, player), emp, homePlanetID);
            }
        }
    }
}
