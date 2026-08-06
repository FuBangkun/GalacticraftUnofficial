/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * PacketDynamic is used for updating data for regularly updating Entities and
 * TileEntities. Two types of PacketDynamic: Type 0: the identifier is an Entity
 * ID Type 1: the identifier is a TileEntity's BlockPos
 * <p>
 * <b>Optimization note:</b> This class has been refactored to use index
 * backfilling instead of an intermediate ArrayList + temporary ByteBuf,
 * achieving zero intermediate allocation on the encode path.
 * <p>
 * <b>Thread safety:</b> The {@code world} reference is captured at construction
 * time (on the main thread) so that {@link #encodeInto} does NOT need to call
 * {@code getWorldForID()} on the Netty thread (which would trigger dimension
 * hotloading and can crash during server shutdown).
 */
public class PacketDynamic extends PacketBase {
    /**
     * Captured at construction time to avoid getWorldForID() on Netty thread.
     */
    private final World world;
    private int type;
    private Object identifier;
    /**
     * Retained slice of the parent network buffer. Shares the underlying memory
     * (zero-copy) while holding its own reader/writer indexes. {@link #refCnt()}
     * is incremented on creation and MUST be released after consumption.
     */
    private ByteBuf payloadSlice;

    public PacketDynamic() {
        super();
        this.world = null;
    }

    public PacketDynamic(Entity entity) {
        super(GCDimensionUtil.getDimensionID(entity.world));
        assert entity instanceof IPacketReceiver : "Entity does not implement " + IPacketReceiver.class.getSimpleName();
        this.type = 0;
        this.identifier = entity.getEntityId();
        this.world = entity.world;
    }

    public PacketDynamic(TileEntity tile) {
        super(GCDimensionUtil.getDimensionID(tile.getWorld()));
        assert tile instanceof IPacketReceiver : "TileEntity does not implement " + IPacketReceiver.class.getSimpleName();
        this.type = 1;
        this.identifier = tile.getPos();
        this.world = tile.getWorld();
    }

    public boolean isEmpty() {
        return payloadSlice == null || payloadSlice.readableBytes() == 0;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        buffer.writeInt(this.type);

        switch (this.type) {
            case 0:
                buffer.writeInt((Integer) this.identifier);
                break;
            case 1:
                BlockPos bp = (BlockPos) this.identifier;
                buffer.writeInt(bp.getX());
                buffer.writeInt(bp.getY());
                buffer.writeInt(bp.getZ());
                break;
        }

        // Index backfilling: write placeholder length, encode directly to target
        // buffer, then overwrite the placeholder with actual length.
        // This eliminates the intermediate ArrayList<Object> and temporary ByteBuf.
        int lengthIndex = buffer.writerIndex();
        buffer.writeInt(0);
        int payloadStart = buffer.writerIndex();

        // Use the world captured at construction time - NEVER call getWorldForID()
        // here, as this method runs on the Netty thread and getWorldForID triggers
        // dimension hotloading which crashes if the world isn't loaded.
        World world = this.world;
        if (world == null) {
            return;
        }

        if (this.type == 0) {
            Entity entity = world.getEntityByID((Integer) this.identifier);
            if (entity instanceof IPacketReceiver r) {
                r.encodeTo(buffer);
            }
        } else {
            TileEntity tile = world.getTileEntity((BlockPos) this.identifier);
            if (tile instanceof IPacketReceiver r) {
                r.encodeTo(buffer);
            }
        }

        buffer.setInt(lengthIndex, buffer.writerIndex() - payloadStart);
    }

    @Override
    public void decodeInto(ByteBuf buffer) throws IndexOutOfBoundsException {
        super.decodeInto(buffer);
        this.type = buffer.readInt();
        int length;
        switch (this.type) {
            case 0:
                this.identifier = buffer.readInt();
                length = buffer.readInt();
                break;
            case 1:
                this.identifier = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
                length = buffer.readInt();
                break;
            default:
                throw new IllegalStateException("Unknown PacketDynamic type: " + this.type);
        }

        // Release any previously retained slice before assigning a new one.
        // This prevents leaks when decodeInto() is called multiple times
        // (e.g. when packets are echoed from server back to client).
        if (this.payloadSlice != null) {
            this.payloadSlice.release();
            this.payloadSlice = null;
        }
        // Zero-copy: retain a slice of the parent buffer instead of copying.
        // The retain() call ensures the parent buffer stays alive until we
        // explicitly release this slice.
        if (length > 0) {
            try {
                this.payloadSlice = buffer.readRetainedSlice(length);
            } catch (Exception e) {
                Galacticraft.LOGGER.error("Failed to read payload slice (length {}) in PacketDynamic type {} at {}",
                        length, this.type, this.identifier, e);
            }
        }
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        this.handleData(Side.CLIENT, player);
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        this.handleData(Side.SERVER, player);
    }

    private void handleData(Side side, EntityPlayer player) {
        try {
            // Guard against null slice (e.g. truncated packet where decodeInto
            // failed before allocating payloadSlice).
            if (this.payloadSlice == null) {
                return;
            }

            World world = resolveWorld(side, player);

            switch (this.type) {
                case 0:
                    Entity entity = world.getEntityByID((Integer) this.identifier);

                    if (entity instanceof IPacketReceiver r) {
                        if (this.payloadSlice.readableBytes() > 0) {
                            r.decodeFrom(this.payloadSlice);
                        }

                        // Treat any packet received by a server from a client as an
                        // update request specifically to that client
                        if (side == Side.SERVER && player instanceof EntityPlayerMP mp) {
                            Galacticraft.packetPipeline.sendTo(new PacketDynamic(entity), mp);
                        }
                    }
                    break;

                case 1:
                    BlockPos bp = (BlockPos) this.identifier;
                    if (world.isBlockLoaded(bp, false)) {
                        TileEntity tile = world.getTileEntity(bp);

                        if (tile instanceof IPacketReceiver r) {
                            if (this.payloadSlice.readableBytes() > 0) {
                                r.decodeFrom(this.payloadSlice);
                            }

                            // Treat any packet received by a server from a client
                            // as an update request specifically to that client
                            if (side == Side.SERVER && player instanceof EntityPlayerMP mp) {
                                Galacticraft.packetPipeline.sendTo(new PacketDynamic(tile), mp);
                            }
                        }
                    }
                    break;
            }
        } catch (Exception e) {
            Galacticraft.LOGGER.error("Error handling PacketDynamic type {} at {} on {}",
                    this.type, this.identifier, side, e);
        } finally {
            // Release the retained slice to prevent memory leak.
            // Guard with refCnt() > 0 to avoid IllegalReferenceCountException if
            // the parent buffer was already released.
            // Null out the reference after release to prevent double-release if
            // handleData is invoked again on the same packet instance.
            if (this.payloadSlice != null) {
                if (this.payloadSlice.refCnt() > 0) {
                    this.payloadSlice.release();
                }
                this.payloadSlice = null;
            }
        }
    }

    /**
     * Resolve the correct World for this packet's dimension.
     * Prefers the world captured at construction time (for outgoing packets).
     */
    @Override
    protected World resolveWorld(Side side, EntityPlayer player) {
        if (this.world != null) {
            return this.world;
        }
        return super.resolveWorld(side, player);
    }
}
