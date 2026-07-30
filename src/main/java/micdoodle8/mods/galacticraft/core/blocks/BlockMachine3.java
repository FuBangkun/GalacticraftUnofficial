/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPainter;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;

import java.util.function.Supplier;

/**
 * A block for several types of UNPOWERED Galacticraft machine with a base
 * building purpose - e.g. Painter
 * <p>
 * Note: does not implement IMachineSides
 */
public class BlockMachine3 extends BlockMachineBase {
    public static final PropertyEnum<EnumMachineBuildingType> TYPE = PropertyEnum.create("type", EnumMachineBuildingType.class);

    public BlockMachine3(String assetName) {
        super(assetName);
    }

    @Override
    protected void initialiseTypes() {
        this.types = EnumMachineBuildingType.VALUES;
        this.typeBase = EnumMachineBuildingType.VALUES[0];
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing enumfacing = EnumFacing.byHorizontalIndex(meta % 4);
        EnumMachineBuildingType type = (EnumMachineBuildingType) typeBase.fromMetadata(meta);
        return this.getDefaultState().withProperty(FACING, enumfacing).withProperty(TYPE, type);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() + state.getValue(TYPE).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, TYPE);
    }

    public enum EnumMachineBuildingType implements EnumMachineBase<EnumMachineBuildingType>, IStringSerializable {

        PAINTER(0, "painter", TileEntityPainter::new, "tile.painter.description", "tile.machine3.9");

        // Cached array constant following Java naming conventions to prevent array clone allocations
        public static final EnumMachineBuildingType[] VALUES = values();

        private final int meta;
        private final String name;
        private final Supplier<TileEntity> tileSupplier; // Replacing custom functional interface with standard JDK Supplier
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineBuildingType(int meta, String name, Supplier<TileEntity> tileSupplier, String key, String blockName) {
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
        public EnumMachineBuildingType fromMetadata(int meta) {
            int index = meta / 4;
            return index == 0 ? PAINTER : VALUES[index % VALUES.length];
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