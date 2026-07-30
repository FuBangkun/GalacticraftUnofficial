/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.tile.IMachineSidesProperties;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricIngotCompressor;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import java.util.function.Supplier;

/**
 * A block for advanced types of POWERED Galacticraft machine with a base
 * building purpose - e.g. Advanced Compressor
 * <p>
 * Note: this DOES implement IMachineSides, in comparison with BlockMachine3
 * which does not
 */
public class BlockMachine4 extends BlockMachineBase {
    public static final PropertyEnum<EnumMachineAdvancedType> TYPE = PropertyEnum.create("type", EnumMachineAdvancedType.class);
    public static final IMachineSidesProperties MACHINESIDES_RENDERTYPE = IMachineSidesProperties.TWOFACES_HORIZ;
    public static final PropertyEnum<IMachineSidesProperties.MachineSidesModel> SIDES = MACHINESIDES_RENDERTYPE.asProperty;

    public BlockMachine4(String assetName) {
        super(assetName);
    }

    @Override
    protected void initialiseTypes() {
        this.types = EnumMachineAdvancedType.VALUES;
        this.typeBase = EnumMachineAdvancedType.VALUES[0];
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing enumfacing = EnumFacing.byHorizontalIndex(meta % 4);
        EnumMachineAdvancedType type = (EnumMachineAdvancedType) typeBase.fromMetadata(meta);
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

    public enum EnumMachineAdvancedType implements EnumMachineBase<EnumMachineAdvancedType>, IStringSerializable {

        ADVANCED_COMPRESSOR(0, "advanced_compressor", () -> new TileEntityElectricIngotCompressor(true), "tile.compressor_advanced.description", "tile.machine4.11");

        // Public immutable cached array following standard naming conventions
        public static final EnumMachineAdvancedType[] VALUES = values();

        private final int meta;
        private final String name;
        private final Supplier<TileEntity> tileSupplier; // Standard Supplier replacing custom functional interface
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineAdvancedType(int meta, String name, Supplier<TileEntity> tileSupplier, String key, String blockName) {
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
        public EnumMachineAdvancedType fromMetadata(int meta) {
            return meta / 4 == 0 ? ADVANCED_COMPRESSOR : VALUES[0];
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