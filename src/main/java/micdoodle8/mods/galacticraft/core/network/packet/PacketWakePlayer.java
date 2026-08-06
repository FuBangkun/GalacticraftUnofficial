package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.core.event.EventWakePlayer;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

/**
 * Client → Server: wake player from cryogenic sleep.
 * Replaces {@code PacketSimpleMars.EnumSimplePacketMars.S_WAKE_PLAYER}.
 */
public class PacketWakePlayer extends PacketBase {
    public PacketWakePlayer() {
        super();
    }

    public PacketWakePlayer(World world) {
        super(world);
    }

    public PacketWakePlayer(int dimensionID) {
        super(dimensionID);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        EntityPlayerMP playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);
        if (playerBase == null) {
            return;
        }

        BlockPos c = playerBase.bedLocation;
        if (c != null) {
            MinecraftForge.EVENT_BUS.post(new EventWakePlayer(playerBase, c, true, true, false, true));
            playerBase.wakeUpPlayer(true, true, false);
        }
    }
}
