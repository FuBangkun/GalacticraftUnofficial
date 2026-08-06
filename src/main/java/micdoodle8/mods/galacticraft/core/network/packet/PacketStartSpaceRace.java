package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Client → Server: start a new space race.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_START_NEW_SPACE_RACE}.
 */
public class PacketStartSpaceRace extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<Vector3> C_VEC3 = PacketCodec.VECTOR3;
    private static final PacketCodec<String[]> C_STR_ARRAY = PacketCodec.STRING_ARRAY;

    private int teamID;
    private String teamName;
    private FlagData flagData;
    private Vector3 teamColor;
    private String[] playerNames;

    public PacketStartSpaceRace() {
        super();
    }

    public PacketStartSpaceRace(World world, int teamID, String teamName, FlagData flagData, Vector3 teamColor, String[] playerNames) {
        super(world);
        this.teamID = teamID;
        this.teamName = teamName;
        this.flagData = flagData;
        this.teamColor = teamColor;
        this.playerNames = playerNames;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, teamID);
        C_STR.encode(buffer, teamName);
        NetworkUtil.writeFlagData(buffer, flagData);
        C_VEC3.encode(buffer, teamColor);
        C_STR_ARRAY.encode(buffer, playerNames);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.teamID = C_INT.decode(buffer);
        this.teamName = C_STR.decode(buffer);
        this.flagData = NetworkUtil.readFlagData(buffer);
        this.teamColor = C_VEC3.decode(buffer);
        this.playerNames = C_STR_ARRAY.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        EntityPlayerMP playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);
        if (playerBase == null) {
            return;
        }

        MinecraftServer server = playerBase.server;
        List<String> playerList = new ArrayList<>();
        Collections.addAll(playerList, playerNames);

        boolean previousData = SpaceRaceManager.getSpaceRaceFromID(teamID) != null;

        SpaceRace newRace = new SpaceRace(playerList, teamName, flagData, teamColor);
        if (teamID > 0) {
            newRace.setSpaceRaceID(teamID);
        }

        SpaceRaceManager.addSpaceRace(newRace);

        if (previousData) {
            SpaceRaceManager.sendSpaceRaceData(server, null, SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(playerBase)));
        }
    }
}