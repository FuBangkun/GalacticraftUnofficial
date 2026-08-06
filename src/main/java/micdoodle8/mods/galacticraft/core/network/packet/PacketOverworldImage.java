package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;

/**
 * Server → Client: send overworld map image chunk.
 */
public class PacketOverworldImage extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int cx, cz;
    private byte[] imageData;

    public PacketOverworldImage() {
        super();
    }

    public PacketOverworldImage(int dimID, int cx, int cz, byte[] imageData) {
        super(dimID);
        this.cx = cx;
        this.cz = cz;
        this.imageData = imageData;
    }

    public int cx() {
        return cx;
    }

    public int cz() {
        return cz;
    }

    public byte[] imageData() {
        return imageData;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, cx);
        C_INT.encode(buffer, cz);
        buffer.writeInt(imageData.length);
        buffer.writeBytes(imageData);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.cx = C_INT.decode(buffer);
        this.cz = C_INT.decode(buffer);
        int length = buffer.readInt();
        this.imageData = new byte[length];
        buffer.readBytes(imageData);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        try {
            MapUtil.receiveOverworldImageCompressed(cx, cz, imageData);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
