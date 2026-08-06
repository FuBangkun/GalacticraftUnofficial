package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: update ship Y motion.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_UPDATE_SHIP_MOTION_Y}.
 */
public class PacketShipMotion extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<Boolean> C_BOOL = PacketCodec.BOOLEAN;

    private int entityID;
    private boolean up;

    public PacketShipMotion() {
        super();
    }

    public PacketShipMotion(World world, int entityID, boolean up) {
        super(world);
        this.entityID = entityID;
        this.up = up;
    }

    public int entityID() {
        return entityID;
    }

    public boolean up() {
        return up;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, entityID);
        C_BOOL.encode(buffer, up);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.entityID = C_INT.decode(buffer);
        this.up = C_BOOL.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        Entity entity = resolveWorld(Side.SERVER, player).getEntityByID(entityID);
        if (entity instanceof EntityAutoRocket autoRocket) {
            autoRocket.motionY += up ? 0.02F : -0.02F;
        }
    }
}
