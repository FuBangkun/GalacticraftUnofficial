/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorage;
import micdoodle8.mods.galacticraft.core.tile.FluidTankGC;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;
import net.minecraft.entity.Entity;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fml.common.network.ByteBufUtils;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.UUID;

/**
 * Type-safe serialization utilities for ByteBuf.
 */
public final class NetworkUtil {

    private NetworkUtil() {
    }

    // =========================================================================
    // VarInt encoding (for dynamic-length integers)
    // =========================================================================

    public static void writeVarInt(ByteBuf buf, int value) {
        while ((value & 0xFFFFFF80) != 0) {
            buf.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        buf.writeByte(value & 0x7F);
    }

    public static int readVarInt(ByteBuf buf) {
        int value = 0;
        int shift = 0;
        byte b;
        do {
            b = buf.readByte();
            value |= (b & 0x7F) << shift;
            shift += 7;
            if (shift > 35) {
                throw new IllegalArgumentException("VarInt too long");
            }
        } while ((b & 0x80) != 0);
        return value;
    }

    // =========================================================================
    // Primitive & common type helpers (zero-boxing)
    // =========================================================================

    public static void writeBlockPos(ByteBuf buf, BlockPos pos) {
        buf.writeInt(pos.getX());
        buf.writeInt(pos.getY());
        buf.writeInt(pos.getZ());
    }

    public static BlockPos readBlockPos(ByteBuf buf) {
        return new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void writeBlockVec3(ByteBuf buf, BlockVec3 v) {
        buf.writeInt(v.x);
        buf.writeInt(v.y);
        buf.writeInt(v.z);
    }

    public static BlockVec3 readBlockVec3(ByteBuf buf) {
        return new BlockVec3(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void writeVector3(ByteBuf buf, Vector3 v) {
        buf.writeDouble(v.x);
        buf.writeDouble(v.y);
        buf.writeDouble(v.z);
    }

    public static Vector3 readVector3(ByteBuf buf) {
        return new Vector3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void writeEnumFacing(ByteBuf buf, EnumFacing facing) {
        buf.writeInt(facing.getIndex());
    }

    public static EnumFacing readEnumFacing(ByteBuf buf) {
        return EnumFacing.byIndex(buf.readInt());
    }

    public static void writeDyeColor(ByteBuf buf, EnumDyeColor color) {
        buf.writeInt(color.getDyeDamage());
    }

    public static EnumDyeColor readDyeColor(ByteBuf buf) {
        return EnumDyeColor.byDyeDamage(buf.readInt());
    }

    public static void writeUUID(ByteBuf buf, UUID uuid) {
        buf.writeLong(uuid.getMostSignificantBits());
        buf.writeLong(uuid.getLeastSignificantBits());
    }

    public static UUID readUUID(ByteBuf buf) {
        return new UUID(buf.readLong(), buf.readLong());
    }

    public static void writeEntityID(ByteBuf buf, Entity entity) {
        buf.writeInt(entity.getEntityId());
    }

    public static int readEntityID(ByteBuf buf) {
        return buf.readInt();
    }

    // =========================================================================
    // Energy & Fluid
    // =========================================================================

    public static void writeEnergyStorage(ByteBuf buf, EnergyStorage storage) {
        buf.writeInt(storage.getMaxEnergyStored());
        buf.writeInt(storage.getMaxReceive());
        buf.writeInt(storage.getMaxExtract());
        buf.writeInt(storage.getEnergyStored());
    }

    public static EnergyStorage readEnergyStorage(ByteBuf buf) {
        EnergyStorage storage = new EnergyStorage(buf.readInt(), buf.readInt(), buf.readInt());
        storage.setEnergyStored(buf.readInt());
        return storage;
    }

    public static void writeFluidTank(ByteBuf buf, FluidTank fluidTank) {
        if (fluidTank == null) {
            buf.writeInt(0);
            buf.writeBoolean(false);
            buf.writeInt(0);
        } else {
            buf.writeInt(fluidTank.getCapacity());
            if (fluidTank.getFluid() == null) {
                buf.writeBoolean(false);
                buf.writeInt(0);
            } else {
                buf.writeBoolean(true);
                ByteBufUtils.writeUTF8String(buf, fluidTank.getFluid().getFluid().getName());
                buf.writeInt(fluidTank.getFluidAmount());
            }
        }
    }

    public static FluidTank readFluidTank(ByteBuf buf) {
        int capacity = buf.readInt();
        FluidTank fluidTank = new FluidTank(capacity);
        if (buf.readBoolean()) {
            Fluid fluid = FluidRegistry.getFluid(ByteBufUtils.readUTF8String(buf));
            fluidTank.setFluid(new FluidStack(fluid, buf.readInt()));
        } else {
            buf.readInt(); // skip amount
        }
        return fluidTank;
    }

    public static void writeFluidTankGC(ByteBuf buf, FluidTankGC tankGC) {
        BlockPos pos = tankGC.getTilePosition();
        writeBlockPos(buf, pos);
        writeFluidTank(buf, tankGC);
    }

    public static FluidTankGC readFluidTankGC(ByteBuf buf, World world) {
        BlockPos pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
        TileEntity tile = world.getTileEntity(pos);
        int capacity = buf.readInt();
        FluidTankGC fluidTank = new FluidTankGC(capacity, tile);
        if (buf.readBoolean()) {
            Fluid fluid = FluidRegistry.getFluid(ByteBufUtils.readUTF8String(buf));
            int amount = buf.readInt();
            fluidTank.setFluid(new FluidStack(fluid, amount));
        } else {
            buf.readInt();
        }
        return fluidTank;
    }

    // =========================================================================
    // NBT & ItemStack
    // =========================================================================

    /**
     * Write a compressed NBT tag directly into the ByteBuf.
     * <p>
     * Uses {@link ByteBufOutputStream} to stream compressed data into Netty's
     * backing buffer, avoiding the intermediate {@code byte[]} allocation that
     * {@code ByteArrayOutputStream} would require.
     * <p>
     * Wire format is unchanged: {@code [length:int][compressed data]}.
     */
    public static void writeNBT(ByteBuf buf, NBTTagCompound nbt) {
        if (nbt == null || nbt.isEmpty()) {
            buf.writeInt(-1);
            return;
        }
        int lengthIndex = buf.writerIndex();
        buf.writeInt(0); // placeholder, backfilled after compression
        int start = buf.writerIndex();
        try (ByteBufOutputStream os = new ByteBufOutputStream(buf)) {
            CompressedStreamTools.writeCompressed(nbt, os);
            os.flush();
        } catch (IOException e) {
            Galacticraft.LOGGER.error("Failed to write NBT to ByteBuf", e);
            return;
        }
        buf.setInt(lengthIndex, buf.writerIndex() - start);
    }

    /**
     * Read a compressed NBT tag directly from the ByteBuf.
     * <p>
     * Uses a length-bounded {@link ByteBufInputStream} so decompression reads
     * only this packet's bytes without allocating a temporary {@code byte[]}.
     * <p>
     * Returns {@code null} on IO error or if the length prefix is {@code -1}.
     */
    public static NBTTagCompound readNBT(ByteBuf buf) {
        int length = buf.readInt();
        if (length == -1) {
            return null;
        }
        try (ByteBufInputStream is = new ByteBufInputStream(buf, length)) {
            return CompressedStreamTools.readCompressed(is);
        } catch (IOException e) {
            Galacticraft.LOGGER.error("Failed to read NBT from ByteBuf (length {})", length, e);
            return null;
        }
    }

    public static ItemStack readItemStack(ByteBuf buf) {
        ItemStack itemstack = ItemStack.EMPTY;
        short itemID = buf.readShort();

        if (itemID >= 0) {
            byte stackSize = buf.readByte();
            short meta = buf.readShort();
            itemstack = new ItemStack(Item.getItemById(itemID), stackSize, meta);
            if (buf.readBoolean()) {
                itemstack.setTagCompound(readNBT(buf));
            }
        }

        return itemstack;
    }

    public static void writeItemStack(ByteBuf buf, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            buf.writeShort(-1);
        } else {
            buf.writeShort(Item.getIdFromItem(itemStack.getItem()));
            buf.writeByte(itemStack.getCount());
            buf.writeShort(itemStack.getItemDamage());
            NBTTagCompound nbttagcompound = null;

            if (itemStack.getItem().isDamageable() || itemStack.getItem().getShareTag()) {
                nbttagcompound = itemStack.getTagCompound();
            }

            buf.writeBoolean(nbttagcompound != null);
            if (nbttagcompound != null) {
                writeNBT(buf, nbttagcompound);
            }
        }
    }

    // =========================================================================
    // Complex types
    // =========================================================================

    public static void writeFlagData(ByteBuf buf, FlagData flagData) {
        buf.writeInt(flagData.getWidth());
        buf.writeInt(flagData.getHeight());

        for (int i = 0; i < flagData.getWidth(); i++) {
            for (int j = 0; j < flagData.getHeight(); j++) {
                Vector3 vec = flagData.getColorAt(i, j);
                buf.writeByte((byte) (vec.x * 256 - 128));
                buf.writeByte((byte) (vec.y * 256 - 128));
                buf.writeByte((byte) (vec.z * 256 - 128));
            }
        }
    }

    public static FlagData readFlagData(ByteBuf buf) {
        int width = buf.readInt();
        int height = buf.readInt();
        FlagData flagData = new FlagData(width, height);

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                flagData.setColorAt(i, j, new Vector3(buf.readByte() + 128, buf.readByte() + 128, buf.readByte() + 128));
            }
        }
        return flagData;
    }

    public static void writeFootprintArray(ByteBuf buf, Footprint[] footprints) {
        buf.writeInt(footprints.length);
        for (Footprint footprint : footprints) {
            buf.writeInt(footprint.dimension);
            buf.writeFloat((float) footprint.position.x);
            buf.writeFloat((float) footprint.position.y + 1);
            buf.writeFloat((float) footprint.position.z);
            buf.writeFloat(footprint.rotation);
            buf.writeShort(footprint.age);
            ByteBufUtils.writeUTF8String(buf, footprint.owner);
        }
    }

    public static Footprint[] readFootprintArray(ByteBuf buf) {
        int size = buf.readInt();
        Footprint[] result = new Footprint[size];
        for (int i = 0; i < size; i++) {
            result[i] = new Footprint(
                    buf.readInt(),
                    new Vector3(buf.readFloat(), buf.readFloat(), buf.readFloat()),
                    buf.readFloat(),
                    buf.readShort(),
                    ByteBufUtils.readUTF8String(buf),
                    -1
            );
        }
        return result;
    }

    public static void writeStringArray(ByteBuf buf, String[] array) {
        buf.writeInt(array.length);
        for (String s : array) {
            ByteBufUtils.writeUTF8String(buf, s);
        }
    }

    public static String[] readStringArray(ByteBuf buf) {
        int size = buf.readInt();
        String[] result = new String[size];
        for (int i = 0; i < size; i++) {
            result[i] = ByteBufUtils.readUTF8String(buf);
        }
        return result;
    }

    public static void writeIntArray(ByteBuf buf, int[] array) {
        buf.writeInt(array.length);
        for (int i : array) {
            buf.writeInt(i);
        }
    }

    public static int[] readIntArray(ByteBuf buf) {
        int size = buf.readInt();
        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            result[i] = buf.readInt();
        }
        return result;
    }

    /**
     * Reflectively read a field's value from the buffer based on its declared type.
     * <p>
     * Used by {@code TileEntityAdvanced} for automatic field synchronization.
     * Callers must ensure the field's type is one of the supported primitives,
     * {@link String}, {@link NBTTagCompound}, {@link FluidTank}, {@link FluidTankGC},
     * {@link Vector3}, {@link BlockVec3}, {@link UUID}, {@code byte[]},
     * {@link EnergyStorage}, {@link EnumFacing}, {@link BlockPos}, {@link EnumDyeColor},
     * or a subclass of {@link Entity}.
     */
    public static Object getFieldValueFromStream(Field field, ByteBuf buffer, World world) {
        Class<?> dataValue = field.getType();

        if (dataValue.equals(int.class)) {
            return buffer.readInt();
        } else if (dataValue.equals(float.class)) {
            return buffer.readFloat();
        } else if (dataValue.equals(double.class)) {
            return buffer.readDouble();
        } else if (dataValue.equals(byte.class)) {
            return buffer.readByte();
        } else if (dataValue.equals(boolean.class)) {
            return buffer.readBoolean();
        } else if (dataValue.equals(String.class)) {
            return ByteBufUtils.readUTF8String(buffer);
        } else if (dataValue.equals(short.class)) {
            return buffer.readShort();
        } else if (dataValue.equals(Long.class)) {
            return buffer.readLong();
        } else if (dataValue.equals(NBTTagCompound.class)) {
            return readNBT(buffer);
        } else if (dataValue.equals(FluidTankGC.class)) {
            return readFluidTankGC(buffer, world);
        } else if (dataValue.equals(FluidTank.class)) {
            return readFluidTank(buffer);
        } else if (dataValue.equals(Vector3.class)) {
            return readVector3(buffer);
        } else if (dataValue.equals(BlockVec3.class)) {
            return readBlockVec3(buffer);
        } else if (dataValue.equals(UUID.class)) {
            return readUUID(buffer);
        } else if (dataValue.equals(byte[].class)) {
            byte[] bytes = new byte[buffer.readInt()];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = buffer.readByte();
            }
            return bytes;
        } else if (dataValue.equals(EnergyStorage.class)) {
            return readEnergyStorage(buffer);
        } else if (dataValue.equals(EnumFacing.class)) {
            return readEnumFacing(buffer);
        } else if (dataValue.equals(BlockPos.class)) {
            return readBlockPos(buffer);
        } else if (dataValue.equals(EnumDyeColor.class)) {
            return readDyeColor(buffer);
        } else {
            Class<?> c = dataValue;

            while (c != null) {
                if (c.equals(Entity.class)) {
                    return world.getEntityByID(buffer.readInt());
                }
                c = c.getSuperclass();
            }
        }

        throw new NullPointerException("Field type not found: " + field.getType().getSimpleName());
    }

