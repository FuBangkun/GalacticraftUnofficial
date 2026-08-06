package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.util.MarsUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: switch launch controller GUI.
 * Replaces {@code PacketSimpleMars.EnumSimplePacketMars.S_SWITCH_LAUNCH_CONTROLLER_GUI}.
 *
 * <p>Action types:
 * <ul>
 *   <li>0: open advanced launch controller</li>
 *   <li>1: open basic machine GUI</li>
 * </ul>
 */
public class PacketSwitchLaunchControllerGui extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private BlockPos pos;
    private int action;

    public PacketSwitchLaunchControllerGui() {
        super();
    }

    public PacketSwitchLaunchControllerGui(World world, BlockPos pos, int action) {
        super(world);
        this.pos = pos;
        this.action = action;
    }

    public BlockPos pos() {
        return pos;
    }

    public int action() {
        return action;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_POS.encode(buffer, pos);
        C_INT.encode(buffer, action);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = C_POS.decode(buffer);
        this.action = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        World world = resolveWorld(Side.SERVER, player);
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEntityLaunchController launchController)) {
            return;
        }

        EntityPlayerMP playerBase = micdoodle8.mods.galacticraft.core.util.PlayerUtil.getPlayerBaseServerFromPlayer(player, false);
        if (playerBase == null) {
            return;
        }

        switch (action) {
            case 0 -> MarsUtil.openAdvancedLaunchController(playerBase, launchController);
            case 1 ->
                    player.openGui(Galacticraft.instance, PlanetsGuiIds.MACHINE_MARS, world, pos.getX(), pos.getY(), pos.getZ());
        }
    }
}
