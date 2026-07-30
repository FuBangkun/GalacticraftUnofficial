/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import com.google.common.math.DoubleMath;
import io.netty.buffer.ByteBuf;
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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

public class NetworkUtil {
    public static void encodeData(ByteBuf buffer, Collection<Object> sendData) {
        for (Object dataValue : sendData) {
            switch (dataValue) {
                case Integer integer -> buffer.writeInt(integer);
                case Float v -> buffer.writeFloat(v);
                case Double v -> buffer.writeDouble(v);
                case Byte b -> buffer.writeByte(b);
                case Boolean b -> buffer.writeBoolean(b);
                case String s -> ByteBufUtils.writeUTF8String(buffer, s);
                case Short aShort -> buffer.writeShort(aShort);
                case Long l -> buffer.writeLong(l);
                case EnergyStorage storage -> {
                    buffer.writeInt(storage.getMaxEnergyStored());
                    buffer.writeInt(storage.getMaxReceive());
                    buffer.writeInt(storage.getMaxExtract());
                    buffer.writeInt(storage.getEnergyStored());
                }
                case NBTTagCompound nbtTagCompound -> NetworkUtil.writeNBTTagCompound(nbtTagCompound, buffer);
                case FluidTankGC tankGC -> {
                    BlockPos pos = tankGC.getTilePosition();
                    buffer.writeInt(pos.getX());
                    buffer.writeInt(pos.getY());
                    buffer.writeInt(pos.getZ());
                    NetworkUtil.writeFluidTank((FluidTank) dataValue, buffer);
                }
                case FluidTank fluidTank -> NetworkUtil.writeFluidTank(fluidTank, buffer);
                case Entity entity -> buffer.writeInt(entity.getEntityId());
                case Vector3 vector3 -> {
                    buffer.writeDouble(vector3.x);
                    buffer.writeDouble(vector3.y);
                    buffer.writeDouble(vector3.z);
                }
                case BlockVec3 blockVec3 -> {
                    buffer.writeInt(blockVec3.x);
                    buffer.writeInt(blockVec3.y);
                    buffer.writeInt(blockVec3.z);
                }
                case byte[] bytes -> {
                    int size = bytes.length;
                    buffer.writeInt(size);
                    int pos = buffer.writerIndex();
                    buffer.capacity(pos + size);
                    buffer.setBytes(pos, bytes);
                    buffer.writerIndex(pos + size);
                }
                case UUID uuid -> {
                    buffer.writeLong(uuid.getMostSignificantBits());
                    buffer.writeLong(uuid.getLeastSignificantBits());
                }
                case Collection _ -> NetworkUtil.encodeData(buffer, (Collection<Object>) dataValue);
                case FlagData flagData -> {
                    buffer.writeInt(flagData.getWidth());
                    buffer.writeInt(flagData.getHeight());

                    for (int i = 0; i < flagData.getWidth(); i++) {
                        for (int j = 0; j < flagData.getHeight(); j++) {
                            Vector3 vec = flagData.getColorAt(i, j);
                            buffer.writeByte((byte) (vec.x * 256 - 128));
                            buffer.writeByte((byte) (vec.y * 256 - 128));
                            buffer.writeByte((byte) (vec.z * 256 - 128));
                        }
                    }
                }
                case Integer[] array -> {
                    buffer.writeInt(array.length);

                    for (Integer integer : array) {
                        buffer.writeInt(integer);
                    }
                }
                case String[] array -> {
                    buffer.writeInt(array.length);

                    for (String s : array) {
                        ByteBufUtils.writeUTF8String(buffer, s);
                    }
                }
                case Footprint[] array -> {
                    buffer.writeInt(array.length);

                    for (Footprint footprint : array) {
                        buffer.writeInt(footprint.dimension);
                        buffer.writeFloat((float) footprint.position.x);
                        buffer.writeFloat((float) footprint.position.y + 1);
                        buffer.writeFloat((float) footprint.position.z);
                        buffer.writeFloat(footprint.rotation);
                        buffer.writeShort(footprint.age);
                        ByteBufUtils.writeUTF8String(buffer, footprint.owner);
                    }
                }
                case EnumFacing enumFacing -> buffer.writeInt(enumFacing.getIndex());
                case BlockPos pos -> {
                    buffer.writeInt(pos.getX());
                    buffer.writeInt(pos.getY());
                    buffer.writeInt(pos.getZ());
                }
                case EnumDyeColor enumDyeColor -> buffer.writeInt(enumDyeColor.getDyeDamage());
                case null, default -> {
                    if (dataValue == null) {
                        Galacticraft.LOGGER.error("Cannot construct PacketSimple with null data, this is a bug.");
                    }
                    Galacticraft.LOGGER.info("Could not find data type to encode!: {}", dataValue);
                }
            }
        }
    }

