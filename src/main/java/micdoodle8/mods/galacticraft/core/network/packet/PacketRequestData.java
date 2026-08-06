package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkProvider;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: request various types of data.
 * Replaces multiple {@code PacketSimple} request types:
 * <ul>
 *   <li>S_REQUEST_OVERWORLD_IMAGE</li>
 *   <li>S_REQUEST_MAP_IMAGE</li>
 *   <li>S_REQUEST_MACHINE_DATA</li>
 *   <li>S_REQUEST_DATA</li>
 * </ul>
 */
public class PacketRequestData extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private Type type;
    private int x, y, z;

    public PacketRequestData() {
        super();
    }

    public PacketRequestData(World world, Type type, int x, int y, int z) {
        super(world);
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public PacketRequestData(World world, Type type) {
        this(world, type, 0, 0, 0);
    }

    public Type requestType() {
        return type;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int z() {
        return z;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, type.ordinal());
        C_INT.encode(buffer, x);
        C_INT.encode(buffer, y);
        C_INT.encode(buffer, z);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.type = Type.values()[C_INT.decode(buffer)];
        this.x = C_INT.decode(buffer);
        this.y = C_INT.decode(buffer);
        this.z = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP emp)) {
            return;
        }

        switch (type) {
            case OVERWORLD_IMAGE -> MapUtil.sendOverworldToClient(emp);
            case MAP_IMAGE -> {
                WorldServer world = emp.server.getWorld(z);
                if (world != null) {
                    MapUtil.sendOrCreateMap(world, x, y, emp);
                }
            }
            case MACHINE_DATA -> {
                World world = resolveWorld(Side.SERVER, player);
                TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
                if (tile instanceof micdoodle8.mods.galacticraft.api.tile.ITileClientUpdates updates) {
                    updates.sendUpdateToClient(emp);
                }
            }
            case GENERIC_DATA -> {
                WorldServer world = emp.server.getWorld(getDimensionID());
                if (world != null) {
                    TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
                    if (tile instanceof INetworkProvider provider) {
                        if (provider.getNetwork() instanceof FluidNetwork network) {
                            network.addUpdate(emp);
                        }
                    }
                }
            }
        }
    }

    public enum Type {
        OVERWORLD_IMAGE, MAP_IMAGE, MACHINE_DATA, GENERIC_DATA
    }
}