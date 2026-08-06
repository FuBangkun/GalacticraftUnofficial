package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;

/**
 * Server → Client: update player stats.
 */
public class PacketPlayerStats extends PacketBase implements IPacket.Clientbound {
    private int buildFlags;
    private Object[] miscStats;

    public PacketPlayerStats() {
        super();
    }

    public PacketPlayerStats(int dimensionID, int buildFlags, Object[] miscStats) {
        super(dimensionID);
        this.buildFlags = buildFlags;
        this.miscStats = miscStats;
    }

    public int buildFlags() {
        return buildFlags;
    }

    public Object[] miscStats() {
        return miscStats;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        buffer.writeInt(buildFlags);
        // Write misc stats as Object[] for compatibility
        buffer.writeInt(miscStats.length);
        for (Object obj : miscStats) {
            if (obj instanceof Integer i) {
                buffer.writeByte(0); // type marker
                buffer.writeInt(i);
            } else if (obj instanceof String s) {
                buffer.writeByte(1);
                net.minecraftforge.fml.common.network.ByteBufUtils.writeUTF8String(buffer, s);
            }
        }
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.buildFlags = buffer.readInt();
        int size = buffer.readInt();
        this.miscStats = new Object[size];
        for (int i = 0; i < size; i++) {
            byte type = buffer.readByte();
            switch (type) {
                case 0 -> miscStats[i] = buffer.readInt();
                case 1 -> miscStats[i] = net.minecraftforge.fml.common.network.ByteBufUtils.readUTF8String(buffer);
                default -> miscStats[i] = null;
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        stats.setBuildFlags(buildFlags);
        // Convert Object[] to List<Object> for BlockPanelLighting.updateClient
        BlockPanelLighting.updateClient(Arrays.asList(miscStats));
    }
}
