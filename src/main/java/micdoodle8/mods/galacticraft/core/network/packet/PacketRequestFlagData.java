package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/**
 * Client → Server: request flag data for a player.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_REQUEST_FLAG_DATA}.
 */
public class PacketRequestFlagData extends PacketBase {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private String playerName;

    public PacketRequestFlagData() {
        super();
    }

    public PacketRequestFlagData(World world, String playerName) {
        super(world);
        this.playerName = playerName;
    }

    public String playerName() {
        return playerName;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, playerName);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.playerName = C_STR.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP mp)) {
            return;
        }
        SpaceRaceManager.sendSpaceRaceData(mp.server, mp,
                SpaceRaceManager.getSpaceRaceFromPlayer(playerName));
    }
}