    public static ArrayList<Object> decodeData(Class<?>[] types, ByteBuf buffer) {
        ArrayList<Object> objList = new ArrayList<>();

        for (Class clazz : types) {
            if (clazz.equals(Integer.class)) {
                objList.add(buffer.readInt());
            } else if (clazz.equals(Float.class)) {
                objList.add(buffer.readFloat());
            } else if (clazz.equals(Double.class)) {
                objList.add(buffer.readDouble());
            } else if (clazz.equals(Byte.class)) {
                objList.add(buffer.readByte());
            } else if (clazz.equals(Boolean.class)) {
                objList.add(buffer.readBoolean());
            } else if (clazz.equals(String.class)) {
                objList.add(ByteBufUtils.readUTF8String(buffer));
            } else if (clazz.equals(Short.class)) {
                objList.add(buffer.readShort());
            } else if (clazz.equals(Long.class)) {
                objList.add(buffer.readLong());
            } else if (clazz.equals(byte[].class)) {
                int size = buffer.readInt();
                byte[] bytes = new byte[size];
                buffer.readBytes(bytes, 0, size);
                objList.add(bytes);
            } else if (clazz.equals(EnergyStorage.class)) {
                EnergyStorage storage = new EnergyStorage(buffer.readInt(), buffer.readInt(), buffer.readInt());
                storage.setEnergyStored(buffer.readInt());
                objList.add(storage);
            } else if (clazz.equals(NBTTagCompound.class)) {
                objList.add(NetworkUtil.readNBTTagCompound(buffer));
            } else if (clazz.equals(BlockVec3.class)) {
                objList.add(new BlockVec3(buffer.readInt(), buffer.readInt(), buffer.readInt()));
            } else if (clazz.equals(UUID.class)) {
                objList.add(new UUID(buffer.readLong(), buffer.readLong()));
            } else if (clazz.equals(Vector3.class)) {
                objList.add(new Vector3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
            } else if (clazz.equals(FlagData.class)) {
                int width = buffer.readInt();
                int height = buffer.readInt();
                FlagData flagData = new FlagData(width, height);

                for (int i = 0; i < width; i++) {
                    for (int j = 0; j < height; j++) {
                        flagData.setColorAt(i, j, new Vector3(buffer.readByte() + 128, buffer.readByte() + 128, buffer.readByte() + 128));
                    }
                }

                objList.add(flagData);
            } else if (clazz.equals(Integer[].class)) {
                int size = buffer.readInt();

                for (int i = 0; i < size; i++) {
                    objList.add(buffer.readInt());
                }
            } else if (clazz.equals(String[].class)) {
                int size = buffer.readInt();

                for (int i = 0; i < size; i++) {
                    objList.add(ByteBufUtils.readUTF8String(buffer));
                }
            } else if (clazz.equals(Footprint[].class)) {
                int size = buffer.readInt();

                for (int i = 0; i < size; i++) {
                    objList.add(new Footprint(buffer.readInt(), new Vector3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat()), buffer.readFloat(), buffer.readShort(),
                            ByteBufUtils.readUTF8String(buffer), -1));
                }
            } else if (clazz.equals(EnumFacing.class)) {
                objList.add(EnumFacing.byIndex(buffer.readInt()));
            } else if (clazz.equals(BlockPos.class)) {
                objList.add(new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt()));
            } else if (clazz.equals(EnumDyeColor.class)) {
                objList.add(EnumDyeColor.byDyeDamage(buffer.readInt()));
            }
        }

