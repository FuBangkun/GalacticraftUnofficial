package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: update oxygen setup validity.
 */
public class PacketOxygenValidity extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Boolean> C_BOOL = PacketCodec.BOOLEAN;

    private boolean valid;

    public PacketOxygenValidity() {
        super();
    }

    public PacketOxygenValidity(World world, boolean valid) {
        super(world);
        this.valid = valid;
    }

    public boolean valid() {
        return valid;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_BOOL.encode(buffer, valid);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.valid = C_BOOL.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        GCPlayerStatsClient.get(player).setOxygenSetupValid(valid);
    }
}
