package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * Server → Client: update telemetry data.
 */
public class PacketTelemetryUpdate extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private BlockPos pos;
    private String name;
    private int data0, data1, data2, data3, data4;
    private String uuid;

    public PacketTelemetryUpdate() {
        super();
    }

    public PacketTelemetryUpdate(World world, BlockPos pos, String name, int d0, int d1, int d2, int d3, int d4, String uuid) {
        super(world);
        this.pos = pos;
        this.name = name;
        this.data0 = d0;
        this.data1 = d1;
        this.data2 = d2;
        this.data3 = d3;
        this.data4 = d4;
        this.uuid = uuid;
    }

    public BlockPos pos() {
        return pos;
    }

    public String name() {
        return name;
    }

    public int[] data() {
        return new int[]{data0, data1, data2, data3, data4};
    }

    public String uuid() {
        return uuid;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_POS.encode(buffer, pos);
        C_STR.encode(buffer, name);
        C_INT.encode(buffer, data0);
        C_INT.encode(buffer, data1);
        C_INT.encode(buffer, data2);
        C_INT.encode(buffer, data3);
        C_INT.encode(buffer, data4);
        C_STR.encode(buffer, uuid);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = C_POS.decode(buffer);
        this.name = C_STR.decode(buffer);
        this.data0 = C_INT.decode(buffer);
        this.data1 = C_INT.decode(buffer);
        this.data2 = C_INT.decode(buffer);
        this.data3 = C_INT.decode(buffer);
        this.data4 = C_INT.decode(buffer);
        this.uuid = C_STR.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityTelemetry telemetry) {
            telemetry.receiveUpdate(this);
        }
    }

    /**
     * Helper to convert to List<Object> for backward compatibility.
     */
    public List<Object> toList() {
        List<Object> list = new java.util.ArrayList<>(8);
        list.add(pos);
        list.add(name);
        list.add(data0);
        list.add(data1);
        list.add(data2);
        list.add(data3);
        list.add(data4);
        list.add(uuid);
        return list;
    }
}
