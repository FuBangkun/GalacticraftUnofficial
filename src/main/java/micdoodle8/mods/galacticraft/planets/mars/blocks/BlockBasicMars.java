/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import com.google.common.base.Predicate;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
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
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public class BlockBasicMars extends Block implements IDetectableResource, ITerraformableBlock, ISortableBlock {
    public static final PropertyEnum<EnumBlockBasic> BASIC_TYPE = PropertyEnum.create("basictypemars", EnumBlockBasic.class);

    public BlockBasicMars(String assetName) {
        super(Material.ROCK);
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    @Nonnull
    public MapColor getMapColor(IBlockState state, @Nonnull IBlockAccess worldIn, @Nonnull BlockPos pos) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.SURFACE) {
            return MapColor.DIRT;
        }

        return MapColor.RED;
    }

    @Override
    public float getExplosionResistance(World world, @Nonnull BlockPos pos, Entity exploder, @Nonnull Explosion explosion) {
        EnumBlockBasic type = world.getBlockState(pos).getValue(BASIC_TYPE);

        if (type == EnumBlockBasic.DESH_BLOCK) {
            return 60.0F;
        }

        return super.getExplosionResistance(world, pos, exploder, explosion);
    }

    @Override
    public float getBlockHardness(@Nonnull IBlockState blockState, @Nonnull World worldIn, @Nonnull BlockPos pos) {
        return this.blockHardness;
    }

    @Override
    @Nonnull
    public Item getItemDropped(IBlockState state, @Nonnull Random rand, int fortune) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_DESH) {
            return MarsItems.marsItemBasic;
        }

        return Item.getItemFromBlock(this);
    }

    @Override
    public int damageDropped(IBlockState state) {
        int meta = state.getBlock().getMetaFromState(state);
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.MARS_STONE) {
            return 4;
        } else if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_DESH) {
            return 0;
        } else {
            return meta;
        }
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, @Nonnull Random random) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_DESH && fortune >= 1) {
            return (random.nextFloat() < fortune * 0.29F - 0.25F) ? 2 : 1;
        }

        return 1;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (EnumBlockBasic blockBasic : EnumBlockBasic.values()) {
            list.add(new ItemStack(this, 1, blockBasic.getMetadata()));
        }
    }

    @Override
    public boolean isValueable(IBlockState state) {
        return switch (this.getMetaFromState(state)) {
            case 0, 1, 2, 3 -> true;
            default -> false;
        };
    }

    @Override
    public boolean canSustainPlant(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing direction, @Nonnull IPlantable plantable) {
        return false;
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        IBlockState stateAbove = world.getBlockState(pos.up());
        return state.getValue(BASIC_TYPE) == EnumBlockBasic.SURFACE && !stateAbove.isFullCube();
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        return new ItemStack(Item.getItemFromBlock(this), 1, this.getMetaFromState(state));
    }

    @Override
    public boolean isReplaceableOreGen(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull Predicate<IBlockState> target) {
        return (state.getValue(BASIC_TYPE) == EnumBlockBasic.MIDDLE || state.getValue(BASIC_TYPE) == EnumBlockBasic.MARS_STONE);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return state.getBlock().getMetaFromState(state) == 10;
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
            case 0, 1, 2, 3 -> EnumSortCategoryBlock.ORE;
            case 7 -> EnumSortCategoryBlock.INGOT_BLOCK;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        if (state.getBlock() != this) {
            return 0;
        }

        int meta = this.getMetaFromState(state);
        if (meta == 2) {
            Random rand = world instanceof World ? ((World) world).rand : new Random();
            return MathHelper.getInt(rand, 2, 5);
        }
        return 0;
    }

    public enum EnumBlockBasic implements IBlockEnum {

        ORE_COPPER(0, "ore_copper_mars"),
        ORE_TIN(1, "ore_tin_mars"),
        ORE_DESH(2, "ore_desh_mars"),
        ORE_IRON(3, "ore_iron_mars"),
        COBBLESTONE(4, "cobblestone"),
        SURFACE(5, "mars_surface"),
        MIDDLE(6, "mars_middle"),
        DESH_BLOCK(7, "desh_block"),
        MARS_STONE(8, "mars_stone");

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
