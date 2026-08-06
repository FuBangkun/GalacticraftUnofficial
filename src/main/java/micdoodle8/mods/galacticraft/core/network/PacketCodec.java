package micdoodle8.mods.galacticraft.core.network;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorage;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fml.common.network.ByteBufUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Type-safe codec for encoding/decoding values to/from ByteBuf.
 * <p>
 * Each codec is a stateless function pair, implemented as a singleton
 * constant for zero allocation.
 *
 * @param <T> the type this codec handles
 */
public interface PacketCodec<T> {
    PacketCodec<Integer> INT = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, Integer v) {
            buf.writeInt(v);
        }

        @Override
        public Integer decode(ByteBuf buf) {
            return buf.readInt();
        }
    };
    PacketCodec<Long> LONG = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, Long v) {
            buf.writeLong(v);
        }

        @Override
        public Long decode(ByteBuf buf) {
            return buf.readLong();
        }
    };

    // ========== Transform ==========
    PacketCodec<Float> FLOAT = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, Float v) {
            buf.writeFloat(v);
        }

        @Override
        public Float decode(ByteBuf buf) {
            return buf.readFloat();
        }
    };

    // ========== Pre-defined codecs ==========
    PacketCodec<Double> DOUBLE = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, Double v) {
            buf.writeDouble(v);
        }

        @Override
        public Double decode(ByteBuf buf) {
            return buf.readDouble();
        }
    };
    PacketCodec<Boolean> BOOLEAN = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, Boolean v) {
            buf.writeBoolean(v);
        }

        @Override
        public Boolean decode(ByteBuf buf) {
            return buf.readBoolean();
        }
    };
    PacketCodec<String> STRING = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, String v) {
            ByteBufUtils.writeUTF8String(buf, v);
        }

        @Override
        public String decode(ByteBuf buf) {
            return ByteBufUtils.readUTF8String(buf);
        }
    };
    PacketCodec<UUID> UUID = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, java.util.UUID v) {
            NetworkUtil.writeUUID(buf, v);
        }

        @Override
        public java.util.UUID decode(ByteBuf buf) {
            return NetworkUtil.readUUID(buf);
        }
    };
    PacketCodec<BlockPos> BLOCKPOS = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, BlockPos v) {
            NetworkUtil.writeBlockPos(buf, v);
        }

        @Override
        public BlockPos decode(ByteBuf buf) {
            return NetworkUtil.readBlockPos(buf);
        }
    };
    PacketCodec<BlockVec3> BLOCKVEC3 = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, BlockVec3 v) {
            NetworkUtil.writeBlockVec3(buf, v);
        }

        @Override
        public BlockVec3 decode(ByteBuf buf) {
            return NetworkUtil.readBlockVec3(buf);
        }
    };
    PacketCodec<Vector3> VECTOR3 = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, Vector3 v) {
            NetworkUtil.writeVector3(buf, v);
        }

        @Override
        public Vector3 decode(ByteBuf buf) {
            return NetworkUtil.readVector3(buf);
        }
    };
    PacketCodec<EnumFacing> ENUM_FACING = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, EnumFacing v) {
            NetworkUtil.writeEnumFacing(buf, v);
        }

        @Override
        public EnumFacing decode(ByteBuf buf) {
            return NetworkUtil.readEnumFacing(buf);
        }
    };
    PacketCodec<EnumDyeColor> DYE_COLOR = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, EnumDyeColor v) {
            NetworkUtil.writeDyeColor(buf, v);
        }

        @Override
        public EnumDyeColor decode(ByteBuf buf) {
            return NetworkUtil.readDyeColor(buf);
        }
    };
    PacketCodec<NBTTagCompound> NBT = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, NBTTagCompound v) {
            NetworkUtil.writeNBT(buf, v);
        }

        @Override
        public NBTTagCompound decode(ByteBuf buf) {
            return NetworkUtil.readNBT(buf);
        }
    };
    PacketCodec<ItemStack> ITEMSTACK = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, ItemStack v) {
            NetworkUtil.writeItemStack(buf, v);
        }

        @Override
        public ItemStack decode(ByteBuf buf) {
            return NetworkUtil.readItemStack(buf);
        }
    };
    PacketCodec<EnergyStorage> ENERGY = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, EnergyStorage v) {
            NetworkUtil.writeEnergyStorage(buf, v);
        }

        @Override
        public EnergyStorage decode(ByteBuf buf) {
            return NetworkUtil.readEnergyStorage(buf);
        }
    };
    PacketCodec<FluidTank> FLUID_TANK = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, FluidTank v) {
            NetworkUtil.writeFluidTank(buf, v);
        }

        @Override
        public FluidTank decode(ByteBuf buf) {
            return NetworkUtil.readFluidTank(buf);
        }
    };
    PacketCodec<int[]> INT_ARRAY = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, int[] v) {
            NetworkUtil.writeIntArray(buf, v);
        }

        @Override
        public int[] decode(ByteBuf buf) {
            return NetworkUtil.readIntArray(buf);
        }
    };
    PacketCodec<String[]> STRING_ARRAY = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, String[] v) {
            NetworkUtil.writeStringArray(buf, v);
        }

        @Override
        public String[] decode(ByteBuf buf) {
            return NetworkUtil.readStringArray(buf);
        }
    };
    PacketCodec<Integer[]> INTEGER_ARRAY = new PacketCodec<>() {
        @Override
        public void encode(ByteBuf buf, Integer[] v) {
            buf.writeInt(v.length);
            for (Integer i : v) {
                buf.writeInt(i);
            }
        }

        @Override
        public Integer[] decode(ByteBuf buf) {
            int size = buf.readInt();
            Integer[] result = new Integer[size];
            for (int i = 0; i < size; i++) {
                result[i] = buf.readInt();
            }
            return result;
        }
    };

    // Note: FluidTankGC requires World context for decode, so it's not a simple codec
    // Use NetworkUtil.writeFluidTankGC / readFluidTankGC directly where needed

    // ========== Array codecs ==========

    static <T> PacketCodec<Optional<T>> optional(PacketCodec<T> inner) {
        return new PacketCodec<>() {
            @Override
            public void encode(ByteBuf buf, Optional<T> value) {
                buf.writeBoolean(value.isPresent());
                value.ifPresent(v -> inner.encode(buf, v));
            }

            @Override
            public Optional<T> decode(ByteBuf buf) {
                return buf.readBoolean() ? Optional.of(inner.decode(buf)) : Optional.empty();
            }
        };
    }

    static <T> PacketCodec<List<T>> listOf(PacketCodec<T> inner) {
        return new PacketCodec<>() {
            @Override
            public void encode(ByteBuf buf, List<T> value) {
                NetworkUtil.writeVarInt(buf, value.size());
                value.forEach(v -> inner.encode(buf, v));
            }

            @Override
            public List<T> decode(ByteBuf buf) {
                int size = NetworkUtil.readVarInt(buf);
                List<T> result = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    result.add(inner.decode(buf));
                }
                return result;
            }
        };
    }

    static <T> PacketCodec<T[]> arrayOf(PacketCodec<T> inner, IntFunction<T[]> generator) {
        return new PacketCodec<>() {
            @Override
            public void encode(ByteBuf buf, T[] value) {
                NetworkUtil.writeVarInt(buf, value.length);
                for (T v : value) {
                    inner.encode(buf, v);
                }
            }

            @Override
            public T[] decode(ByteBuf buf) {
                int size = NetworkUtil.readVarInt(buf);
                T[] result = generator.apply(size);
                for (int i = 0; i < size; i++) {
                    result[i] = inner.decode(buf);
                }
                return result;
            }
        };
    }

    // ========== Combinators ==========

    void encode(ByteBuf buf, T value);

    T decode(ByteBuf buf);

    default <R> PacketCodec<R> xmap(Function<R, T> to, Function<T, R> from) {
        return new PacketCodec<>() {
            @Override
            public void encode(ByteBuf buf, R value) {
                PacketCodec.this.encode(buf, to.apply(value));
            }

            @Override
            public R decode(ByteBuf buf) {
                return from.apply(PacketCodec.this.decode(buf));
            }
        };
    }
}
