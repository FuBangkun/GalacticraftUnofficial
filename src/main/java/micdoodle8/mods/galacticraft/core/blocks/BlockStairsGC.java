/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BlockStairsGC extends BlockStairs implements ISortableBlock {
    public BlockStairsGC(String name, IBlockState state) {
        super(state);
        this.setTranslationKey(name);
        this.useNeighborBrightness = true;
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    // Correct bugged version in vanilla Minecraft
    private static BlockStairs.EnumShape getStairsShape(IBlockState state, IBlockAccess worldIn, BlockPos pos) {
        EnumFacing enumfacing = state.getValue(FACING);
        IBlockState iblockstate = worldIn.getBlockState(pos.offset(enumfacing));
        boolean top = state.getValue(HALF) == EnumHalf.TOP;

        if (isBlockStairs(iblockstate) && state.getValue(HALF) == iblockstate.getValue(HALF)) {
            EnumFacing enumfacing1 = iblockstate.getValue(FACING);

            if (enumfacing1.getAxis() != state.getValue(FACING).getAxis() && isDifferentStairs(state, worldIn, pos, enumfacing1.getOpposite())) {
                if (enumfacing1 == (top ? enumfacing.rotateY() : enumfacing.rotateYCCW())) {
                    return BlockStairs.EnumShape.OUTER_LEFT;
                }

                return BlockStairs.EnumShape.OUTER_RIGHT;
            }
        }

        IBlockState iblockstate1 = worldIn.getBlockState(pos.offset(enumfacing.getOpposite()));

        if (isBlockStairs(iblockstate1) && state.getValue(HALF) == iblockstate1.getValue(HALF)) {
            EnumFacing enumfacing2 = iblockstate1.getValue(FACING);

            if (enumfacing2.getAxis() != state.getValue(FACING).getAxis() && isDifferentStairs(state, worldIn, pos, enumfacing2)) {
                if (enumfacing2 == (top ? enumfacing.rotateY() : enumfacing.rotateYCCW())) {
                    return BlockStairs.EnumShape.INNER_LEFT;
                }

                return BlockStairs.EnumShape.INNER_RIGHT;
            }
        }

        return BlockStairs.EnumShape.STRAIGHT;
    }

    private static boolean isDifferentStairs(IBlockState state, IBlockAccess worldIn, BlockPos pos, EnumFacing side) {
        IBlockState iblockstate = worldIn.getBlockState(pos.offset(side));
        return !isBlockStairs(iblockstate) || iblockstate.getValue(FACING) != state.getValue(FACING) || iblockstate.getValue(HALF) != state.getValue(HALF);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.STAIRS;
    }

    // Override the interaction with StructuredComponent to do nothing here,
    // otherwise messes up our Abandoned Base generation code merged from 1.8.9
    @Override
    @Nonnull
    public IBlockState withRotation(@Nonnull IBlockState state, @Nonnull Rotation rot) {
        return state;
    }

    // Override the interaction with StructuredComponent to do nothing here,
    // otherwise messes up our Abandoned Base generation code merged from 1.8.9
    @Override
    @Nonnull
    public IBlockState withMirror(@Nonnull IBlockState state, @Nonnull Mirror mirrorIn) {
        return state;
    }

    @Override
    @Nonnull
    public IBlockState getActualState(IBlockState state, @Nonnull IBlockAccess worldIn, @Nonnull BlockPos pos) {
        return state.withProperty(SHAPE, getStairsShape(state, worldIn, pos));
    }
}
