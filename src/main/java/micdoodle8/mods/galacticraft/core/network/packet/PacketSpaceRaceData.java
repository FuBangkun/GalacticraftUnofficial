package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Server → Client: update space race data.
 */
public class PacketSpaceRaceData extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private int teamID;
    private String teamName;
    private FlagData flagData;
    private Vector3 teamColor;
    private String[] playerNames;

    public PacketSpaceRaceData() {
        super();
    }

    public PacketSpaceRaceData(World world, int teamID, String teamName, FlagData flagData, Vector3 teamColor, String[] playerNames) {
        super(world);
        this.teamID = teamID;
        this.teamName = teamName;
        this.flagData = flagData;
        this.teamColor = teamColor;
        this.playerNames = playerNames;
    }

    public PacketSpaceRaceData(int dimID, int teamID, String teamName, FlagData flagData, Vector3 teamColor, String[] playerNames) {
        super(dimID);
        this.teamID = teamID;
        this.teamName = teamName;
        this.flagData = flagData;
        this.teamColor = teamColor;
        this.playerNames = playerNames;
    }

    public int teamID() {
        return teamID;
    }

    public String teamName() {
        return teamName;
    }

    public FlagData flagData() {
        return flagData;
    }

    public Vector3 teamColor() {
        return teamColor;
    }

    public String[] playerNames() {
        return playerNames;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, teamID);
        C_STR.encode(buffer, teamName);
        NetworkUtil.writeFlagData(buffer, flagData);
        NetworkUtil.writeVector3(buffer, teamColor);
        buffer.writeInt(playerNames.length);
        for (String name : playerNames) {
            C_STR.encode(buffer, name);
        }
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.teamID = C_INT.decode(buffer);
        this.teamName = C_STR.decode(buffer);
        this.flagData = NetworkUtil.readFlagData(buffer);
        this.teamColor = NetworkUtil.readVector3(buffer);
        int count = buffer.readInt();
        this.playerNames = new String[count];
        for (int i = 0; i < count; i++) {
            this.playerNames[i] = C_STR.decode(buffer);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        List<String> playerList = new ArrayList<>(Arrays.asList(playerNames));
        for (String name : playerNames) {
            ClientProxyCore.flagRequestsSent.remove(name);
        }
        SpaceRace race = new SpaceRace(playerList, teamName, flagData, teamColor);
        race.setSpaceRaceID(teamID);
        SpaceRaceManager.addSpaceRace(race);
    }
}
