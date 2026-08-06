/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.packet.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.FMLEmbeddedChannel;
import net.minecraftforge.fml.common.network.FMLIndexedMessageToMessageCodec;
import net.minecraftforge.fml.common.network.FMLOutboundHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;

import java.util.EnumMap;
import java.util.List;

public class GalacticraftChannelHandler extends FMLIndexedMessageToMessageCodec<IPacket> {
    /**
     * Packet class registry. The list index + 1 is the on-wire discriminator ID.
     * <p>
     * WARNING: The order of this list IS the network protocol. Never reorder
     * or insert entries in the middle — only append to the end. Changing any
     * existing index breaks compatibility with older clients / servers.
     */
    private static final List<Class<? extends IPacket>> PACKET_REGISTRY = List.of(
            PacketRotateRocket.class,           // 1
            PacketDynamic.class,                // 2
            PacketFluidNetworkUpdate.class,     // 3
            PacketEntityUpdate.class,           // 4
            PacketDynamicInventory.class,       // 5
            PacketAirRemaining.class,           // 6
            PacketGearSlotUpdate.class,         // 7
            PacketSpaceStationList.class,       // 8
            PacketPlanetsList.class,            // 9
            PacketConfigOverride.class,         // 10
            PacketMachineData.class,            // 11
            PacketIgniteRocket.class,           // 12
            PacketShipRotation.class,           // 13
            PacketWakePlayer.class,             // 14
            PacketLaunchControllerUpdate.class, // 15
            PacketCargoRocketStatus.class,      // 16
            PacketSwitchLaunchControllerGui.class, // 17
            PacketOpenCargoRocketGui.class,     // 18
            PacketOpenLaunchControllerGui.class,// 19
            PacketCryogenicSleep.class,         // 20
            PacketTelepadSend.class,            // 21
            PacketGrapplePosition.class,        // 22
            PacketTelepadUpdate.class,          // 23
            PacketLaserTurretUpdate.class,      // 24
            PacketOpenLaserTurretGui.class,     // 25
            PacketModifyLaserTarget.class,      // 26
            PacketStationSpin.class,            // 27
            PacketStationData.class,            // 28
            PacketStationBox.class,             // 29
            PacketFootprintList.class,          // 30
            PacketFootprintRemoved.class,       // 31
            PacketPlayerStats.class,            // 32
            PacketThermalLevel.class,           // 33
            PacketOxygenValidity.class,         // 34
            PacketResetThirdPerson.class,       // 35
            PacketDimensionList.class,          // 36
            PacketSchematicList.class,          // 37
            PacketDisableableButton.class,      // 38
            PacketAdvancedGuiClick.class,       // 39
            PacketTelemetryUpdate.class,        // 40
            PacketGlassRecolor.class,           // 41
            PacketSparkParticles.class,         // 42
            PacketWireBounds.class,             // 43
            PacketRecolorPipe.class,            // 44
            PacketCloseGui.class,               // 45
            PacketParaChestGui.class,           // 46
            PacketLeakData.class,               // 47
            PacketHangingSchematic.class,       // 48
            PacketRocketControls.class,         // 49
            PacketTeleportEntity.class,         // 50
            PacketSchematicPage.class,          // 51
            PacketEntityControl.class,          // 52
            PacketNoClip.class,                 // 53
            PacketSetEntityFire.class,          // 54
            PacketOpenFuelGui.class,            // 55
            PacketShipMotion.class,             // 56
            PacketBindSpaceStation.class,       // 57
            PacketRenameSpaceStation.class,     // 58
            PacketUnlockSchematic.class,        // 59
            PacketExtendedInventory.class,      // 60
            PacketSpaceRaceData.class,          // 61
            PacketAddSchematic.class,           // 62
            PacketSpaceRaceGui.class,           // 63
            PacketJoinRaceGui.class,            // 64
            PacketOverworldImage.class,         // 65
            PacketPlayerSkin.class,             // 66
            PacketRequestData.class,            // 67
            PacketStationClientId.class,        // 68
            PacketBuildFlags.class,             // 69
            PacketRequestSkin.class,            // 70
            PacketRequestFlagData.class,        // 71
            PacketContainerSlotRefresh.class,   // 72
            PacketUpdateChecklist.class,        // 73
            PacketStartSpaceRace.class,         // 74
            PacketInviteRacePlayer.class,       // 75
            PacketRemoveRacePlayer.class,       // 76
            PacketAddRacePlayer.class,          // 77
            PacketRequestGearData.class,        // 78
            PacketCompleteCBodyHandshake.class, // 79
            PacketUpdateSpaceStationData.class, // 80
            PacketGetCelestialBodyList.class    // 81
    );
    private EnumMap<Side, FMLEmbeddedChannel> channels;

