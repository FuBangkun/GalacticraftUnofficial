package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Server → Client: update remaining air for a specific player.
 */
public class PacketAirRemaining extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private int airRemaining1;
    private int airRemaining2;
    private String playerName;

    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    public PacketAirRemaining() {
        super();
    }

    public PacketAirRemaining(int dimensionID, int air1, int air2, String name) {
        super(dimensionID);
        this.airRemaining1 = air1;
        this.airRemaining2 = air2;
        this.playerName = name;
    }

    public PacketAirRemaining(World world, int air1, int air2, String name) {
        super(world);
        this.airRemaining1 = air1;
        this.airRemaining2 = air2;
        this.playerName = name;
    }

    public int airRemaining1() {
        return airRemaining1;
    }

    public int airRemaining2() {
        return airRemaining2;
    }

    public String playerName() {
        return playerName;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, airRemaining1);
        C_INT.encode(buffer, airRemaining2);
        C_STR.encode(buffer, playerName);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.airRemaining1 = C_INT.decode(buffer);
        this.airRemaining2 = C_INT.decode(buffer);
        this.playerName = C_STR.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        if (playerName.equals(PlayerUtil.getName(player))) {
            TickHandlerClient.airRemaining = airRemaining1;
            TickHandlerClient.airRemaining2 = airRemaining2;
        }
    }
}
