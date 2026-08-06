package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.tile.ITileClientUpdates;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Server → Client: update machine tile entity data.
 */
public class PacketMachineData extends PacketBase implements IPacket.Clientbound {
    private BlockPos pos;
    private int[] data;

    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    public PacketMachineData() {
        super();
    }

    public PacketMachineData(int dimensionID, BlockPos pos, int[] data) {
        super(dimensionID);
        this.pos = pos;
        this.data = data;
    }

    public PacketMachineData(World world, BlockPos pos, int[] data) {
        super(world);
        this.pos = pos;
        this.data = data;
    }

    public BlockPos pos() {
        return pos;
    }

    public int[] data() {
        return data;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        NetworkUtil.writeBlockPos(buffer, pos);
        NetworkUtil.writeIntArray(buffer, data);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = NetworkUtil.readBlockPos(buffer);
        this.data = NetworkUtil.readIntArray(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        if (world == null) {
            return;
        }
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof ITileClientUpdates) {
            ((ITileClientUpdates) tile).updateClient(this.data);
        }
    }
}