        return objList;
    }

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
            return NetworkUtil.readNBTTagCompound(buffer);
        } else if (dataValue.equals(FluidTankGC.class)) {
            return NetworkUtil.readFluidTankGC(buffer, world);
        } else if (dataValue.equals(FluidTank.class)) {
            return NetworkUtil.readFluidTank(buffer);
        } else if (dataValue.equals(Vector3.class)) {
            return new Vector3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        } else if (dataValue.equals(BlockVec3.class)) {
            return new BlockVec3(buffer.readInt(), buffer.readInt(), buffer.readInt());
        } else if (dataValue.equals(UUID.class)) {
            return new UUID(buffer.readLong(), buffer.readLong());
        } else if (dataValue.equals(byte[].class)) {
            byte[] bytes = new byte[buffer.readInt()];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = buffer.readByte();
            }
            return bytes;
        } else if (dataValue.equals(EnergyStorage.class)) {
            int capacity = buffer.readInt();
            int maxReceive = buffer.readInt();
            int maxExtract = buffer.readInt();
            EnergyStorage storage = new EnergyStorage(capacity, maxReceive, maxExtract);
            storage.setEnergyStored(buffer.readInt());
            return storage;
        } else if (dataValue.equals(EnumFacing.class)) {
            return EnumFacing.byIndex(buffer.readInt());
        } else if (dataValue.equals(BlockPos.class)) {
            return new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
        } else if (dataValue.equals(EnumDyeColor.class)) {
            return EnumDyeColor.byDyeDamage(buffer.readInt());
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

    public static ItemStack readItemStack(ByteBuf buffer) {
        ItemStack itemstack = ItemStack.EMPTY;
        short itemID = buffer.readShort();

        if (itemID >= 0) {
            byte stackSize = buffer.readByte();
            short meta = buffer.readShort();
            itemstack = new ItemStack(Item.getItemById(itemID), stackSize, meta);
            if (buffer.readBoolean()) {
                itemstack.setTagCompound(readNBTTagCompound(buffer));
            }
        }

        return itemstack;
    }

    public static void writeItemStack(ItemStack itemStack, ByteBuf buffer) {
        if (itemStack.isEmpty()) {
            buffer.writeShort(-1);
        } else {
            buffer.writeShort(Item.getIdFromItem(itemStack.getItem()));
            buffer.writeByte(itemStack.getCount());
            buffer.writeShort(itemStack.getItemDamage());
            NBTTagCompound nbttagcompound = null;

            if (itemStack.getItem().isDamageable() || itemStack.getItem().getShareTag()) {
                nbttagcompound = itemStack.getTagCompound();
            }

            buffer.writeBoolean(nbttagcompound != null);
            if (nbttagcompound != null) {
                NetworkUtil.writeNBTTagCompound(nbttagcompound, buffer);
            }
        }
    }

    public static NBTTagCompound readNBTTagCompound(ByteBuf buffer) {
        try {
            int length = buffer.readInt();
            byte[] compressed = new byte[length];
            buffer.readBytes(compressed);
            ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
            return CompressedStreamTools.readCompressed(bais);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void writeNBTTagCompound(NBTTagCompound nbt, ByteBuf buffer) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            CompressedStreamTools.writeCompressed(nbt, baos);
            byte[] compressed = baos.toByteArray();
            buffer.writeInt(compressed.length);
            buffer.writeBytes(compressed);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void writeFluidTank(FluidTank fluidTank, ByteBuf buffer) {
        if (fluidTank == null) {
            buffer.writeInt(0);
            ByteBufUtils.writeUTF8String(buffer, "");
            buffer.writeInt(0);
        } else {
            buffer.writeInt(fluidTank.getCapacity());
            ByteBufUtils.writeUTF8String(buffer, fluidTank.getFluid() == null ? "" : fluidTank.getFluid().getFluid().getName());
            buffer.writeInt(fluidTank.getFluidAmount());
        }
    }

    public static FluidTankGC readFluidTankGC(ByteBuf buffer, World world) {
        BlockPos pos = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
        TileEntity tile = world.getTileEntity(pos);
        int capacity = buffer.readInt();
        String fluidName = ByteBufUtils.readUTF8String(buffer);
        FluidTankGC fluidTank = new FluidTankGC(capacity, tile);
        int amount = buffer.readInt();

        if ("".equals(fluidName)) {
            fluidTank.setFluid(null);
        } else {
            Fluid fluid = FluidRegistry.getFluid(fluidName);
            fluidTank.setFluid(new FluidStack(fluid, amount));
        }

        return fluidTank;
    }

    public static FluidTank readFluidTank(ByteBuf buffer) {
        int capacity = buffer.readInt();
        String fluidName = ByteBufUtils.readUTF8String(buffer);
        FluidTank fluidTank = new FluidTank(capacity);
        int amount = buffer.readInt();

        if ("".equals(fluidName)) {
            fluidTank.setFluid(null);
        } else {
            Fluid fluid = FluidRegistry.getFluid(fluidName);
            fluidTank.setFluid(new FluidStack(fluid, amount));
        }

        return fluidTank;
    }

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
            return DoubleMath.fuzzyEquals((Double) a, (Double) b, 0.01);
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
        // We only need to clone mutable objects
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