    // =========================================================================
    // Utility
    // =========================================================================

    public static boolean fuzzyEquals(Object a, Object b) {
        if ((a == null) != (b == null)) {
            return false;
        } else if (a == null) {
            return true;
        } else if (a instanceof Float && b instanceof Float) {
            float af = (Float) a;
            float bf = (Float) b;
            return af == bf || Math.abs(af - bf) < 0.01F;
        } else if (a instanceof Double && b instanceof Double) {
            return com.google.common.math.DoubleMath.fuzzyEquals((Double) a, (Double) b, 0.01);
        } else if (a instanceof Entity a2 && b instanceof Entity b2) {
            return fuzzyEquals(a2.getEntityId(), b2.getEntityId());
        } else if (a instanceof Vector3 a2 && b instanceof Vector3 b2) {
            return fuzzyEquals(a2.x, b2.x) && fuzzyEquals(a2.y, b2.y) && fuzzyEquals(a2.z, b2.z);
        } else if (a instanceof EnergyStorage a2 && b instanceof EnergyStorage b2) {
            return fuzzyEquals(a2.getEnergyStoredGC(), b2.getEnergyStoredGC()) && fuzzyEquals(a2.getCapacityGC(), b2.getCapacityGC()) && fuzzyEquals(a2.getMaxReceive(), b2.getMaxReceive())
                    && fuzzyEquals(a2.getMaxExtract(), b2.getMaxExtract());
        } else if (a instanceof FluidTank a2 && b instanceof FluidTank b2) {
            FluidStack fluidA = a2.getFluid();
            FluidStack fluidB = b2.getFluid();
            return fuzzyEquals(a2.getCapacity(), b2.getCapacity()) && fuzzyEquals(fluidA != null ? fluidA.getFluid().getName() : "", fluidB != null ? fluidB.getFluid().getName() : "")
                    && fuzzyEquals(a2.getFluidAmount(), b2.getFluidAmount());
        } else {
            return a.equals(b);
        }
    }

    public static Object cloneNetworkedObject(Object a) {
        switch (a) {
            case EnergyStorage prevStorage -> {
                EnergyStorage storage = new EnergyStorage(prevStorage.getMaxEnergyStored(), prevStorage.getMaxReceive(), prevStorage.getMaxExtract());
                storage.setEnergyStored(prevStorage.getEnergyStored());
                return storage;
            }
            case FluidTankGC prevTank -> {
                return new FluidTankGC(prevTank.getFluid(), prevTank.getCapacity(), prevTank.getTile());
            }
            case FluidTank prevTank -> {
                FluidStack prevFluid = prevTank.getFluid();
                prevFluid = prevFluid == null ? null : prevFluid.copy();
                return new FluidTank(prevFluid, prevTank.getCapacity());
            }
            case null, default -> {
                return a;
            }
        }
    }
}
