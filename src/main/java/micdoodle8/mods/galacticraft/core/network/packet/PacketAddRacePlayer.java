package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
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
 * Client → Server: add a player to a space race.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_ADD_RACE_PLAYER}.
 */
public class PacketAddRacePlayer extends PacketBase {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private String playerToAdd;
    private int teamID;

    public PacketAddRacePlayer() {
        super();
    }

    public PacketAddRacePlayer(World world, String playerToAdd, int teamID) {
        super(world);
        this.playerToAdd = playerToAdd;
        this.teamID = teamID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, playerToAdd);
        C_INT.encode(buffer, teamID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.playerToAdd = C_STR.decode(buffer);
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
        SpaceRace spaceRace = SpaceRaceManager.getSpaceRaceFromID(teamID);
        if (spaceRace == null) {
            return;
        }

        if (!spaceRace.getPlayerNames().contains(playerToAdd)) {
            SpaceRace oldRace;
            while ((oldRace = SpaceRaceManager.getSpaceRaceFromPlayer(playerToAdd)) != null) {
                SpaceRaceManager.removeSpaceRace(oldRace);
            }

            spaceRace.getPlayerNames().add(playerToAdd);
            SpaceRaceManager.sendSpaceRaceData(server, null, spaceRace);

            for (String member : spaceRace.getPlayerNames()) {
                EntityPlayerMP memberObj = PlayerUtil.getPlayerForUsernameVanilla(server, member);
                if (memberObj != null) {
                    memberObj.sendMessage(new TextComponentString(
                            EnumColor.DARK_AQUA + GCText.translateWithFormat("gui.space_race.chat.add_success", EnumColor.BRIGHT_GREEN + playerToAdd + EnumColor.DARK_AQUA))
                            .setStyle(new Style().setColor(TextFormatting.DARK_AQUA)));
                }
            }
        } else {
            player.sendMessage(new TextComponentString(GCText.translate("gui.space_race.chat.already_part"))
                    .setStyle(new Style().setColor(TextFormatting.DARK_RED)));
        }
    }
}