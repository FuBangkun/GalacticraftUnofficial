package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.client.fx.ParticleSparks;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: spawn spark particles at a position.
 */
public class PacketSparkParticles extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private BlockPos pos;

    public PacketSparkParticles() {
        super();
    }

    public PacketSparkParticles(World world, BlockPos pos) {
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
        Minecraft mc = Minecraft.getMinecraft();
        for (int i = 0; i < 4; i++) {
            if (mc.getRenderViewEntity() != null && mc.effectRenderer != null && mc.world != null) {
                mc.effectRenderer.addEffect(new ParticleSparks(mc.world,
                        pos.getX() - 0.15 + 0.5, pos.getY() + 1.2, pos.getZ() + 0.15 + 0.5,
                        mc.world.rand.nextDouble() / 20 - mc.world.rand.nextDouble() / 20,
                        mc.world.rand.nextDouble() / 20 - mc.world.rand.nextDouble() / 20));
            }
        }
    }
}
