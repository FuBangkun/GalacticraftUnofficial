package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Client → Server: update ship yaw and pitch.
 */
public class PacketShipRotation extends PacketBase implements IPacket.Serverbound {
    private float yaw;
    private float pitch;

    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    public PacketShipRotation() {
        super();
    }

    public PacketShipRotation(int dimensionID, float yaw, float pitch) {
        super(dimensionID);
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public PacketShipRotation(World world, float yaw, float pitch) {
        super(world);
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public float yaw() {
        return yaw;
    }

    public float pitch() {
        return pitch;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        buffer.writeFloat(yaw);
        buffer.writeFloat(pitch);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.yaw = buffer.readFloat();
        this.pitch = buffer.readFloat();
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (player.getRidingEntity() instanceof EntitySpaceshipBase ship) {
            ship.rotationYaw = yaw;
            ship.rotationPitch = pitch;
        }
    }
}
