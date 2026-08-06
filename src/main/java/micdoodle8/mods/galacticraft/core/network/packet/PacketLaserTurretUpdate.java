package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: update laser turret settings.
 * Replaces {@code PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI}.
 *
 * <p>Action types:
 * <ul>
 *   <li>0: toggle blacklist mode</li>
 *   <li>1: toggle target meteors</li>
 *   <li>2: toggle always ignore space race</li>
 *   <li>3: set priority closest</li>
 *   <li>4: set priority the lowest health</li>
 *   <li>5: set priority the highest health</li>
 * </ul>
 */
public class PacketLaserTurretUpdate extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private int action;
    private BlockPos pos;
    private int value;

    public PacketLaserTurretUpdate() {
        super();
    }

    public PacketLaserTurretUpdate(World world, int action, BlockPos pos, int value) {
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
        if (!(tile instanceof TileEntityLaserTurret turret)) {
            return;
        }

        switch (action) {
            case 0 -> turret.blacklistMode = value != 0;
            case 1 -> turret.targetMeteors = value != 0;
            case 2 -> turret.alwaysIgnoreSpaceRace = value != 0;
            case 3 -> turret.priorityClosest = value;
            case 4 -> turret.priorityLowestHealth = value;
            case 5 -> turret.priorityHighestHealth = value;
        }
    }
}
