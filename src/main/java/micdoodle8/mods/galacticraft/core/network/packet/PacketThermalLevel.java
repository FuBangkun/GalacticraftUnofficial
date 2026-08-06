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
 * Server → Client: update thermal level.
 */
public class PacketThermalLevel extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<Boolean> C_BOOL = PacketCodec.BOOLEAN;

    private int thermalLevel;
    private boolean normalising;

    public PacketThermalLevel() {
        super();
    }

    public PacketThermalLevel(World world, int thermalLevel, boolean normalising) {
        super(world);
        this.thermalLevel = thermalLevel;
        this.normalising = normalising;
    }

    public int thermalLevel() {
        return thermalLevel;
    }

    public boolean normalising() {
        return normalising;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, thermalLevel);
        C_BOOL.encode(buffer, normalising);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.thermalLevel = C_INT.decode(buffer);
        this.normalising = C_BOOL.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        stats.setThermalLevel(thermalLevel);
        stats.setThermalLevelNormalising(normalising);
    }
}
