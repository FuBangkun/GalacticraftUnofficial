/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public class BlockSlabGC extends BlockSlab implements ISortableBlock {
    public final static PropertyEnum<BlockType> VARIANT = PropertyEnum.create("variant", BlockType.class);

    public BlockSlabGC(String name, Material material) {
        super(material);
        this.setTranslationKey(name);
        this.useNeighborBrightness = true;
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    public BlockSlabGC(Material material) {
        super(material);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (int i = 0; i < 4; ++i) {
            list.add(new ItemStack(this, 1, i));
        }
    }

    @Override
    public int damageDropped(@Nonnull IBlockState state) {
        return this.getMetaFromState(state) & 7;
    }

    @Override
    @Nonnull
    public Item getItemDropped(@Nonnull IBlockState state, @Nonnull Random rand, int fortune) {
        return Item.getItemFromBlock(GCBlocks.slabGCHalf);
    }

    @Override
    public int quantityDropped(@Nonnull Random rand) {
        return this.isDouble() ? 2 : 1;
    }

    @Override
    public float getBlockHardness(IBlockState blockState, @Nonnull World worldIn, @Nonnull BlockPos pos) {
        Block block = blockState.getBlock();

        if (!(block instanceof BlockSlabGC)) // This will prevent game crashing
        // when harvest block
        {
            return 0;
        }

        if (this.getMetaFromState(blockState) == 2) {
            return 1.5F;
        }
        return 2.0F;
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        return new ItemStack(this, 1, this.getMetaFromState(state) & 7);
    }

    @Override
    @Nonnull
    public String getTranslationKey(int meta) {
        BlockType type = (this.getStateFromMeta(meta).getValue(VARIANT));
        return type.getLangName();
    }

    @Override
    public boolean isDouble() {
        return false;
    }

    @Override
    @Nonnull
    public IProperty<?> getVariantProperty() {
        return VARIANT;
    }

    @Override
    @Nonnull
    public Comparable<?> getTypeForItem(ItemStack stack) {
        return BlockType.byMetadata(stack.getMetadata() & 7);
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        IBlockState state = this.getDefaultState().withProperty(VARIANT, BlockType.byMetadata(meta & 7));

        if (!this.isDouble()) {
            state = state.withProperty(HALF, (meta & 5) == 0 ? BlockSlab.EnumBlockHalf.BOTTOM : BlockSlab.EnumBlockHalf.TOP);
        }
        return state;
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        byte b0 = 0;
        int i = b0 | state.getValue(VARIANT).getMetadata();

        if (!this.isDouble() && state.getValue(HALF) == EnumBlockHalf.TOP) {
            i |= 5;
        }
        return i;
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return this.isDouble() ? new BlockStateContainer(this, VARIANT) : new BlockStateContainer(this, HALF, VARIANT);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.SLABS;
    }

    public enum BlockType implements IStringSerializable {

        TIN_SLAB_1(0, "tin_slab_1"), TIN_SLAB_2(1, "tin_slab_2"), MOON_STONE_SLAB(2, "moon_slab"), MARS_COBBLESTONE_SLAB(3, "mars_slab");

        private static final BlockType[] META_LOOKUP = new BlockType[values().length];

        static {
            BlockType[] var0 = values();

            for (BlockType var3 : var0) {
                META_LOOKUP[var3.getMetadata()] = var3;
            }
        }

        private final int meta;
        @Getter
        private final String langName;

        BlockType(int meta, String langName) {
            this.meta = meta;
            this.langName = langName;
        }

        public static BlockType byMetadata(int meta) {
            if (meta < 0 || meta >= META_LOOKUP.length) {
                meta = 0;
            }
            return META_LOOKUP[meta];
        }

        @Override
        public String toString() {
            return this.getName();
        }

        @Override
        @Nonnull
        public String getName() {
            return this.langName;
        }

        public int getMetadata() {
            return this.meta;
        }
    }
}
