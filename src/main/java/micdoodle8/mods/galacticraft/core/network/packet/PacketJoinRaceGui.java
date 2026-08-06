package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.gui.GuiIdsCore;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: open join race GUI.
 */
public class PacketJoinRaceGui extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int teamID;

    public PacketJoinRaceGui() {
        super();
    }

    public PacketJoinRaceGui(World world, int teamID) {
        super(world);
        this.teamID = teamID;
    }

    public int teamID() {
        return teamID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, teamID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.teamID = C_INT.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient.get(player).setSpaceRaceInviteTeamID(teamID);
        player.openGui(Galacticraft.instance, GuiIdsCore.SPACE_RACE_JOIN, resolveWorld(Side.CLIENT, player), (int) player.posX, (int) player.posY, (int) player.posZ);
    }
}
