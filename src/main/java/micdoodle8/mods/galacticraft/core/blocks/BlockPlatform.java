/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;
import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPlatform;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class BlockPlatform extends BlockAdvancedTile implements IPartialSealableBlock, IShiftDescription, ISortableBlock {
    public static final PropertyEnum<EnumCorner> CORNER = PropertyEnum.create("type", EnumCorner.class);
    public static final float HEIGHT = 0.875F;
    protected static final AxisAlignedBB BOUNDING_BOX = new AxisAlignedBB(0.0D, 6 / 16.0D, 0.0D, 1.0D, HEIGHT, 1.0D);
    protected static final AxisAlignedBB BOUNDING_BOX_ZEROG = new AxisAlignedBB(0.0D, 6 / 16.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    public static boolean ignoreCollisionTests;

    public BlockPlatform(String assetName) {
        super(Material.IRON);
        this.setHardness(1.0F);
        this.setResistance(10.0F);
        this.setSoundType(SoundType.METAL);
        this.setTranslationKey(assetName);
        this.setDefaultState(this.blockState.getBaseState().withProperty(CORNER, EnumCorner.NONE));
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    private boolean checkAxis(World worldIn, BlockPos pos, Block block, EnumFacing facing) {
        int sameCount = 0;
        for (int i = 1; i <= 2; i++) {
            IBlockState bs = worldIn.getBlockState(pos.offset(facing, i));
            if (bs.getBlock() == block && bs.getValue(BlockPlatform.CORNER) == BlockPlatform.EnumCorner.NONE) {
                sameCount++;
            }
        }

        return sameCount > 1;
    }

    @Override
    public boolean canPlaceBlockOnSide(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull EnumFacing side) {
        final Block id = GCBlocks.platform;

        if (checkAxis(worldIn, pos, id, EnumFacing.EAST) || checkAxis(worldIn, pos, id, EnumFacing.WEST) || checkAxis(worldIn, pos, id, EnumFacing.NORTH)
                || checkAxis(worldIn, pos, id, EnumFacing.SOUTH)) {
            return false;
        }

        if (worldIn.getBlockState(pos.offset(EnumFacing.DOWN)).getBlock() == GCBlocks.platform && side == EnumFacing.UP) {
            return false;
        } else {
            return this.canPlaceBlockAt(worldIn, pos);
        }
    }

    @Override
    public boolean isOpaqueCube(@Nonnull IBlockState state) {
        return false;
    }

    @Override
    @Nonnull
    public BlockFaceShape getBlockFaceShape(@Nonnull IBlockAccess worldIn, @Nonnull IBlockState state, @Nonnull BlockPos pos, @Nonnull EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(@Nonnull IBlockState blockState, @Nonnull IBlockAccess blockAccess, @Nonnull BlockPos pos, @Nonnull EnumFacing side) {
        return true;
    }

    @Override
    public boolean doesSideBlockRendering(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing face) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @Nonnull
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    @Nonnull
    public EnumBlockRenderType getRenderType(@Nonnull IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public boolean isFullCube(@Nonnull IBlockState state) {
        return false;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityPlatform(meta);
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        final TileEntity var9 = worldIn.getTileEntity(pos);

        if (var9 instanceof TileEntityPlatform) {
            ((TileEntityPlatform) var9).onDestroy(var9);
        }

        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public boolean isSealed(World worldIn, BlockPos pos, EnumFacing direction) {
        return direction == EnumFacing.UP;
    }

    @Override
    public int damageDropped(@Nonnull IBlockState state) {
        return 0;
    }

    @Override
    public String getShiftDescription(int meta) {
        return GCCoreUtil.translate(this.getTranslationKey() + ".description");
    }

    @Override
    public boolean showDescription(int meta) {
        return true;
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(CORNER, EnumCorner.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(CORNER).getMeta();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, CORNER);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public void addCollisionBoxToList(@Nonnull IBlockState state, @Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull AxisAlignedBB mask, @Nonnull List<AxisAlignedBB> list, @Nullable Entity entityIn, boolean p_185477_7_) {
        if (ignoreCollisionTests) {
            return;
        }
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileEntityPlatform) {
            if (((TileEntityPlatform) te).noCollide()) {
                return;
            }
        }
        AxisAlignedBB axisalignedbb = state.getCollisionBoundingBox(worldIn, pos).offset(pos);

        if (mask.intersects(axisalignedbb)) {
            list.add(axisalignedbb);
        }
    }

    @Override
    @Nonnull
    public AxisAlignedBB getBoundingBox(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) {
        if (world instanceof World && ((World) world).provider instanceof IZeroGDimension) {
            return BOUNDING_BOX_ZEROG;
        }
        return BOUNDING_BOX;
    }

    @Override
    @Nonnull
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getSelectedBoundingBox(@Nonnull IBlockState bs, World worldIn, @Nonnull BlockPos pos) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileEntityPlatform) {
            if (((TileEntityPlatform) te).noCollide()) {
                if (bs.getBlock() == this && bs.getValue(BlockPlatform.CORNER) == BlockPlatform.EnumCorner.SE) {
                    return new AxisAlignedBB((double) pos.getX() + 9 / 16D, pos.getY(), (double) pos.getZ() + 9 / 16D, (double) pos.getX() + 1.0D, (double) pos.getY() + HEIGHT,
                            (double) pos.getZ() + 1.0D);
                } else {
                    return new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), (double) pos.getX() + 7 / 16D, (double) pos.getY() + HEIGHT, (double) pos.getZ() + 7 / 16D);
                }
            }
        }
        return super.getSelectedBoundingBox(bs, worldIn, pos);
    }

    public enum EnumCorner implements IStringSerializable {

        NONE(0, "none"), NW(1, "sw"), SW(2, "nw"), NE(3, "se"), SE(4, "ne");
        // Yes these labels are the wrong way round, n should be s! But the
        // BlockState model is hard-coded to work with this as it is.

        private final static EnumCorner[] values = values();
        @Getter
        private final int meta;
        private final String name;

        EnumCorner(int meta, String name) {
            this.meta = meta;
            this.name = name;
        }

        public static EnumCorner byMetadata(int meta) {
            return values[meta % values.length];
        }

        @Override
        @Nonnull
        public String getName() {
            return this.name;
        }
    }
}
