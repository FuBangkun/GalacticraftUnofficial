/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.tile.*;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import java.util.function.Supplier;

public class BlockMachine2 extends BlockMachineBase {
    public static final PropertyEnum<EnumMachineExtendedType> TYPE = PropertyEnum.create("type", EnumMachineExtendedType.class);
    public static final IMachineSidesProperties MACHINESIDES_RENDERTYPE = IMachineSidesProperties.TWOFACES_HORIZ;
    public static final PropertyEnum<IMachineSidesProperties.MachineSidesModel> SIDES = MACHINESIDES_RENDERTYPE.asProperty;

    public BlockMachine2(String assetName) {
        super(assetName);
    }

    @Override
    protected void initialiseTypes() {
        this.types = EnumMachineExtendedType.VALUES;
        this.typeBase = EnumMachineExtendedType.VALUES[0];
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing enumfacing = EnumFacing.byHorizontalIndex(meta % 4);
        EnumMachineExtendedType type = (EnumMachineExtendedType) typeBase.fromMetadata(meta);
        return this.getDefaultState().withProperty(FACING, enumfacing).withProperty(TYPE, type);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() + state.getValue(TYPE).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, TYPE, SIDES);
    }

    @Override
    @Nonnull
    public IBlockState getActualState(@Nonnull IBlockState state, IBlockAccess worldIn, @Nonnull BlockPos pos) {
        TileEntity tile = worldIn.getTileEntity(pos);
        return IMachineSides.addPropertyForTile(state, tile, MACHINESIDES_RENDERTYPE, SIDES);
    }

    public enum EnumMachineExtendedType implements EnumMachineBase<EnumMachineExtendedType>, IStringSerializable {
        ELECTRIC_COMPRESSOR(0, "electric_ingot_compressor", TileEntityElectricIngotCompressor::new, "tile.compressor_electric.description", "tile.machine2.4"),
        CIRCUIT_FABRICATOR(4, "circuit_fabricator", TileEntityCircuitFabricator::new, "tile.circuit_fabricator.description", "tile.machine2.5"),
        OXYGEN_STORAGE(8, "oxygen_storage_module", TileEntityOxygenStorageModule::new, "tile.oxygen_storage_module.description", "tile.machine2.6"),
        DECONSTRUCTOR(12, "deconstructor", TileEntityDeconstructor::new, "tile.deconstructor.description", "tile.machine2.10");

        public static final EnumMachineExtendedType[] VALUES = values();

        private final int meta;
        private final String name;
        private final Supplier<TileEntity> tileSupplier;
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineExtendedType(int meta, String name, Supplier<TileEntity> tileSupplier, String key, String blockName) {
            this.meta = meta;
            this.name = name;
            this.tileSupplier = tileSupplier;
            this.shiftDescriptionKey = key;
            this.blockName = blockName;
        }

        @Override
        public int getMetadata() {
            return this.meta;
        }

        @Override
        public EnumMachineExtendedType fromMetadata(int meta) {
            return switch (meta / 4) {
                case 0 -> ELECTRIC_COMPRESSOR;
                case 1 -> CIRCUIT_FABRICATOR;
                case 2 -> OXYGEN_STORAGE;
                case 3 -> DECONSTRUCTOR;
                default -> VALUES[(meta / 4) % VALUES.length];
            };
        }

        @Override
        @Nonnull
        public String getName() {
            return this.name;
        }

        @Override
        public TileEntity tileConstructor() {
            return this.tileSupplier.get();
        }

        @Override
        public String getShiftDescriptionKey() {
            return this.shiftDescriptionKey;
        }

        @Override
        public String getTranslationKey() {
            return this.blockName;
        }
    }
}