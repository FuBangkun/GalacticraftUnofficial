/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.annotations.NetworkedField;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorage;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.packet.PacketDynamic;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraftforge.fml.relauncher.Side;

import java.lang.reflect.Field;
import java.util.*;

public abstract class TileEntityAdvanced extends TileEntityInventory implements IPacketReceiver, ITickable {
    private final Map<Field, Object> lastSentData = new HashMap<>(4, 1F);
    public int ticks = 0;
    private LinkedHashSet<Field> fieldCacheClient;
    private LinkedHashSet<Field> fieldCacheServer;
    private boolean networkDataChanged = false;

    public TileEntityAdvanced(String tileName) {
        super(tileName);
    }

    @Override
    public void update() {
        if (this.ticks == 0) {
            this.initiate();

            if (this.isNetworkedTile()) {
                if (this.fieldCacheClient == null || this.fieldCacheServer == null) {
                    this.initFieldCache();
                }

                if (this.world != null && this.world.isRemote && !this.fieldCacheClient.isEmpty()) {
                    // Request any networked information from server on first
                    // client update (maybe client just logged on, but server
                    // networkdata didn't change recently)
                    Galacticraft.packetPipeline.sendToServer(new PacketDynamic(this));
                }
            }
        }

        this.ticks++;

        if (this.isNetworkedTile() && this.ticks % this.getPacketCooldown() == 0) {
            if (this.world.isRemote && !this.fieldCacheServer.isEmpty()) {
                PacketDynamic packet = new PacketDynamic(this);
                if (networkDataChanged) {
                    Galacticraft.packetPipeline.sendToServer(packet);
                }
            } else if (!this.world.isRemote && !this.fieldCacheClient.isEmpty()) {
                PacketDynamic packet = new PacketDynamic(this);
                if (networkDataChanged) {
                    Galacticraft.packetPipeline.sendToAllAround(packet,
                            new TargetPoint(GCDimensionUtil.getDimensionID(this.world), getPos().getX(), getPos().getY(), getPos().getZ(), this.getPacketRange()));
                }
            }
        }
    }

