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
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricFurnace;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEnergyStorageModule;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.function.IntFunction;

public class BlockMachineTiered extends BlockMachineBase {
    public static final PropertyEnum<EnumTieredMachineType> TYPE = PropertyEnum.create("type", EnumTieredMachineType.class);
    public static final PropertyInteger FILL_VALUE = PropertyInteger.create("fill_value", 0, 33);
    public static final IMachineSidesProperties MACHINESIDES_RENDERTYPE = IMachineSidesProperties.TWOFACES_HORIZ;
    public static final PropertyEnum<IMachineSidesProperties.MachineSidesModel> SIDES = MACHINESIDES_RENDERTYPE.asProperty;

    public BlockMachineTiered(String assetName) {
        super(assetName);
    }

    @Override
    protected void initialiseTypes() {
        this.types = EnumTieredMachineType.VALUES;
        this.typeBase = EnumTieredMachineType.VALUES[0];
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        TileEntity tile = super.createTileEntity(world, state);
        if (tile != null) {
            tile.setWorld(world);
        }
        return tile;
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing enumfacing = EnumFacing.byHorizontalIndex(meta % 4);
        EnumTieredMachineType type = (EnumTieredMachineType) typeBase.fromMetadata(meta);
        return this.getDefaultState().withProperty(FACING, enumfacing).withProperty(TYPE, type);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() + state.getValue(TYPE).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, TYPE, FILL_VALUE, SIDES);
    }

    @Override
    @Nonnull
    public IBlockState getActualState(@Nonnull IBlockState state, IBlockAccess worldIn, @Nonnull BlockPos pos) {
        TileEntity tile = worldIn.getTileEntity(pos);
        state = IMachineSides.addPropertyForTile(state, tile, MACHINESIDES_RENDERTYPE, SIDES);

        // Pattern matching for instanceof eliminates explicit type casting
        if (tile instanceof TileEntityEnergyStorageModule energyModule) {
            int energyLevel = energyModule.scaledEnergyLevel;
            if (state.getValue(TYPE) == EnumTieredMachineType.STORAGE_CLUSTER) {
                energyLevel += 17;
            }
            return state.withProperty(FILL_VALUE, energyLevel);
        }
        return state.withProperty(FILL_VALUE, 0);
    }

    public enum EnumTieredMachineType implements EnumMachineBase<EnumTieredMachineType>, IStringSerializable {
        STORAGE_MODULE(0, "energy_storage", TileEntityEnergyStorageModule::new, "tile.energy_storage_module_tier1.description", "tile.machine.1"),
        ELECTRIC_FURNACE(4, "electric_furnace", TileEntityElectricFurnace::new, "tile.electric_furnace_tier1.description", "tile.machine.2"),
        STORAGE_CLUSTER(8, "cluster_storage", TileEntityEnergyStorageModule::new, "tile.energy_storage_module_tier2.description", "tile.machine.8"),
        ARC_FURNACE(12, "arc_furnace", TileEntityElectricFurnace::new, "tile.electric_furnace_tier2.description", "tile.machine.7");

        // Public immutable cached array to avoid repeated array cloning from values()
        public static final EnumTieredMachineType[] VALUES = values();

        private final int meta;
        private final String name;
        private final String shiftDescriptionKey;
        private final String blockName;
        private final IntFunction<TileEntity> tileFactory; // Replaced custom functional interface with JDK IntFunction

        EnumTieredMachineType(int meta, String name, IntFunction<TileEntity> tileFactory, String key, String blockName) {
            this.meta = meta;
            this.name = name;
            this.tileFactory = tileFactory;
            this.shiftDescriptionKey = key;
            this.blockName = blockName;
        }

        @Override
        public int getMetadata() {
            return this.meta;
        }

        @Override
        public EnumMachineBase<EnumTieredMachineType> fromMetadata(int meta) {
            return switch ((meta / 4) % VALUES.length) {
                case 0 -> STORAGE_MODULE;
                case 1 -> ELECTRIC_FURNACE;
                case 2 -> STORAGE_CLUSTER;
                case 3 -> ARC_FURNACE;
                default -> VALUES[0];
            };
        }

        @Override
        @Nonnull
        public String getName() {
            return this.name;
        }

        @Override
        public TileEntity tileConstructor() {
            int tier = this.meta / 8 + 1;
            return this.tileFactory.apply(tier);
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