package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCText;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

/**
 * Client → Server: invite a player to a space race.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_INVITE_RACE_PLAYER}.
 */
public class PacketInviteRacePlayer extends PacketBase {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private String invitedPlayerName;
    private int teamID;

    public PacketInviteRacePlayer() {
        super();
    }

    public PacketInviteRacePlayer(World world, String invitedPlayerName, int teamID) {
        super(world);
        this.invitedPlayerName = invitedPlayerName;
        this.teamID = teamID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, invitedPlayerName);
        C_INT.encode(buffer, teamID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.invitedPlayerName = C_STR.decode(buffer);
        this.teamID = C_INT.decode(buffer);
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
        EntityPlayerMP playerInvited = PlayerUtil.getPlayerBaseServerFromPlayerUsername(server, invitedPlayerName, true);
        if (playerInvited == null) {
            return;
        }

        SpaceRace race = SpaceRaceManager.getSpaceRaceFromID(teamID);
        if (race == null) {
            return;
        }

        GCPlayerStats.get(playerInvited).setSpaceRaceInviteTeamID(teamID);

        String dA = EnumColor.DARK_AQUA.getCode();
        String bG = EnumColor.BRIGHT_GREEN.getCode();
        String dB = EnumColor.PURPLE.getCode();
        String teamNameTotal = "";
        String[] teamNameSplit = race.getTeamName().split(" ");
        for (String teamNamePart : teamNameSplit) {
            teamNameTotal = teamNameTotal.concat(dB + teamNamePart + " ");
        }
        playerInvited.sendMessage(new TextComponentString(dA + GCText.translateWithFormat("gui.space_race.chat.invite_received", bG + PlayerUtil.getName(player) + dA) + "  "
                + GCText.translateWithFormat("gui.space_race.chat.to_join", teamNameTotal, EnumColor.AQUA + "/joinrace" + dA))
                .setStyle(new Style().setColor(TextFormatting.DARK_AQUA)));
    }
}