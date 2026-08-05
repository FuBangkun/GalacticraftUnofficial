/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.blocks;

import com.google.common.base.Predicate;
import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3Dim;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class BlockBasicMoon extends Block implements IDetectableResource, ITerraformableBlock, ISortableBlock {
    public static final PropertyEnum<EnumBlockBasicMoon> BASIC_TYPE_MOON = PropertyEnum.create("basictypemoon", EnumBlockBasicMoon.class);

    public BlockBasicMoon(String assetName) {
        super(Material.ROCK);
        this.blockHardness = 1.5F;
        this.blockResistance = 2.5F;
        this.setDefaultState(this.blockState.getBaseState().withProperty(BASIC_TYPE_MOON, EnumBlockBasicMoon.ORE_COPPER_MOON));
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    public float getExplosionResistance(World world, @Nonnull BlockPos pos, Entity exploder, @Nonnull Explosion explosion) {
        EnumBlockBasicMoon type = world.getBlockState(pos).getValue(BASIC_TYPE_MOON);

        if (type == EnumBlockBasicMoon.MOON_STONE) {
            return 6.0F;
        } else if (type == EnumBlockBasicMoon.ORE_COPPER_MOON || type == EnumBlockBasicMoon.ORE_TIN_MOON) {
            return 3.0F;
        }

        return this.blockResistance / 5.0F;
    }

    @Override
    public float getBlockHardness(IBlockState blockState, @Nonnull World worldIn, @Nonnull BlockPos pos) {
        EnumBlockBasicMoon type = blockState.getValue(BASIC_TYPE_MOON);

        if (type == EnumBlockBasicMoon.MOON_DIRT || type == EnumBlockBasicMoon.MOON_TURF) {
            return 0.5F;
        }

        if (type == EnumBlockBasicMoon.ORE_COPPER_MOON || type == EnumBlockBasicMoon.ORE_TIN_MOON) {
            return 5.0F;
        }

        return this.blockHardness;
    }

    @Override
    public boolean canHarvestBlock(IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        IBlockState bs = world.getBlockState(pos);
        if (bs.getBlock() != this) {
            return false;
        }
        EnumBlockBasicMoon type = bs.getValue(BASIC_TYPE_MOON);
        if (type == EnumBlockBasicMoon.MOON_DIRT || type == EnumBlockBasicMoon.MOON_TURF) {
            return true;
        }

        return super.canHarvestBlock(world, pos, player);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return getMetaFromState(state);
    }

    // TODO
    @Override
    public int quantityDropped(IBlockState state, int fortune, @Nonnull Random random) {
        return 1;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (EnumBlockBasicMoon type : EnumBlockBasicMoon.values()) {
            list.add(new ItemStack(this, 1, type.getMetadata()));
        }
    }

    @Override
    public boolean isValueable(IBlockState state) {
        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);
        return switch (type) {
            case ORE_COPPER_MOON, ORE_TIN_MOON -> true;
            default -> false;
        };
    }

    @Override
    public boolean canSustainPlant(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing direction, @Nonnull IPlantable plantable) {
        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);

        if (type != EnumBlockBasicMoon.MOON_TURF) {
            return false;
        }

        plantable.getPlant(world, pos.offset(EnumFacing.UP));

        return plantable instanceof BlockFlower;
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        EnumBlockBasicMoon type = world.getBlockState(pos).getValue(BASIC_TYPE_MOON);

        if (type == EnumBlockBasicMoon.MOON_TURF) {
            BlockPos above = pos.offset(EnumFacing.UP);
            IBlockState stateAbove = world.getBlockState(above);
            return stateAbove.getBlock().isAir(stateAbove, world, above);
        }

        return false;
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        return new ItemStack(Item.getItemFromBlock(this), 1, this.getMetaFromState(state));
    }

    @Override
    public void breakBlock(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state) {
        super.breakBlock(worldIn, pos, state);
        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);

        if (!worldIn.isRemote && type == EnumBlockBasicMoon.MOON_TURF) {
            Map<Long, List<Footprint>> footprintChunkMap = TickHandlerServer.serverFootprintMap.get(GCDimensionUtil.getDimensionID(worldIn));

            if (footprintChunkMap != null) {
                long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
                List<Footprint> footprintList = footprintChunkMap.get(chunkKey);

                if (footprintList != null && !footprintList.isEmpty()) {
                    List<Footprint> toRemove = new ArrayList<>();

                    for (Footprint footprint : footprintList) {
                        if (footprint.position.x > pos.getX() && footprint.position.x < pos.getX() + 1 && footprint.position.z > pos.getZ() && footprint.position.z < pos.getZ() + 1) {
                            toRemove.add(footprint);
                        }
                    }

                    if (!toRemove.isEmpty()) {
                        footprintList.removeAll(toRemove);
                    }
                }
            }

            TickHandlerServer.footprintBlockChanges.add(new BlockVec3Dim(pos, GCDimensionUtil.getDimensionID(worldIn)));
        }
    }

    @Override
    public boolean isReplaceableOreGen(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull Predicate<IBlockState> target) {
        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);
        return type == EnumBlockBasicMoon.MOON_STONE || type == EnumBlockBasicMoon.MOON_DIRT;
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(BASIC_TYPE_MOON, IBlockEnum.byMetadata(EnumBlockBasicMoon.class, meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BASIC_TYPE_MOON).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BASIC_TYPE_MOON);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        EnumBlockBasicMoon type = getStateFromMeta(meta).getValue(BASIC_TYPE_MOON);
        return switch (type) {
            case ORE_COPPER_MOON, ORE_TIN_MOON -> EnumSortCategoryBlock.ORE;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    public enum EnumBlockBasicMoon implements IBlockEnum {
        ORE_COPPER_MOON(0, "ore_copper_moon"),
        ORE_TIN_MOON(1, "ore_tin_moon"),
        MOON_DIRT(2, "moon_dirt_moon"),
        MOON_STONE(3),
        MOON_TURF(4);

        private final int meta;
        private final String name;

        EnumBlockBasicMoon(int meta) {
            this(meta, null);
        }

        EnumBlockBasicMoon(int meta, String name) {
            this.meta = meta;
            this.name = name;
        }

        @Override
        public int getMetadata() {
            return this.meta;
        }

        @Override
        public String getName() {
            return this.name != null ? this.name : ((Enum<?>) this).name().toLowerCase();
        }
    }
}
