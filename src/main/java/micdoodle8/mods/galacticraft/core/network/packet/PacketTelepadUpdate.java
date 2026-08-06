package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: update telepad address settings.
 * Replaces {@code PacketSimpleAsteroids.EnumSimplePacketAsteroids.S_UPDATE_ADVANCED_GUI}.
 *
 * <p>Action types:
 * <ul>
 *   <li>0: set address</li>
 *   <li>1: set target address</li>
 * </ul>
 */
public class PacketTelepadUpdate extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private int action;
    private BlockPos pos;
    private int value;

    public PacketTelepadUpdate() {
        super();
    }

    public PacketTelepadUpdate(World world, int action, BlockPos pos, int value) {
        super(world);
        this.action = action;
        this.pos = pos;
        this.value = value;
    }

    public int action() {
        return action;
    }

    public BlockPos pos() {
        return pos;
    }

    public int value() {
        return value;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, action);
        C_POS.encode(buffer, pos);
        C_INT.encode(buffer, value);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.action = C_INT.decode(buffer);
        this.pos = C_POS.decode(buffer);
        this.value = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        TileEntity tile = resolveWorld(Side.SERVER, player).getTileEntity(pos);
        if (!(tile instanceof TileEntityShortRangeTelepad telepad)) {
            return;
        }

        switch (action) {
            case 0 -> telepad.setAddress(value);
            case 1 -> telepad.setTargetAddress(value);
        }
    }
}
