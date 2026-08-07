/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.prefab.block.BlockBasicBase;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockBasicMars extends BlockBasicBase {

    public static final PropertyEnum<EnumBlockBasic> BASIC_TYPE = PropertyEnum.create("basictypemars", EnumBlockBasic.class);

    public BlockBasicMars(String assetName) {
        super(assetName, Material.ROCK);
    }

    @Override
    public PropertyEnum<? extends IBlockEnum> getPropertyType() {
        return BASIC_TYPE;
    }

    @Override
    protected IBlockEnum getDefaultType() {
        return EnumBlockBasic.ORE_COPPER_MARS;
    }

    @Override
    @Nonnull
    public MapColor getMapColor(IBlockState state, @Nonnull IBlockAccess worldIn, @Nonnull BlockPos pos) {
        return switch (state.getValue(BASIC_TYPE)) {
            case MARS_GRASS -> MapColor.DIRT;
            default -> MapColor.RED;
        };
    }

    @Override
    protected float hookGetExplosionResistance(IBlockState state) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.BLOCK_DESH) {
            return 60.0F;
        }
        return super.hookGetExplosionResistance(state);
    }

    @Override
    protected float hookGetBlockHardness(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE)) {
            case ORE_COPPER_MARS, ORE_TIN_MARS -> 5.0F;
            case ORE_DESH_MARS -> 6.0F;
            default -> super.hookGetBlockHardness(state);
        };
    }

    @Override
    protected Item hookGetItemDropped(IBlockState state) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_DESH_MARS) {
            return MarsItems.marsItemBasic;
        }
        return super.hookGetItemDropped(state);
    }

    @Override
    protected int hookDamageDropped(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE)) {
            case MARS_STONE -> 4;
            case ORE_DESH_MARS -> 0;
            default -> state.getValue(BASIC_TYPE).getMetadata();
        };
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, @Nonnull Random random) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_DESH_MARS && fortune >= 1) {
            return (random.nextFloat() < fortune * 0.29F - 0.25F) ? 2 : 1;
        }
        return 1;
    }

    @Override
    protected boolean hookIsValueable(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE)) {
            case ORE_COPPER_MARS, ORE_TIN_MARS, ORE_DESH_MARS, ORE_IRON_MARS -> true;
            default -> false;
        };
    }

    @Override
    protected boolean hookIsTerraformable(IBlockState state) {
        return state.getValue(BASIC_TYPE) == EnumBlockBasic.MARS_GRASS;
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        IBlockState stateAbove = world.getBlockState(pos.up());
        return state.getValue(BASIC_TYPE) == EnumBlockBasic.MARS_GRASS && !stateAbove.isFullCube();
    }

    @Override
    public boolean isReplaceableOreGen(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos,
                                       @Nonnull com.google.common.base.Predicate<IBlockState> target) {
        var type = state.getValue(BASIC_TYPE);
        return type == EnumBlockBasic.MARS_DIRT || type == EnumBlockBasic.MARS_STONE;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return state.getValue(BASIC_TYPE) == EnumBlockBasic.BLOCK_DESH;
    }

    @Override
    protected EnumSortCategoryBlock hookGetCategory(int meta) {
        var type = IBlockEnum.byMetadata(EnumBlockBasic.class, meta);
        return switch (type) {
            case ORE_COPPER_MARS, ORE_TIN_MARS, ORE_DESH_MARS, ORE_IRON_MARS -> EnumSortCategoryBlock.ORE;
            case BLOCK_DESH -> EnumSortCategoryBlock.INGOT_BLOCK;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        if (state.getBlock() != this) {
            return 0;
        }
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_DESH_MARS) {
            Random rand = world instanceof World ? ((World) world).rand : new Random();
            return MathHelper.getInt(rand, 2, 5);
        }
        return 0;
    }

    public enum EnumBlockBasic implements IBlockEnum {
        ORE_COPPER_MARS,
        ORE_TIN_MARS,
        ORE_DESH_MARS,
        ORE_IRON_MARS,
        MARS_COBBLESTONE,
        MARS_GRASS,
        MARS_DIRT,
        BLOCK_DESH,
        MARS_STONE
    }
}
