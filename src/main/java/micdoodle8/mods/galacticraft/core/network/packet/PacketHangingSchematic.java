package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.entities.EntityHangingSchematic;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: spawn hanging schematic entity.
 */
public class PacketHangingSchematic extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private BlockPos pos;
    private int entityID;
    private int facing;
    private int type;

    public PacketHangingSchematic() {
        super();
    }

    public PacketHangingSchematic(World world, BlockPos pos, int entityID, int facing, int type) {
        super(world);
        this.pos = pos;
        this.entityID = entityID;
        this.facing = facing;
        this.type = type;
    }

    public BlockPos pos() {
        return pos;
    }

    public int entityID() {
        return entityID;
    }

    public int facing() {
        return facing;
    }

    public int type() {
        return type;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_POS.encode(buffer, pos);
        C_INT.encode(buffer, entityID);
        C_INT.encode(buffer, facing);
        C_INT.encode(buffer, type);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = C_POS.decode(buffer);
        this.entityID = C_INT.decode(buffer);
        this.facing = C_INT.decode(buffer);
        this.type = C_INT.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        EntityHangingSchematic entity = new EntityHangingSchematic(world, pos, EnumFacing.byIndex(facing), type);
        ((WorldClient) world).addEntityToWorld(entityID, entity);
    }
}
