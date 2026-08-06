package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.GCText;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

/**
 * Client → Server: remove a player from a space race.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_REMOVE_RACE_PLAYER}.
 */
public class PacketRemoveRacePlayer extends PacketBase {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private String playerToRemove;
    private int teamID;

    public PacketRemoveRacePlayer() {
        super();
    }

    public PacketRemoveRacePlayer(World world, String playerToRemove, int teamID) {
        super(world);
        this.playerToRemove = playerToRemove;
        this.teamID = teamID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, playerToRemove);
        C_INT.encode(buffer, teamID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.playerToRemove = C_STR.decode(buffer);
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
        SpaceRace race = SpaceRaceManager.getSpaceRaceFromID(teamID);
        if (race == null) {
            return;
        }

        if (!race.getPlayerNames().remove(playerToRemove)) {
            player.sendMessage(new TextComponentString(GCText.translateWithFormat("gui.space_race.chat.not_found", playerToRemove)));
        } else {
            SpaceRaceManager.onPlayerRemoval(server, playerToRemove, race);
        }
    }
}