package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseConductor;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: update wire bounds (adjacent connections).
 */
public class PacketWireBounds extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private BlockPos pos;

    public PacketWireBounds() {
        super();
    }

    public PacketWireBounds(World world, BlockPos pos) {
        super(world);
        this.pos = pos;
    }

    public BlockPos pos() {
        return pos;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_POS.encode(buffer, pos);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = C_POS.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileBaseConductor conductor) {
            conductor.adjacentConnections = null; // Force refresh
        }
    }
}
