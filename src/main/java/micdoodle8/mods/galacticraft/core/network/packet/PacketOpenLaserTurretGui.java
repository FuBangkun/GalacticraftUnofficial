package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: open laser turret GUI.
 * Replaces {@code PacketSimpleVenus.EnumSimplePacketVenus.S_OPEN_LASER_TURRET_GUI}.
 */
public class PacketOpenLaserTurretGui extends PacketBase {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private BlockPos pos;

    public PacketOpenLaserTurretGui() {
        super();
    }

    public PacketOpenLaserTurretGui(World world, BlockPos pos) {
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

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        player.openGui(Galacticraft.instance, PlanetsGuiIds.MACHINE_VENUS, resolveWorld(Side.SERVER, player), pos.getX(), pos.getY(), pos.getZ());
    }
}
