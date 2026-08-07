/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.prefab.block.BlockBasicBase;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsItems;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BlockBasicAsteroids extends BlockBasicBase {

    public static final PropertyEnum<EnumBlockBasic> BASIC_TYPE = PropertyEnum.create("basictypeasteroids", EnumBlockBasic.class);

    public BlockBasicAsteroids(String assetName) {
        super(assetName, Material.ROCK);
        this.blockHardness = 3.0F;
    }

    @Override
    public PropertyEnum<? extends IBlockEnum> getPropertyType() {
        return BASIC_TYPE;
    }

    @Override
    protected IBlockEnum getDefaultType() {
        return EnumBlockBasic.ASTEROID_ROCK_0;
    }

    @Override
    @Nonnull
    public List<ItemStack> getDrops(@Nonnull IBlockAccess world, @Nonnull BlockPos pos, IBlockState state, int fortune) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_ILMENITE_ASTEROIDS && world instanceof World) {
            ArrayList<ItemStack> ret = new ArrayList<>();
            int count = quantityDropped(state, fortune, ((World) world).rand);
            for (int i = 0; i < count; i++) {
                ret.add(new ItemStack(AsteroidsItems.basicItem, 1, 3));
            }
            count = quantityDropped(state, fortune, ((World) world).rand);
            for (int i = 0; i < count; i++) {
                ret.add(new ItemStack(AsteroidsItems.basicItem, 1, 4));
            }
            return ret;
        }
        return super.getDrops(world, pos, state, fortune);
    }

    @Override
    protected int hookDamageDropped(IBlockState state) {
        return getMetaFromState(state) == 4 ? 0 : getMetaFromState(state);
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, @Nonnull Random random) {
        if (getMetaFromState(state) == 4 && fortune >= 1) {
            return (random.nextFloat() < fortune * 0.29F - 0.25F) ? 2 : 1;
        }
        return 1;
    }

    @Override
    protected boolean hookIsValueable(IBlockState state) {
        return switch (getMetaFromState(state)) {
            case 3, 4, 5 -> true;
            default -> false;
        };
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        if (state.getBlock() != this) {
            return 0;
        }
        if (getMetaFromState(state) == 4) {
            Random rand = world instanceof World ? ((World) world).rand : new Random();
            return MathHelper.getInt(rand, 2, 3);
        }
        return 0;
    }

    @Override
    protected EnumSortCategoryBlock hookGetCategory(int meta) {
        return switch (meta) {
            case 3, 4, 5 -> EnumSortCategoryBlock.ORE;
            case 6 -> EnumSortCategoryBlock.INGOT_BLOCK;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    public enum EnumBlockBasic implements IBlockEnum {
        ASTEROID_ROCK_0,
        ASTEROID_ROCK_1,
        ASTEROID_ROCK_2,
        ORE_ALUMINUM_ASTEROIDS,
        ORE_ILMENITE_ASTEROIDS,
        ORE_IRON_ASTEROIDS,
        BLOCK_TITANIUM
    }
}
