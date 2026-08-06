package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityGrapple;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: update grapple hook position.
 */
public class PacketGrapplePosition extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<Vector3> C_VEC3 = PacketCodec.VECTOR3;

    private int entityID;
    private Vector3 pos;

    public PacketGrapplePosition() {
        super();
    }

    public PacketGrapplePosition(World world, int entityID, Vector3 pos) {
        super(world);
        this.entityID = entityID;
        this.pos = pos;
    }

    public int entityID() {
        return entityID;
    }

    public Vector3 pos() {
        return pos;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, entityID);
        C_VEC3.encode(buffer, pos);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.entityID = C_INT.decode(buffer);
        this.pos = C_VEC3.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        if (player instanceof EntityPlayerSP) {
            Entity entity = resolveWorld(Side.CLIENT, player).getEntityByID(entityID);
            if (entity instanceof EntityGrapple) {
                entity.setPosition(pos.x, pos.y, pos.z);
            }
        }
    }
}
