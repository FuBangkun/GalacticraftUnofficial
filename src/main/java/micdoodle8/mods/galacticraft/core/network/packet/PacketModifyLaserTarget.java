package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: modify laser turret target list.
 * Replaces {@code PacketSimpleVenus.EnumSimplePacketVenus.S_MODIFY_LASER_TARGET}.
 *
 * <p>Action types:
 * <ul>
 *   <li>0: add player</li>
 *   <li>1: add entity</li>
 *   <li>2: remove player</li>
 *   <li>3: remove entity</li>
 * </ul>
 */
public class PacketModifyLaserTarget extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private int action;
    private BlockPos pos;
    private String name;

    public PacketModifyLaserTarget() {
        super();
    }

    public PacketModifyLaserTarget(World world, int action, BlockPos pos, String name) {
        super(world);
        this.action = action;
        this.pos = pos;
        this.name = name;
    }

    public int action() {
        return action;
    }

    public BlockPos pos() {
        return pos;
    }

    public String name() {
        return name;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, action);
        C_POS.encode(buffer, pos);
        C_STR.encode(buffer, name);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.action = C_INT.decode(buffer);
        this.pos = C_POS.decode(buffer);
        this.name = C_STR.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        TileEntity tile = resolveWorld(Side.SERVER, player).getTileEntity(pos);
        if (!(tile instanceof TileEntityLaserTurret turret)) {
            return;
        }

        switch (action) {
            case 0 -> turret.addPlayer(name);
            case 1 -> turret.addEntity(new ResourceLocation(name));
            case 2 -> turret.removePlayer(name);
            case 3 -> turret.removeEntity(new ResourceLocation(name));
        }
    }
}
