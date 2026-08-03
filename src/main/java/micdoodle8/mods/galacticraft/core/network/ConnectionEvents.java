/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderSpaceStation;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.util.*;
import micdoodle8.mods.galacticraft.core.world.ChunkLoadingCallback;
import micdoodle8.mods.galacticraft.mixin.early.EnumConnectionStateAccessor;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ServerConnectionFromClientEvent;
import org.apache.logging.log4j.LogManager;
import micdoodle8.mods.galacticraft.core.util.SpaceStationData;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

public class ConnectionEvents {
    private static boolean clientConnected = false;

    static {
        EnumConnectionStateAccessor.getStatesByClass().put(PacketSimple.class, EnumConnectionState.PLAY);
        ((EnumConnectionStateAccessor) EnumConnectionState.PLAY).invokeRegisterPacket(EnumPacketDirection.CLIENTBOUND, PacketSimple.class);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerLoggedInEvent event) {
        ChunkLoadingCallback.onPlayerLogin(event.player);

        if (event.player instanceof EntityPlayerMP thePlayer) {
            GCPlayerStats stats = GCPlayerStats.get(thePlayer);
            SpaceStationWorldData.checkAllStations(thePlayer, stats);
            Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_CLIENT_ID, GCDimensionUtil.getDimensionID(thePlayer.world), new Object[]
                    {SpaceStationData.spaceStationDataToString(stats.getSpaceStationDimensionData())}), thePlayer);
            SpaceRace raceForPlayer = SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(thePlayer));
            if (raceForPlayer != null) {
                SpaceRaceManager.sendSpaceRaceData(thePlayer.server, thePlayer, raceForPlayer);
            }
        }

        if (event.player.world.provider instanceof WorldProviderSpaceStation && event.player instanceof EntityPlayerMP) {
            ((WorldProviderSpaceStation) event.player.world.provider).getSpinManager().sendPackets((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onConnectionReceived(ServerConnectionFromClientEvent event) {
        if (ConfigManagerCore.general.enableDebug) {
            Integer[] idList = (Integer[]) SpaceStationData.getPlanetList().getFirst();
            StringBuilder ids = new StringBuilder();
            for (Integer integer : idList) {
                ids.append(integer.toString()).append(" ");
            }
            Galacticraft.LOGGER.info("Galacticraft server sending dimension IDs to connecting client: {}", ids);
        }
        event.getManager().sendPacket(ConnectionPacket.createDimPacket(SpaceStationData.getPlanetListInts()));
        event.getManager().sendPacket(ConnectionPacket.createSSPacket(SpaceStationData.getSpaceStationListInts()));
        event.getManager().sendPacket(ConnectionPacket.createConfigPacket(ConfigManagerCore.getServerConfigOverride()));
    }

    @SubscribeEvent
    public void onConnectionOpened(ClientConnectedToServerEvent event) {
        if (!event.isLocal()) {
            ConnectionEvents.clientConnected = true;
        }
    }

    @SubscribeEvent
    public void onConnectionClosed(ClientDisconnectionFromServerEvent event) {
        TickHandlerClient.menuReset = true;
        if (ConnectionEvents.clientConnected) {
            ConnectionEvents.clientConnected = false;
            DimensionRegistry.unregisterPlanets();
            DimensionRegistry.unregisterSpaceStations();
            ConfigManagerCore.restoreClientConfigOverrideable();
        }
    }
}
