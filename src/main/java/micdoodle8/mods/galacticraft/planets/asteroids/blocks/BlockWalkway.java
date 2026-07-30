/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.BlockTransmitter;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAluminumWire;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.tile.TileEntityNull;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockWalkway extends BlockTransmitter implements ITileEntityProvider, IShiftDescription, ISortableBlock {
    public static final PropertyEnum<EnumWalkwayType> WALKWAY_TYPE = PropertyEnum.create("type", EnumWalkwayType.class);
    protected static final AxisAlignedBB AABB_UNCONNECTED = new AxisAlignedBB(0.0, 0.32, 0.0, 1.0, 1.0, 1.0);
    protected static final AxisAlignedBB AABB_CONNECTED_DOWN = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);

    public BlockWalkway(String assetName) {
        super(Material.IRON);
        this.setHardness(1.0F);
        this.setTranslationKey(assetName);
        this.setSoundType(SoundType.METAL);
        this.hasTileEntity = true;
        this.setDefaultState(this.blockState.getBaseState().withProperty(WALKWAY_TYPE, EnumWalkwayType.WALKWAY));
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    public AxisAlignedBB getBoundingBox(@Nonnull IBlockState state, @Nonnull IBlockAccess source, @Nonnull BlockPos pos) {
        state = this.getActualState(state, source, pos);

        if (state.getValue(DOWN)) {
            return AABB_CONNECTED_DOWN;
        }

        return AABB_UNCONNECTED;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(@Nonnull IBlockState blockState, @Nonnull IBlockAccess blockAccess, @Nonnull BlockPos pos, @Nonnull EnumFacing side) {
        return true;
    }

    @Override
    public boolean isOpaqueCube(@Nonnull IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(@Nonnull IBlockState state) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(@Nonnull IBlockAccess worldIn, @Nonnull IBlockState state, @Nonnull BlockPos pos, @Nonnull EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean canPlaceTorchOnTop(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) {
        return true;
    }

    @Override
    public boolean isNormalCube(IBlockState state) {
        return state.getMaterial().blocksMovement() && state.isFullCube();
    }

    @Override
    public TileEntity createNewTileEntity(@Nonnull World worldIn, int metadata) {
        if (metadata == EnumWalkwayType.WALKWAY_PIPE.getMeta()) {
            return new TileEntityFluidPipe();
        }

        if (metadata == EnumWalkwayType.WALKWAY_WIRE.getMeta()) {
            return new TileEntityAluminumWire(2);
        }

        return new TileEntityNull();
    }

    @Override
    public NetworkType getNetworkType(IBlockState state) {
        if (state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_PIPE) {
            return NetworkType.FLUID;
        }

        if (state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_PIPE) {
            return NetworkType.POWER;
        }

        return null;
    }

    @Override
    public String getShiftDescription(int meta) {
        if (meta == EnumWalkwayType.WALKWAY.getMeta()) {
            return GCCoreUtil.translate("tile.walkway.walkway.description");
        } else if (meta == EnumWalkwayType.WALKWAY_WIRE.getMeta()) {
            return GCCoreUtil.translate("tile.walkway.walkway_wire.description");
        } else if (meta == EnumWalkwayType.WALKWAY_PIPE.getMeta()) {
            return GCCoreUtil.translate("tile.walkway.walkway_pipe.description");
        }

        return "";
    }

    @Override
    public boolean showDescription(int meta) {
        return true;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, WALKWAY_TYPE, NORTH, EAST, SOUTH, WEST, DOWN);
    }

    @Nonnull
    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos) {
        Object[] connectable = new Object[EnumFacing.VALUES.length];

        TileEntity tileEntity = null;

        if (state.getValue(WALKWAY_TYPE) != EnumWalkwayType.WALKWAY) {
            tileEntity = worldIn.getTileEntity(pos);
        }
        for (EnumFacing direction : EnumFacing.VALUES) {
            if (direction == EnumFacing.UP || (direction == EnumFacing.DOWN && tileEntity == null)) {
                continue;
            }

            if (state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY) {
                BlockPos neighbour = pos.offset(direction);
                Block block = worldIn.getBlockState(neighbour).getBlock();

                if (block == this || worldIn.getBlockState(neighbour).isSideSolid(worldIn, neighbour, direction.getOpposite())) {
                    connectable[direction.ordinal()] = block;
                }
            } else if (tileEntity != null && state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_PIPE) {
                connectable = OxygenUtil.getAdjacentFluidConnections(tileEntity);
            } else if (tileEntity != null && state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_WIRE) {
                connectable = EnergyUtil.getAdjacentPowerConnections(tileEntity);
            }
        }

        return state.withProperty(NORTH, connectable[EnumFacing.NORTH.ordinal()] != null).withProperty(EAST, connectable[EnumFacing.EAST.ordinal()] != null)
                .withProperty(SOUTH, connectable[EnumFacing.SOUTH.ordinal()] != null).withProperty(WEST, connectable[EnumFacing.WEST.ordinal()] != null)
                .withProperty(DOWN, connectable[EnumFacing.DOWN.ordinal()] != null);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(WALKWAY_TYPE, EnumWalkwayType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(WALKWAY_TYPE).getMeta();
    }

    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, NonNullList<ItemStack> list) {
        list.add(new ItemStack(this, 1, 0));
        list.add(new ItemStack(this, 1, 1));
        list.add(new ItemStack(this, 1, 2));
    }

    @Override
    public int damageDropped(@Nonnull IBlockState state) {
        return this.getMetaFromState(state);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.GENERAL;
    }

    public enum EnumWalkwayType implements IStringSerializable {

        WALKWAY(0, "walkway"), WALKWAY_WIRE(1, "walkway_wire"), WALKWAY_PIPE(2, "walkway_pipe");

        private final static EnumWalkwayType[] values = values();
        @Getter
        private final int meta;
        private final String name;

        EnumWalkwayType(int meta, String name) {
            this.meta = meta;
            this.name = name;
        }

        public static EnumWalkwayType byMetadata(int meta) {
            return values[meta % values.length];
        }

        @Override
        public String getName() {
            return this.name;
        }
    }
}
