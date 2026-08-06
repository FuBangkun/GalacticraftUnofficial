package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceGlass;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: update glass colors.
 */
public class PacketGlassRecolor extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int color1, color2, color3;

    public PacketGlassRecolor() {
        super();
    }

    public PacketGlassRecolor(int dimID, int c1, int c2, int c3) {
        super(dimID);
        this.color1 = c1;
        this.color2 = c2;
        this.color3 = c3;
    }

    public int color1() {
        return color1;
    }

    public int color2() {
        return color2;
    }

    public int color3() {
        return color3;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, color1);
        C_INT.encode(buffer, color2);
        C_INT.encode(buffer, color3);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.color1 = C_INT.decode(buffer);
        this.color2 = C_INT.decode(buffer);
        this.color3 = C_INT.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        BlockSpaceGlass.updateGlassColors(color1, color2, color3);
    }
}
