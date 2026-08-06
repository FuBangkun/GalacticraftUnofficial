package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

import java.util.UUID;

/**
 * Client → Server: request gear data for a player.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_REQUEST_GEAR_DATA1} / {@code S_REQUEST_GEAR_DATA2}.
 */
public class PacketRequestGearData extends PacketBase {
    private static final PacketCodec<UUID> C_UUID = PacketCodec.UUID;

    /**
     * Gear request type: 1 = normal gear check, 2 = extended gear check
     */
    private int gearType;
    private UUID targetPlayerId;

    public PacketRequestGearData() {
        super();
    }

    public PacketRequestGearData(World world, int gearType, UUID targetPlayerId) {
        super(world);
        this.gearType = gearType;
        this.targetPlayerId = targetPlayerId;
    }

    public int gearType() {
        return gearType;
    }

    public UUID targetPlayerId() {
        return targetPlayerId;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        buffer.writeInt(gearType);
        C_UUID.encode(buffer, targetPlayerId);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.gearType = buffer.readInt();
        this.targetPlayerId = C_UUID.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (targetPlayerId == null) {
            return;
        }
        EntityPlayer otherPlayer = resolveWorld(Side.SERVER, player).getPlayerEntityByUUID(targetPlayerId);
        if (otherPlayer instanceof EntityPlayerMP mp) {
            GCPlayerHandler.checkGear(mp, GCPlayerStats.get(mp), true);
        }
    }
}