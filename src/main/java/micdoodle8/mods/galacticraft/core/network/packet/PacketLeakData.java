package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: send oxygen sealer leak data.
 */
public class PacketLeakData extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private BlockPos pos;
    private int[] leakData;

    public PacketLeakData() {
        super();
    }

    public PacketLeakData(World world, BlockPos pos, int[] leakData) {
        super(world);
        this.pos = pos;
        this.leakData = leakData;
    }

    public PacketLeakData(World world, BlockPos pos, Integer[] leakData) {
        super(world);
        this.pos = pos;
        this.leakData = new int[leakData.length];
        for (int i = 0; i < leakData.length; i++) {
            this.leakData[i] = leakData[i];
        }
    }

    public BlockPos pos() {
        return pos;
    }

    public int[] leakData() {
        return leakData;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_POS.encode(buffer, pos);
        NetworkUtil.writeIntArray(buffer, leakData);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = C_POS.decode(buffer);
        this.leakData = NetworkUtil.readIntArray(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityOxygenSealer sealer) {
            // Convert int[] to List<Object> for updateClient compatibility
            java.util.List<Object> data = new java.util.ArrayList<>();
            data.add(pos);
            for (int i : leakData) {
                data.add(i);
            }
            sealer.updateClient(data);
        }
    }
}
