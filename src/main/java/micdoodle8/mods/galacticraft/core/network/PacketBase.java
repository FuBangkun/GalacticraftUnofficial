package micdoodle8.mods.galacticraft.core.network;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.util.DimensionLookup;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Base class for strongly-typed packets. Each subclass has compile-time-known
 * fields, eliminating {@code Object[]} boxing.
 * <p>
 */
public abstract class PacketBase implements IPacket {
    public static final int INVALID_DIMENSION_ID = Integer.MIN_VALUE + 12;
    private int dimensionID;

    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    protected PacketBase() {
        this.dimensionID = INVALID_DIMENSION_ID;
    }

    protected PacketBase(int dimensionID) {
        this.dimensionID = dimensionID;
    }

    protected PacketBase(World world) {
        this.dimensionID = GCDimensionUtil.getDimensionID(world);
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        if (dimensionID == INVALID_DIMENSION_ID) {
            throw new IllegalStateException("Invalid Dimension ID! [GC]");
        }
        buffer.writeInt(this.dimensionID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        this.dimensionID = buffer.readInt();
    }

    @Override
    public int getDimensionID() {
        return dimensionID;
    }

    /**
     * Resolve the correct World for this packet's dimension.
     * Uses dimension ID lookup to avoid player.world being stale
     * if the player changed dimensions between send and receive.
     * Falls back to player.world if dimension lookup fails.
     */
    protected World resolveWorld(Side side, EntityPlayer player) {
        int dimID = getDimensionID();
        if (dimID != INVALID_DIMENSION_ID) {
            if (side == Side.CLIENT) {
                World clientWorld = DimensionLookup.getWorldForDimensionClient(dimID);
                if (clientWorld != null) {
                    return clientWorld;
                }
            }
            World resolved = DimensionLookup.getWorldForDimensionServer(dimID);
            if (resolved != null) {
                return resolved;
            }
        }
        return player.world;
    }
}