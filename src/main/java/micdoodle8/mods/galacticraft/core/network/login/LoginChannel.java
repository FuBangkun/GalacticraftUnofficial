/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network.login;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.packet.PacketConfigOverride;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLEventChannel;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Thin dispatcher for the login-phase {@code galacticraft:config} channel.
 * <p>
 * This channel is independent of the main {@code galacticraft:main} channel and
 * is reliable during the handshake phase, before the player has fully joined.
 * Each packet on this channel has the wire format:
 * <pre>
 *   [byte packetId] [packet-specific data] [int signature = 3519]
 * </pre>
 * This class only handles (de)serialization and dispatch; all business logic
 * lives in the individual packet classes in this package.
 */
public class LoginChannel {
    public static final String CHANNEL = "galacticraft:config";
    public static FMLEventChannel bus;

    private static final int SIGNATURE = 3519;

    private static final byte ID_DIM_LIST = 101;
    private static final byte ID_SS_LIST = 102;
    private static final byte ID_CONFIG = 103;

    /** Minimal contract for packets sent on the login channel. */
    public interface LoginPacket {
        void encodeInto(ByteBuf buffer);
    }

    // ---- Outbound ----

    public static FMLProxyPacket createDimPacket(Integer[] dims) {
        return wrap(ID_DIM_LIST, new PacketDimensionList(toPrimitive(dims)));
    }

    public static FMLProxyPacket createSSPacket(Integer[] dims) {
        return wrap(ID_SS_LIST, new PacketSpaceStationList(toPrimitive(dims)));
    }

    public static FMLProxyPacket createConfigPacket(PacketConfigOverride packet) {
        return wrap(ID_CONFIG, packet::encodeInto);
    }

    private static FMLProxyPacket wrap(byte id, LoginPacket packet) {
        PacketBuffer payload = new PacketBuffer(Unpooled.buffer());
        payload.writeByte(id);
        packet.encodeInto(payload);
        payload.writeInt(SIGNATURE);
        return new FMLProxyPacket(payload, CHANNEL);
    }

    // ---- Inbound ----

    public void handle(ByteBuf payload, EntityPlayer player) {
        int packetId = payload.readByte();
        switch (packetId) {
            case ID_DIM_LIST -> {
                PacketDimensionList packet = new PacketDimensionList();
                packet.decodeInto(payload);
                packet.handleClientSide(player);
            }
            case ID_SS_LIST -> {
                PacketSpaceStationList packet = new PacketSpaceStationList();
                packet.decodeInto(payload);
                packet.handleClientSide(player);
            }
            case ID_CONFIG -> {
                PacketConfigOverride packet = new PacketConfigOverride();
                packet.decodeInto(payload);
                packet.handleClientSide(player);
            }
            default -> Galacticraft.LOGGER.warn("Unknown login packet ID: {}", packetId);
        }
        verifySignature(payload, packetId);
    }

    private void verifySignature(ByteBuf payload, int packetId) {
        if (payload.readableBytes() < 4 || payload.readInt() != SIGNATURE) {
            Galacticraft.LOGGER.error("Login packet {} signature mismatch - "
                    + "client/server Galacticraft versions may differ", packetId);
        }
    }

    // ---- Event subscriptions ----

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onClientPacket(FMLNetworkEvent.ClientCustomPacketEvent event) {
        dispatch(event.getPacket(), Minecraft.getMinecraft().player);
    }

    @SubscribeEvent
    public void onServerPacket(FMLNetworkEvent.ServerCustomPacketEvent event) {
        dispatch(event.getPacket(), ((NetHandlerPlayServer) event.getHandler()).player);
    }

    private void dispatch(FMLProxyPacket packet, EntityPlayer player) {
        if (packet == null || packet.payload() == null) {
            Galacticraft.LOGGER.error("Empty packet on channel {}", CHANNEL);
            return;
        }
        try {
            handle(packet.payload(), player);
        } catch (Exception e) {
            Galacticraft.LOGGER.error("Error handling login packet on channel {}", CHANNEL, e);
        }
    }

    // ---- Util ----

    private static int[] toPrimitive(Integer[] boxed) {
        int[] result = new int[boxed.length];
        for (int i = 0; i < boxed.length; i++) {
            result[i] = boxed[i];
        }
        return result;
    }
}
