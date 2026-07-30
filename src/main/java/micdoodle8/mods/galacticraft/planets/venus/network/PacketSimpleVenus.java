/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.network;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;
import java.util.List;

public class PacketSimpleVenus extends PacketBase {
    private EnumSimplePacketVenus type;
    private List<Object> data;

    public PacketSimpleVenus() {
        super();
    }

    public PacketSimpleVenus(EnumSimplePacketVenus packetType, int dimID, Object[] data) {
        this(packetType, dimID, Arrays.asList(data));
    }

    public PacketSimpleVenus(EnumSimplePacketVenus packetType, int dimID, List<Object> data) {
        super(dimID);

        if (packetType.getDecodeClasses().length != data.size()) {
            Galacticraft.LOGGER.info("Venus Simple Packet found data length different than packet type: {}", packetType.name());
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
        this.type = EnumSimplePacketVenus.values()[buffer.readInt()];

        if (this.type.getDecodeClasses().length > 0) {
            this.data = NetworkUtil.decodeData(this.type.getDecodeClasses(), buffer);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {

    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        switch (this.type) {
            case S_UPDATE_ADVANCED_GUI:
                TileEntity tile0 = player.world.getTileEntity((BlockPos) this.data.get(1));

                switch ((Integer) this.data.get(0)) {
                    case 0:
                        if (tile0 instanceof TileEntityLaserTurret launchController) {
                            launchController.blacklistMode = ((Integer) this.data.get(2)) != 0;
                        }
                        break;
                    case 1:
                        if (tile0 instanceof TileEntityLaserTurret launchController) {
                            launchController.targetMeteors = ((Integer) this.data.get(2)) != 0;
                        }
                        break;
                    case 2:
                        if (tile0 instanceof TileEntityLaserTurret launchController) {
                            launchController.alwaysIgnoreSpaceRace = ((Integer) this.data.get(2)) != 0;
                        }
                        break;
                    case 3:
                        if (tile0 instanceof TileEntityLaserTurret launchController) {
                            launchController.priorityClosest = ((Integer) this.data.get(2));
                        }
                        break;
                    case 4:
                        if (tile0 instanceof TileEntityLaserTurret launchController) {
                            launchController.priorityLowestHealth = ((Integer) this.data.get(2));
                        }
                        break;
                    case 5:
                        if (tile0 instanceof TileEntityLaserTurret launchController) {
                            launchController.priorityHighestHealth = ((Integer) this.data.get(2));
                        }
                        break;
                    default:
                        break;
                }
                break;
            case S_OPEN_LASER_TURRET_GUI:
                BlockPos pos = (BlockPos) this.data.getFirst();
                player.openGui(Galacticraft.instance, PlanetsGuiIds.MACHINE_VENUS, player.world, pos.getX(), pos.getY(), pos.getZ());
                break;
            case S_MODIFY_LASER_TARGET:
                TileEntity tile1 = player.world.getTileEntity((BlockPos) this.data.get(1));

                switch ((Integer) this.data.get(0)) {
                    case 0:
                        if (tile1 instanceof TileEntityLaserTurret) {
                            ((TileEntityLaserTurret) tile1).addPlayer((String) this.data.get(2));
                        }
                        break;
                    case 1:
                        if (tile1 instanceof TileEntityLaserTurret) {
                            ((TileEntityLaserTurret) tile1).addEntity(new ResourceLocation((String) this.data.get(2)));
                        }
                        break;
                    case 2:
                        if (tile1 instanceof TileEntityLaserTurret) {
                            ((TileEntityLaserTurret) tile1).removePlayer((String) this.data.get(2));
                        }
                        break;
                    case 3:
                        if (tile1 instanceof TileEntityLaserTurret) {
                            ((TileEntityLaserTurret) tile1).removeEntity(new ResourceLocation((String) this.data.get(2)));
                        }
                        break;
                }
                break;
            default:
                break;
        }
    }

    public enum EnumSimplePacketVenus {

        // SERVER
        S_UPDATE_ADVANCED_GUI(Side.SERVER, Integer.class, BlockPos.class, Integer.class),
        S_OPEN_LASER_TURRET_GUI(Side.SERVER, BlockPos.class),
        S_MODIFY_LASER_TARGET(Side.SERVER, Integer.class, BlockPos.class, String.class);
        // CLIENT

        @Getter
        private final Side targetSide;
        private final Class<?>[] decodeAs;

        EnumSimplePacketVenus(Side targetSide, Class<?>... decodeAs) {
            this.targetSide = targetSide;
            this.decodeAs = decodeAs;
        }

        public Class<?>[] getDecodeClasses() {
            return this.decodeAs;
        }
    }
}