    private GalacticraftChannelHandler() {
        for (int i = 0; i < PACKET_REGISTRY.size(); i++) {
            this.addDiscriminator(i + 1, PACKET_REGISTRY.get(i));
        }
    }

    public static GalacticraftChannelHandler init() {
        GalacticraftChannelHandler channelHandler = new GalacticraftChannelHandler();
        channelHandler.channels = NetworkRegistry.INSTANCE.newChannel("galacticraft:main", channelHandler, new GalacticraftPacketHandler());
        return channelHandler;
    }

    @Override
    public void encodeInto(ChannelHandlerContext ctx, IPacket msg, ByteBuf target) {
        msg.encodeInto(target);
    }

    @Override
    public void decodeInto(ChannelHandlerContext ctx, ByteBuf source, IPacket msg) {
        try {
            msg.decodeInto(source);
        } catch (IndexOutOfBoundsException ex) {
            Galacticraft.LOGGER.error("Incomplete Galacticraft entity packet: dimension {}", msg.getDimensionID());
        }
    }

    /**
     * Send this message to everyone. <p> Adapted from CPW's code in
     * cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
     *
     * @param message The message to send
     */
    public void sendToAll(IPacket message) {
        this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALL);
        this.channels.get(Side.SERVER).writeOutbound(message);
    }

    /**
     * Send this message to the specified player. <p> Adapted from CPW's code
     * in cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
     *
     * @param message The message to send
     * @param player  The player to send it to
     */
    public void sendTo(IPacket message, EntityPlayerMP player) {
        this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
        this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(player);
        this.channels.get(Side.SERVER).writeOutbound(message);
    }

    /**
     * Send this message to everyone within a certain range of a point. <p>
     * Adapted from CPW's code in
     * cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
     *
     * @param message The message to send
     * @param point   The
     *                {@link net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint}
     *                around which to send
     */
    public void sendToAllAround(IPacket message, NetworkRegistry.TargetPoint point) {
        try {
            this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALLAROUNDPOINT);
            this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(point);
            this.channels.get(Side.SERVER).writeOutbound(message);
        } catch (Exception e) {
            Galacticraft.LOGGER.error("Forge error when sending network packet to nearby players - this is not a Galacticraft bug, does another mod make fake players?");
            e.printStackTrace();
        }
    }

    /**
     * Send this message to everyone within the supplied dimension. <p> Adapted
     * from CPW's code in
     * cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
     *
     * @param message     The message to send
     * @param dimensionID The dimension id to target
     */
    public void sendToDimension(IPacket message, int dimensionID) {
        try {
            this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.DIMENSION);
            this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(dimensionID);
            this.channels.get(Side.SERVER).writeOutbound(message);
        } catch (Exception e) {
            Galacticraft.LOGGER.error("Forge error when sending network packet to all players in dimension - this is not a Galacticraft bug, does another mod make fake players?");
            e.printStackTrace();
        }
    }

    /**
     * Send this message to the server. <p> Adapted from CPW's code in
     * cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
     *
     * @param message The message to send
     */
    public void sendToServer(IPacket message) {
        if (FMLCommonHandler.instance().getSide() != Side.CLIENT) {
            return;
        }
        this.channels.get(Side.CLIENT).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.TOSERVER);
        this.channels.get(Side.CLIENT).writeOutbound(message);
    }
}
