/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BlockBasicAsteroids extends Block implements IDetectableResource, ITerraformableBlock, ISortableBlock {
    public static final PropertyEnum<EnumBlockBasic> BASIC_TYPE = PropertyEnum.create("basictypeasteroids", EnumBlockBasic.class);

    public BlockBasicAsteroids(String assetName) {
        super(Material.ROCK);
        this.blockHardness = 3.0F;
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    @Nonnull
    public List<ItemStack> getDrops(@Nonnull IBlockAccess world, @Nonnull BlockPos pos, IBlockState state, int fortune) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_ILMENITE && world instanceof World) {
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
    public int damageDropped(@Nonnull IBlockState state) {
        if (getMetaFromState(state) == 4) {
            return 0;
        }
        return getMetaFromState(state);
    }

    @Override
    public int quantityDropped(@Nonnull IBlockState state, int fortune, @Nonnull Random random) {
        if (getMetaFromState(state) == 4) {
            if (fortune >= 1) {
                return (random.nextFloat() < fortune * 0.29F - 0.25F) ? 2 : 1;
            }
        }
        return 1;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        int var4;

        for (var4 = 0; var4 < EnumBlockBasic.values().length; ++var4) {
            list.add(new ItemStack(this, 1, var4));
        }
    }

    @Override
    public boolean isValueable(IBlockState state) {
        return switch (this.getMetaFromState(state)) {
            case 3, 4, 5 -> true;
            default -> false;
        };
    }

    @Override
    public boolean canSustainPlant(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing direction, @Nonnull IPlantable plantable) {
        return false;
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        return false;
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_ILMENITE) {
            return new ItemStack(Item.getItemFromBlock(this), 1, getMetaFromState(state));
        }

        return super.getPickBlock(state, target, world, pos, player);
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(BASIC_TYPE, IBlockEnum.byMetadata(EnumBlockBasic.class, meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BASIC_TYPE).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BASIC_TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return switch (meta) {
            case 3, 4, 5 -> EnumSortCategoryBlock.ORE;
            case 6 -> EnumSortCategoryBlock.INGOT_BLOCK;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        if (state.getBlock() != this) {
            return 0;
        }

        int meta = this.getMetaFromState(state);
        if (meta == 4) {
            Random rand = world instanceof World ? ((World) world).rand : new Random();
            return MathHelper.getInt(rand, 2, 3);
        }
        return 0;
    }

    public enum EnumBlockBasic implements IBlockEnum {

        ASTEROID_0(0, "asteroid_rock"),
        ASTEROID_1(1, "asteroid_rock_1"),
        ASTEROID_2(2, "asteroid_rock_2"),
        ORE_ALUMINUM(3, "ore_aluminum_asteroids"),
        ORE_ILMENITE(4, "ore_ilmenite_asteroids"),
        ORE_IRON(5, "ore_iron_asteroids"),
        TITANIUM_BLOCK(6, "titanium_block");

        private final int meta;
        private final String name;

        EnumBlockBasic(int meta) {
            this(meta, null);
        }

        EnumBlockBasic(int meta, String name) {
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