    private void initFieldCache() {
        try {
            this.fieldCacheClient = new LinkedHashSet<>();
            this.fieldCacheServer = new LinkedHashSet<>();

            for (Field field : this.getClass().getFields()) {
                if (field.isAnnotationPresent(NetworkedField.class)) {
                    NetworkedField f = field.getAnnotation(NetworkedField.class);

                    if (f.targetSide() == Side.CLIENT) {
                        this.fieldCacheClient.add(field);
                    } else {
                        this.fieldCacheServer.add(field);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public abstract double getPacketRange();

    public abstract int getPacketCooldown();

    public abstract boolean isNetworkedTile();

    /**
     * Write extra networked data directly to ByteBuf.
     * Override this for zero-allocation encoding.
     */
    public void writeExtraNetworkedData(ByteBuf target) {
        // Default: no extra data
    }

    public void readExtraNetworkedData(ByteBuf dataStream) {
    }

    public void initiate() {
    }

    // =========================================================================
    // New type-safe methods: write directly to ByteBuf, no ArrayList allocation
    // =========================================================================

    @Override
    public void encodeTo(ByteBuf target) {
        if (this.fieldCacheClient == null || this.fieldCacheServer == null) {
            this.initFieldCache();
        }

        Set<Field> fieldList = (this.world != null && this.world.isRemote)
            ? this.fieldCacheServer : this.fieldCacheClient;

        boolean changed = false;

        for (Field f : fieldList) {
            boolean fieldChanged = false;
            try {
                Object data = f.get(this);
                Object lastData = lastSentData.get(f);

                if (!NetworkUtil.fuzzyEquals(lastData, data)) {
                    fieldChanged = true;
                }

                writeFieldToBuffer(target, f, data);

                if (fieldChanged) {
                    lastSentData.put(f, NetworkUtil.cloneNetworkedObject(data));
                }
            } catch (Exception e) {
                Galacticraft.LOGGER.error("Error encoding field {} for {}", f.getName(), this.getClass().getSimpleName(), e);
            }

            changed |= fieldChanged;
        }

        // Extra data with length prefix for safe framing
        int extraLengthIndex = target.writerIndex();
        target.writeInt(0);
        int extraStart = target.writerIndex();
        this.writeExtraNetworkedData(target);
        int extraLen = target.writerIndex() - extraStart;
        target.setInt(extraLengthIndex, extraLen);

        networkDataChanged = changed || extraLen > 0;
    }

    @Override
    public void decodeFrom(ByteBuf source) {
        if (this.world == null) {
            Galacticraft.LOGGER.error("World is NULL! Cannot decode packet data!");
            return;
        }

        if (this.fieldCacheClient == null || this.fieldCacheServer == null) {
            this.initFieldCache();
        }
        Set<Field> fieldSet = this.world.isRemote ? this.fieldCacheClient : this.fieldCacheServer;

        for (Field field : fieldSet) {
            try {
                Object obj = NetworkUtil.getFieldValueFromStream(field, source, this.world);
                field.set(this, obj);
            } catch (Exception e) {
                Galacticraft.LOGGER.error("Error decoding field {} for {}", field.getName(), this.getClass().getSimpleName(), e);
            }
        }

        // Read extra data with length limit
        int extraLen = source.readInt();
        int extraEnd = source.readerIndex() + extraLen;
        this.readExtraNetworkedData(source);
        // Ensure reader index is correct even if subclass didn't consume all bytes
        if (source.readerIndex() != extraEnd) {
            source.readerIndex(extraEnd);
        }
    }

    /**
     * Write a single field's value directly to ByteBuf based on its type.
     * Supports all types that {@link NetworkUtil#getFieldValueFromStream} can decode.
     */
    private void writeFieldToBuffer(ByteBuf buf, Field field, Object value) {
        if (value == null) {
            Galacticraft.LOGGER.warn("NetworkedField {} is null, skipping", field.getName());
            return;
        }

        Class<?> type = field.getType();

        if (type == int.class || type == Integer.class) {
            buf.writeInt((Integer) value);
        } else if (type == float.class || type == Float.class) {
            buf.writeFloat((Float) value);
        } else if (type == double.class || type == Double.class) {
            buf.writeDouble((Double) value);
        } else if (type == byte.class || type == Byte.class) {
            buf.writeByte((Byte) value);
        } else if (type == boolean.class || type == Boolean.class) {
            buf.writeBoolean((Boolean) value);
        } else if (type == short.class || type == Short.class) {
            buf.writeShort((Short) value);
        } else if (type == long.class || type == Long.class) {
            buf.writeLong((Long) value);
        } else if (type == String.class) {
            ByteBufUtils.writeUTF8String(buf, (String) value);
        } else if (type == NBTTagCompound.class) {
            NetworkUtil.writeNBT(buf, (NBTTagCompound) value);
        } else if (type == EnergyStorage.class) {
            NetworkUtil.writeEnergyStorage(buf, (EnergyStorage) value);
        } else if (type == FluidTankGC.class) {
            NetworkUtil.writeFluidTankGC(buf, (FluidTankGC) value);
        } else if (type == FluidTank.class) {
            NetworkUtil.writeFluidTank(buf, (FluidTank) value);
        } else if (type == Vector3.class) {
            NetworkUtil.writeVector3(buf, (Vector3) value);
        } else if (type == BlockVec3.class) {
            NetworkUtil.writeBlockVec3(buf, (BlockVec3) value);
        } else if (type == UUID.class) {
            NetworkUtil.writeUUID(buf, (UUID) value);
        } else if (type == EnumFacing.class) {
            NetworkUtil.writeEnumFacing(buf, (EnumFacing) value);
        } else if (type == BlockPos.class) {
            NetworkUtil.writeBlockPos(buf, (BlockPos) value);
        } else if (type == EnumDyeColor.class) {
            NetworkUtil.writeDyeColor(buf, (EnumDyeColor) value);
        } else if (type == byte[].class) {
            byte[] bytes = (byte[]) value;
            buf.writeInt(bytes.length);
            buf.writeBytes(bytes);
        } else if (Entity.class.isAssignableFrom(type)) {
            // Entity references are sent as entity IDs
            Entity entity = (Entity) value;
            buf.writeInt(entity == null ? -1 : entity.getEntityId());
        } else {
            Galacticraft.LOGGER.warn("Unsupported NetworkedField type: {} for field {}", type.getSimpleName(), field.getName());
        }
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newSate) {
        return oldState.getBlock() != newSate.getBlock();
    }
}
