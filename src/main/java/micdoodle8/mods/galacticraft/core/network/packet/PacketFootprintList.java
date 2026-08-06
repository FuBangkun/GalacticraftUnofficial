package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.client.FootprintRenderer;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

/**
 * Server → Client: update footprint list for a chunk.
 */
public class PacketFootprintList extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Long> C_LONG = PacketCodec.LONG;

    private long chunkKey;
    private Footprint[] footprints;

    public PacketFootprintList() {
        super();
    }

    public PacketFootprintList(World world, long chunkKey, Footprint[] footprints) {
        super(world);
        this.chunkKey = chunkKey;
        this.footprints = footprints;
    }

    public long chunkKey() {
        return chunkKey;
    }

    public Footprint[] footprints() {
        return footprints;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_LONG.encode(buffer, chunkKey);
        NetworkUtil.writeFootprintArray(buffer, footprints);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.chunkKey = C_LONG.decode(buffer);
        this.footprints = NetworkUtil.readFootprintArray(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        // Filter out the player's own footprints (they already know about them)
        String playerName = PlayerUtil.getName(player);
        List<Footprint> filtered = new ArrayList<>();
        for (Footprint footprint : footprints) {
            if (!footprint.owner.equals(playerName)) {
                filtered.add(footprint);
            }
        }
        FootprintRenderer.setFootprints(chunkKey, filtered);
    }
}
