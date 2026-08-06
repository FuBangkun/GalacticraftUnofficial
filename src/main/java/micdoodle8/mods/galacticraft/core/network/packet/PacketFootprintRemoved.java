package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.client.FootprintRenderer;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

/**
 * Server → Client: remove footprints at a specific position.
 */
public class PacketFootprintRemoved extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Long> C_LONG = PacketCodec.LONG;
    private static final PacketCodec<BlockVec3> C_VEC3 = PacketCodec.BLOCKVEC3;

    private long chunkKey;
    private BlockVec3 position;

    public PacketFootprintRemoved() {
        super();
    }

    public PacketFootprintRemoved(World world, long chunkKey, BlockVec3 position) {
        super(world);
        this.chunkKey = chunkKey;
        this.position = position;
    }

    public long chunkKey() {
        return chunkKey;
    }

    public BlockVec3 position() {
        return position;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_LONG.encode(buffer, chunkKey);
        C_VEC3.encode(buffer, position);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.chunkKey = C_LONG.decode(buffer);
        this.position = C_VEC3.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        List<Footprint> footprintList = FootprintRenderer.footprints.get(chunkKey);
        if (footprintList == null) {
            return;
        }

        List<Footprint> toRemove = new ArrayList<>();
        for (Footprint footprint : footprintList) {
            if (footprint.position.x > position.x && footprint.position.x < position.x + 1
                    && footprint.position.z > position.z && footprint.position.z < position.z + 1) {
                toRemove.add(footprint);
            }
        }
        if (!toRemove.isEmpty()) {
            footprintList.removeAll(toRemove);
            FootprintRenderer.footprints.put(chunkKey, footprintList);
        }
    }
}
