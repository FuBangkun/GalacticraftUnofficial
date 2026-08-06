package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.entities.IControllableEntity;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Client → Server: control entity (press key).
 * Replaces {@code PacketSimple.EnumSimplePacket.S_CONTROL_ENTITY}.
 */
public class PacketEntityControl extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int keyCode;

    public PacketEntityControl() {
        super();
    }

    public PacketEntityControl(World world, int keyCode) {
        super(world);
        this.keyCode = keyCode;
    }

    public int keyCode() {
        return keyCode;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, keyCode);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.keyCode = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (player.getRidingEntity() instanceof IControllableEntity controllable) {
            controllable.pressKey(keyCode);
        }
    }
}
