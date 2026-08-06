package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderSpaceStation;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: update space station bounding box.
 */
public class PacketStationBox extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int boundsMinX, boundsMaxX;
    private int boundsMinY, boundsMaxY;
    private int boundsMinZ, boundsMaxZ;

    public PacketStationBox() {
        super();
    }

    public PacketStationBox(World world, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        super(world);
        this.boundsMinX = minX;
        this.boundsMaxX = maxX;
        this.boundsMinY = minY;
        this.boundsMaxY = maxY;
        this.boundsMinZ = minZ;
        this.boundsMaxZ = maxZ;
    }

    public int boundsMinX() {
        return boundsMinX;
    }

    public int boundsMaxX() {
        return boundsMaxX;
    }

    public int boundsMinY() {
        return boundsMinY;
    }

    public int boundsMaxY() {
        return boundsMaxY;
    }

    public int boundsMinZ() {
        return boundsMinZ;
    }

    public int boundsMaxZ() {
        return boundsMaxZ;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, boundsMinX);
        C_INT.encode(buffer, boundsMaxX);
        C_INT.encode(buffer, boundsMinY);
        C_INT.encode(buffer, boundsMaxY);
        C_INT.encode(buffer, boundsMinZ);
        C_INT.encode(buffer, boundsMaxZ);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.boundsMinX = C_INT.decode(buffer);
        this.boundsMaxX = C_INT.decode(buffer);
        this.boundsMinY = C_INT.decode(buffer);
        this.boundsMaxY = C_INT.decode(buffer);
        this.boundsMinZ = C_INT.decode(buffer);
        this.boundsMaxZ = C_INT.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        if (resolveWorld(Side.CLIENT, player).provider instanceof WorldProviderSpaceStation provider) {
            provider.getSpinManager().setSpinBox(boundsMinX, boundsMaxX, boundsMinY, boundsMaxY, boundsMinZ, boundsMaxZ);
        }
    }
}
