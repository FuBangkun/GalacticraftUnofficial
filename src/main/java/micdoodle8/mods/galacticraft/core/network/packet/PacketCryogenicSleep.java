package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: enter cryogenic sleep.
 */
public class PacketCryogenicSleep extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private BlockPos pos;

    public PacketCryogenicSleep() {
        super();
    }

    public PacketCryogenicSleep(World world, BlockPos pos) {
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
        TileEntity tile = resolveWorld(Side.CLIENT, player).getTileEntity(pos);
        if (tile instanceof TileEntityCryogenicChamber chamber) {
            chamber.sleepInBedAt(player, pos.getX(), pos.getY(), pos.getZ());
        }
    }
}
