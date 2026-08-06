package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: toggle machine disable state.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_UPDATE_DISABLEABLE_BUTTON}.
 */
public class PacketDisableableButton extends PacketBase {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private BlockPos pos;
    private int disabledFlag;

    public PacketDisableableButton() {
        super();
    }

    public PacketDisableableButton(World world, BlockPos pos, int disabledFlag) {
        super(world);
        this.pos = pos;
        this.disabledFlag = disabledFlag;
    }

    public BlockPos pos() {
        return pos;
    }

    public int disabledFlag() {
        return disabledFlag;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_POS.encode(buffer, pos);
        C_INT.encode(buffer, disabledFlag);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = C_POS.decode(buffer);
        this.disabledFlag = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        World world = resolveWorld(Side.SERVER, player);
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof IDisableableMachine machine) {
            machine.setDisabled(disabledFlag, !machine.getDisabled(disabledFlag));
        }
    }
}
