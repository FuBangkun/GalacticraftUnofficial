/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCoalGenerator;
import micdoodle8.mods.galacticraft.core.tile.TileEntityIngotCompressor;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;
import java.util.function.Supplier;

public class BlockMachine extends BlockMachineBase {
    public static final PropertyEnum<EnumMachineType> TYPE = PropertyEnum.create("type", EnumMachineType.class);

    public BlockMachine(String assetName) {
        super(assetName);
    }

    @Override
    protected void initialiseTypes() {
        this.types = EnumMachineType.VALUES;
        this.typeBase = EnumMachineType.VALUES[0];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(@Nonnull IBlockState stateIn, World worldIn, @Nonnull BlockPos pos, @Nonnull Random rand) {
        if (worldIn.getTileEntity(pos) instanceof TileEntityCoalGenerator tileEntity && tileEntity.heatGJperTick > 0) {
            double particlePosX = pos.getX() + 0.5;
            double particlePosY = pos.getY() + rand.nextFloat() * 0.375;
            double particlePosZ = pos.getZ() + 0.5;
            double particleSize0 = 0.52;
            double particleSize1 = rand.nextFloat() * 0.6 - 0.3;

            record Offset(double x, double z) {}

            Offset offset = switch (stateIn.getValue(FACING)) {
                case NORTH -> new Offset(particleSize1, -particleSize0);
                case EAST  -> new Offset(particleSize0,  particleSize1);
                case SOUTH -> new Offset(particleSize1,  particleSize0);
                case WEST  -> new Offset(-particleSize0, particleSize1);
                default    -> new Offset(0.0, 0.0);
            };

            double spawnX = particlePosX + offset.x();
            double spawnZ = particlePosZ + offset.z();

            worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, spawnX, particlePosY, spawnZ, 0.0, 0.0, 0.0);
            worldIn.spawnParticle(EnumParticleTypes.FLAME, spawnX, particlePosY, spawnZ, 0.0, 0.0, 0.0);
        }
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing enumfacing = EnumFacing.byHorizontalIndex(meta % 4);
        EnumMachineType type = (EnumMachineType) typeBase.fromMetadata(meta);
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

    public enum EnumMachineType implements EnumMachineBase<EnumMachineType>, IStringSerializable {

        COAL_GENERATOR(0, "coal_generator", TileEntityCoalGenerator::new, "tile.coal_generator.description", "tile.machine.0"),
        COMPRESSOR(12, "ingot_compressor", TileEntityIngotCompressor::new, "tile.compressor.description", "tile.machine.3");

        public static final EnumMachineType[] VALUES = values();

        private final int meta;
        private final String name;
        private final Supplier<TileEntity> tileSupplier;
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineType(int meta, String name, Supplier<TileEntity> tileSupplier, String key, String blockName) {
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
        public EnumMachineType fromMetadata(int meta) {
            if (meta / 4 == 3) {
                return COMPRESSOR;
            }
            return COAL_GENERATOR;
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