/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPlayerDetector;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockConcealedDetector extends Block implements ISortableBlock, ITileEntityProvider {
    public static final PropertyInteger VARIANT = PropertyInteger.create("var", 0, 1);
    public static final PropertyInteger FACING = PropertyInteger.create("facing", 0, 3);
    public static final PropertyBool DETECTED = PropertyBool.create("det");

    public BlockConcealedDetector(String assetName) {
        super(Material.IRON);
        this.setHardness(1.0F);
        this.setSoundType(SoundType.METAL);
        this.blockResistance = 15F;
        this.setTranslationKey(assetName);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, 0).withProperty(VARIANT, 0).withProperty(DETECTED, false));
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    @Nonnull
    public IBlockState getStateForPlacement(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull EnumFacing facing, float hitX, float hitY, float hitZ, int damage, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getHorizontalIndex());
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        int facing = meta & 3;
        int var = (meta >> 2) & 1;
        return this.getDefaultState().withProperty(FACING, facing).withProperty(VARIANT, var).withProperty(DETECTED, meta >= 8);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING) + state.getValue(VARIANT) * 4 + (state.getValue(DETECTED) ? 8 : 0);
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, VARIANT, DETECTED);
    }

    @Override
    public int getLightOpacity(@Nonnull IBlockState state) {
        return 0;
    }

    @Override
    public boolean isOpaqueCube(@Nonnull IBlockState state) {
        return true;
    }

    @Override
    public boolean isFullCube(@Nonnull IBlockState state) {
        return true;
    }

    @Override
    public boolean isSideSolid(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing side) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(@Nonnull World worldIn, int meta) {
        return new TileEntityPlayerDetector();
    }

    @Override
    public boolean canProvidePower(@Nonnull IBlockState state) {
        return true;
    }

    @Override
    public int getWeakPower(@Nonnull IBlockState state, @Nonnull IBlockAccess worldIn, @Nonnull BlockPos pos, @Nonnull EnumFacing side) {
        if (worldIn instanceof World && RedstoneUtil.isBlockReceivingDirectRedstone((World) worldIn, pos)) {
            return 0;
        }

        return worldIn.getBlockState(pos).getValue(DETECTED) ? 0 : 15;
    }

    public void updateState(World worldObj, BlockPos pos, boolean result) {
        IBlockState bs = worldObj.getBlockState(pos);
        if (result != bs.getValue(DETECTED)) {
            worldObj.setBlockState(pos, bs.withProperty(DETECTED, result), 3);
        }
    }

    @Override
    public int quantityDropped(@Nonnull Random random) {
        return 0;
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }
}
