package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: set entity on fire.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_SET_ENTITY_FIRE}.
 */
public class PacketSetEntityFire extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int entityID;

    public PacketSetEntityFire() {
        super();
    }

    public PacketSetEntityFire(World world, int entityID) {
        super(world);
        this.entityID = entityID;
    }

    public int entityID() {
        return entityID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, entityID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.entityID = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        Entity entity = resolveWorld(Side.SERVER, player).getEntityByID(entityID);
        if (entity instanceof EntityLivingBase living) {
            living.setFire(3);
        }
    }
}
