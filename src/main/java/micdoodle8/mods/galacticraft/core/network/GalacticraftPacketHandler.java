/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import com.google.common.collect.ImmutableMap;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import micdoodle8.mods.galacticraft.core.util.GCServerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Netty handler that receives packets and queues them for main-thread processing.
 * <p>
 * Uses {@link ConcurrentLinkedQueue} for thread-safe enqueue (Netty thread) and
 * dequeue (main thread). Player reference is stored as a {@link WeakReference}
 * to avoid preventing GC of offline players.
 */
@Sharable
public class GalacticraftPacketHandler extends SimpleChannelInboundHandler<IPacket> {

    private final Map<Side, Map<Integer, Queue<PlayerPacketEntry>>> packetMap;

    public GalacticraftPacketHandler() {
        Map<Side, Map<Integer, Queue<PlayerPacketEntry>>> map = new EnumMap<>(Side.class);
        for (Side side : Side.values()) {
            map.put(side, new ConcurrentHashMap<>());
        }
        this.packetMap = ImmutableMap.copyOf(map);

        if (GCServerUtil.getEffectiveSide() == Side.CLIENT) {
            TickHandlerClient.addPacketHandler(this);
        }
        TickHandlerServer.addPacketHandler(this);
    }

    public void unload(World world) {
        Side side = world.isRemote ? Side.CLIENT : Side.SERVER;
        int dimId = GCDimensionUtil.getDimensionID(world);
        Queue<PlayerPacketEntry> queue = getQueue(side, dimId);
        if (queue != null) {
            queue.clear();
        }
    }

    public void tick(World world) {
        Side side = world.isRemote ? Side.CLIENT : Side.SERVER;
        int dimID = GCDimensionUtil.getDimensionID(world);
        Queue<PlayerPacketEntry> queue = getQueue(side, dimID);
        if (queue == null) {
            return;
        }

        PlayerPacketEntry entry;
        while ((entry = queue.poll()) != null) {
            EntityPlayer player = entry.playerRef.get();
            if (player == null) {
                continue; // Player has disconnected, skip
            }

            try {
                switch (side) {
                    case CLIENT -> entry.packet.handleClientSide(player);
                    case SERVER -> entry.packet.handleServerSide(player);
                }
            } catch (Exception e) {
                Galacticraft.LOGGER.error("Error handling packet {} for player {}",
                        entry.packet.getClass().getSimpleName(), player.getName(), e);
            }
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, IPacket msg) {
        INetHandler netHandler = ctx.channel().attr(NetworkRegistry.NET_HANDLER).get();
        Side side = ctx.channel().attr(NetworkRegistry.CHANNEL_SOURCE).get();
        EntityPlayer player = Galacticraft.proxy.getPlayerFromNetHandler(netHandler);

        if (player == null || side == null) {
            return;
        }

        int dimID = msg.getDimensionID();
        if (dimID == PacketBase.INVALID_DIMENSION_ID) {
            Galacticraft.LOGGER.warn("Packet {} has invalid dimension ID - packet will be silently dropped. Check that decodeInto() calls readDimension().",
                    msg.getClass().getSimpleName());
            return;
        }

        getQueue(side, dimID).add(new PlayerPacketEntry(msg, player));
    }

    private Queue<PlayerPacketEntry> getQueue(Side side, int dimID) {
        return packetMap.get(side).computeIfAbsent(dimID, k -> new ConcurrentLinkedQueue<>());
    }

    /**
     * Entry combining a packet with a weak reference to its target player.
     * Using WeakReference prevents memory leaks when players disconnect
     * before their queued packets are processed.
     */
    private record PlayerPacketEntry(IPacket packet, WeakReference<EntityPlayer> playerRef) {
        PlayerPacketEntry(IPacket packet, EntityPlayer player) {
            this(packet, new WeakReference<>(player));
        }
    }
}