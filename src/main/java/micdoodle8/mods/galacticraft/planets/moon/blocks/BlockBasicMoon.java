/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.blocks;

import com.google.common.base.Predicate;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.prefab.block.BlockBasicBase;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

public class BlockBasicMoon extends BlockBasicBase {

    public static final PropertyEnum<EnumBlockBasicMoon> BASIC_TYPE_MOON = PropertyEnum.create("basictypemoon", EnumBlockBasicMoon.class);

    public BlockBasicMoon(String assetName) {
        super(assetName, Material.ROCK);
        this.blockHardness = 1.5F;
        this.blockResistance = 2.5F;
    }

    @Override
    public PropertyEnum<? extends IBlockEnum> getPropertyType() {
        return BASIC_TYPE_MOON;
    }

    @Override
    protected IBlockEnum getDefaultType() {
        return EnumBlockBasicMoon.ORE_COPPER_MOON;
    }

    @Override
    protected float hookGetExplosionResistance(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_MOON)) {
            case MOON_STONE -> 6.0F;
            case ORE_COPPER_MOON, ORE_TIN_MOON -> 3.0F;
            default -> super.hookGetExplosionResistance(state);
        };
    }

    @Override
    protected float hookGetBlockHardness(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_MOON)) {
            case MOON_DIRT, MOON_TURF -> 0.5F;
            case ORE_COPPER_MOON, ORE_TIN_MOON -> 5.0F;
            default -> super.hookGetBlockHardness(state);
        };
    }

    @Override
    public boolean canHarvestBlock(IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        IBlockState bs = world.getBlockState(pos);
        if (bs.getBlock() != this) {
            return false;
        }
        var type = bs.getValue(BASIC_TYPE_MOON);
        if (type == EnumBlockBasicMoon.MOON_DIRT || type == EnumBlockBasicMoon.MOON_TURF) {
            return true;
        }
        return super.canHarvestBlock(world, pos, player);
    }

    @Override
    protected int hookDamageDropped(IBlockState state) {
        return getMetaFromState(state);
    }

    @Override
    protected boolean hookIsValueable(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_MOON)) {
            case ORE_COPPER_MOON, ORE_TIN_MOON -> true;
            default -> false;
        };
    }

    @Override
    public boolean canSustainPlant(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos,
                                   @Nonnull EnumFacing direction, @Nonnull IPlantable plantable) {
        if (state.getValue(BASIC_TYPE_MOON) != EnumBlockBasicMoon.MOON_TURF) {
            return false;
        }
        plantable.getPlant(world, pos.offset(EnumFacing.UP));
        return plantable instanceof BlockFlower;
    }

    @Override
    protected boolean hookIsTerraformable(IBlockState state) {
        return state.getValue(BASIC_TYPE_MOON) == EnumBlockBasicMoon.MOON_TURF;
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (state.getValue(BASIC_TYPE_MOON) != EnumBlockBasicMoon.MOON_TURF) {
            return false;
        }
        BlockPos above = pos.offset(EnumFacing.UP);
        IBlockState stateAbove = world.getBlockState(above);
        return stateAbove.getBlock().isAir(stateAbove, world, above);
    }

    @Override
    public void breakBlock(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state) {
        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public boolean isReplaceableOreGen(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos,
                                       @Nonnull Predicate<IBlockState> target) {
        var type = state.getValue(BASIC_TYPE_MOON);
        return type == EnumBlockBasicMoon.MOON_STONE || type == EnumBlockBasicMoon.MOON_DIRT;
    }

    @Override
    protected EnumSortCategoryBlock hookGetCategory(int meta) {
        var type = IBlockEnum.byMetadata(EnumBlockBasicMoon.class, meta);
        return switch (type) {
            case ORE_COPPER_MOON, ORE_TIN_MOON -> EnumSortCategoryBlock.ORE;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    public enum EnumBlockBasicMoon implements IBlockEnum {
        ORE_COPPER_MOON,
        ORE_TIN_MOON,
        MOON_DIRT,
        MOON_STONE,
        MOON_TURF
    }
}
