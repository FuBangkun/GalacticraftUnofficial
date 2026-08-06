package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: update cargo rocket status.
 * Replaces {@code PacketSimpleMars.EnumSimplePacketMars.S_UPDATE_CARGO_ROCKET_STATUS}.
 */
public class PacketCargoRocketStatus extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int entityID;

    public PacketCargoRocketStatus() {
        super();
    }

    public PacketCargoRocketStatus(World world, int entityID) {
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
        if (entity instanceof EntityCargoRocket rocket) {
            rocket.statusValid = rocket.checkLaunchValidity();
        }
    }
}
