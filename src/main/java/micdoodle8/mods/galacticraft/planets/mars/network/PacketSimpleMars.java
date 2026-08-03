/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.network;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.event.EventWakePlayer;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiLaunchControllerAdvanced;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.util.MarsUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;
import java.util.List;

public class PacketSimpleMars extends PacketBase {
    private EnumSimplePacketMars type;
    private List<Object> data;

    public PacketSimpleMars() {
        super();
    }

    public PacketSimpleMars(EnumSimplePacketMars packetType, int dimID, Object[] data) {
        this(packetType, dimID, Arrays.asList(data));
    }

    public PacketSimpleMars(EnumSimplePacketMars packetType, int dimID, List<Object> data) {
        super(dimID);

        if (packetType.getDecodeClasses().length != data.size()) {
            Galacticraft.LOGGER.info("Mars Simple Packet found data length different than packet type: {}", packetType.name());
        }

        this.type = packetType;
        this.data = data;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        buffer.writeInt(this.type.ordinal());

        NetworkUtil.encodeData(buffer, this.data);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.type = EnumSimplePacketMars.values()[buffer.readInt()];

        if (this.type.getDecodeClasses().length > 0) {
            this.data = NetworkUtil.decodeData(this.type.getDecodeClasses(), buffer);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        BlockPos pos;
        TileEntity tile;
        switch (this.type) {
            case C_OPEN_CUSTOM_GUI:
                int entityID;
                Entity entity;

                switch ((Integer) this.data.get(1)) {
                    case 0:
                        break;
                    case 1:
                        entityID = (Integer) this.data.get(2);
                        entity = player.world.getEntityByID(entityID);

                        if (entity instanceof EntityCargoRocket) {
                            FMLClientHandler.instance().getClient().displayGuiScreen(new GuiCargoRocket(player.inventory, (EntityCargoRocket) entity));
                        }

                        player.openContainer.windowId = (Integer) this.data.getFirst();
                        break;
                }

                Galacticraft.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_REQUEST_CONTAINER_SLOT_REFRESH, GCDimensionUtil.getDimensionID(player.world), new Object[]
                        {player.openContainer.windowId}));
                break;
            case C_OPEN_CUSTOM_GUI_TILE:
                if ((Integer) this.data.get(1) == 0) {
                    pos = (BlockPos) this.data.get(2);
                    tile = player.world.getTileEntity(pos);

                    if (tile instanceof TileEntityLaunchController) {
                        FMLClientHandler.instance().getClient().displayGuiScreen(new GuiLaunchControllerAdvanced(player.inventory, (TileEntityLaunchController) tile));
                    }

                    player.openContainer.windowId = (Integer) this.data.getFirst();
                }
                Galacticraft.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_REQUEST_CONTAINER_SLOT_REFRESH, GCDimensionUtil.getDimensionID(player.world), new Object[]
                        {player.openContainer.windowId}));
                break;
            case C_BEGIN_CRYOGENIC_SLEEP:
                pos = (BlockPos) this.data.getFirst();
                tile = player.world.getTileEntity(pos);

                if (tile instanceof TileEntityCryogenicChamber) {
                    ((TileEntityCryogenicChamber) tile).sleepInBedAt(player, pos.getX(), pos.getY(), pos.getZ());
                }
            default:
                break;
        }
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        EntityPlayerMP playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        switch (this.type) {
            case S_WAKE_PLAYER:
                BlockPos c = playerBase.bedLocation;

                if (c != null) {
                    EventWakePlayer event = new EventWakePlayer(playerBase, c, true, true, false, true);
                    MinecraftForge.EVENT_BUS.post(event);
                    playerBase.wakeUpPlayer(true, true, false);
                }
                break;
            case S_UPDATE_ADVANCED_GUI:
                TileEntity tile = player.world.getTileEntity((BlockPos) this.data.get(1));

                switch ((Integer) this.data.get(0)) {
                    case 0:
                        if (tile instanceof TileEntityLaunchController launchController) {
                            launchController.setFrequency((Integer) this.data.get(2));
                        }
                        break;
                    case 1:
                        if (tile instanceof TileEntityLaunchController launchController) {
                            launchController.setLaunchDropdownSelection((Integer) this.data.get(2));
                        }
                        break;
                    case 2:
                        if (tile instanceof TileEntityLaunchController launchController) {
                            launchController.setDestinationFrequency((Integer) this.data.get(2));
                        }
                        break;
                    case 3:
                        if (tile instanceof TileEntityLaunchController launchController) {
                            launchController.launchPadRemovalDisabled = (Integer) this.data.get(2) == 1;
                        }
                        break;
                    case 4:
                        if (tile instanceof TileEntityLaunchController launchController) {
                            launchController.setLaunchSchedulingEnabled((Integer) this.data.get(2) == 1);
                        }
                        break;
                    case 5:
                        if (tile instanceof TileEntityLaunchController launchController) {
                            launchController.requiresClientUpdate = true;
                        }
                        break;
                    default:
                        break;
                }
                break;
            case S_UPDATE_CARGO_ROCKET_STATUS:
                Entity entity2 = player.world.getEntityByID((Integer) this.data.getFirst());

                if (entity2 instanceof EntityCargoRocket rocket) {

                    rocket.statusValid = rocket.checkLaunchValidity();
                }
                break;
            case S_SWITCH_LAUNCH_CONTROLLER_GUI:
                BlockPos pos = (BlockPos) this.data.get(0);
                TileEntity tile1 = player.world.getTileEntity(pos);
                if (tile1 instanceof TileEntityLaunchController launchController) {
                    switch ((Integer) this.data.get(1)) {
                        case 0:
                            MarsUtil.openAdvancedLaunchController(playerBase, launchController);
                            break;
                        case 1:
                            player.openGui(Galacticraft.instance, PlanetsGuiIds.MACHINE_MARS, player.world, pos.getX(), pos.getY(), pos.getZ());
                            break;
                    }
                }
                break;
            default:
                break;
        }
    }

    public enum EnumSimplePacketMars {

        // SERVER
        S_WAKE_PLAYER(Side.SERVER),
        S_UPDATE_ADVANCED_GUI(Side.SERVER, Integer.class, BlockPos.class, Integer.class),
        S_UPDATE_CARGO_ROCKET_STATUS(Side.SERVER, Integer.class, Integer.class),
        S_SWITCH_LAUNCH_CONTROLLER_GUI(Side.SERVER, BlockPos.class, Integer.class),
        // CLIENT
        C_OPEN_CUSTOM_GUI(Side.CLIENT, Integer.class, Integer.class, Integer.class),
        C_OPEN_CUSTOM_GUI_TILE(Side.CLIENT, Integer.class, Integer.class, BlockPos.class),
        C_BEGIN_CRYOGENIC_SLEEP(Side.CLIENT, BlockPos.class);

        @Getter
        private final Side targetSide;
        private final Class<?>[] decodeAs;

        EnumSimplePacketMars(Side targetSide, Class<?>... decodeAs) {
            this.targetSide = targetSide;
            this.decodeAs = decodeAs;
        }

        public Class<?>[] getDecodeClasses() {
            return this.decodeAs;
        }
    }
}
