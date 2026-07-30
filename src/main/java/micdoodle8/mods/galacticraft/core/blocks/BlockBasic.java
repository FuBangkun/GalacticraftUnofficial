/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/**
 * Metadata map:
 * 3, 4 = Aluminum/Tin Decoration; 5 = Copper Ore; 6 = Tin Ore; 7 = Aluminum Ore;
 * 8 = Silicon Ore; 9 = Copper Block; 10 = Tin Block; 11 = Aluminum Block;
 * 12 = Meteoric Iron Block; 13 = Silicon Block;
 */
public class BlockBasic extends Block implements IDetectableResource, ISortableBlock {

    public static final PropertyEnum<EnumBlockBasic> BASIC_TYPE = PropertyEnum.create("basictype", EnumBlockBasic.class);

    public BlockBasic(String assetName) {
        super(Material.ROCK);
        this.setHardness(1.0F);
        this.blockResistance = 15F;
        this.setDefaultState(this.blockState.getBaseState().withProperty(BASIC_TYPE, EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_0));
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    @Nonnull
    public Item getItemDropped(@Nonnull IBlockState state, @Nonnull Random rand, int fortune) {
        return state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_SILICON
                ? GCItems.basicItem
                : Item.getItemFromBlock(this);
    }

    @Override
    public int damageDropped(@Nonnull IBlockState state) {
        var type = state.getValue(BASIC_TYPE);
        return type == EnumBlockBasic.ORE_SILICON ? 2 : type.getMeta();
    }

    @Override
    public int quantityDropped(@Nonnull IBlockState state, int fortune, @Nonnull Random random) {
        var isSilicon = state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_SILICON;
        int bonus = (ConfigManagerCore.difficulty.quickMode && isSilicon) ? 1 : 0;

        if (fortune > 0 && Item.getItemFromBlock(this) != this.getItemDropped(state, random, fortune)) {
            int j = Math.max(0, random.nextInt(fortune + 2) - 1);
            return this.quantityDropped(random) * (j + 1) + bonus;
        }
        return this.quantityDropped(random) + bonus;
    }

    @Override
    public float getExplosionResistance(World world, @Nonnull BlockPos pos, Entity exploder, @Nonnull Explosion explosion) {
        var type = world.getBlockState(pos).getValue(BASIC_TYPE);

        return switch (type) {
            case ALUMINUM_DECORATION_BLOCK_0, ALUMINUM_DECORATION_BLOCK_1 -> 2.0F; // Soft decoration blocks
            case DECO_BLOCK_METEOR_IRON -> 8.0F;                                   // Tougher than diamond
            case DECO_BLOCK_COPPER, DECO_BLOCK_TIN, DECO_BLOCK_ALUMINUM, DECO_BLOCK_SILICON -> 6.0F; // Metal blocks
            default -> super.getExplosionResistance(world, pos, exploder, explosion);
        };
    }

    @Override
    public float getBlockHardness(@Nonnull IBlockState blockState, @Nonnull World worldIn, @Nonnull BlockPos pos) {
        return switch (blockState.getValue(BASIC_TYPE)) {
            case ORE_COPPER, ORE_TIN -> 5.0F;
            case ORE_ALUMINUM -> 6.0F;
            case ORE_SILICON -> 3.0F;
            default -> this.blockHardness;
        };
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (var type : EnumBlockBasic.VALUES) {
            list.add(new ItemStack(this, 1, type.getMeta()));
        }
    }

    @Override
    public boolean isValueable(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE)) {
            case ORE_COPPER, ORE_TIN, ORE_ALUMINUM, ORE_SILICON -> true;
            default -> false;
        };
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_SILICON) {
            return new ItemStack(Item.getItemFromBlock(this), 1, EnumBlockBasic.ORE_SILICON.getMeta());
        }
        return super.getPickBlock(state, target, world, pos, player);
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(BASIC_TYPE, EnumBlockBasic.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BASIC_TYPE).getMeta();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BASIC_TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        var type = EnumBlockBasic.byMetadata(meta);
        return switch (type) {
            case ALUMINUM_DECORATION_BLOCK_0, ALUMINUM_DECORATION_BLOCK_1 -> EnumSortCategoryBlock.DECORATION;
            case ORE_COPPER, ORE_TIN, ORE_ALUMINUM, ORE_SILICON -> EnumSortCategoryBlock.ORE;
            case DECO_BLOCK_COPPER, DECO_BLOCK_TIN, DECO_BLOCK_ALUMINUM, DECO_BLOCK_METEOR_IRON, DECO_BLOCK_SILICON -> EnumSortCategoryBlock.INGOT_BLOCK;
        };
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        if (state.getBlock() != this) {
            return 0;
        }

        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_SILICON) {
            var rand = (world instanceof World w) ? w.rand : new Random();
            return MathHelper.getInt(rand, 2, 5);
        }
        return 0;
    }

    public enum EnumBlockBasic implements IStringSerializable {

        ALUMINUM_DECORATION_BLOCK_0(3, "deco_block_0"),
        ALUMINUM_DECORATION_BLOCK_1(4, "deco_block_1"),
        ORE_COPPER(5, "ore_copper_gc"),
        ORE_TIN(6, "ore_tin_gc"),
        ORE_ALUMINUM(7, "ore_aluminum_gc"),
        ORE_SILICON(8, "ore_silicon"),
        DECO_BLOCK_COPPER(9, "block_copper_gc"),
        DECO_BLOCK_TIN(10, "block_tin_gc"),
        DECO_BLOCK_ALUMINUM(11, "block_aluminum_gc"),
        DECO_BLOCK_METEOR_IRON(12, "block_meteoric_iron_gc"),
        DECO_BLOCK_SILICON(13, "block_silicon_gc");

        public static final EnumBlockBasic[] VALUES = values();

        @Getter
        private final int meta;
        private final String name;

        EnumBlockBasic(int meta, String name) {
            this.meta = meta;
            this.name = name;
        }

        public static EnumBlockBasic byMetadata(int meta) {
            int val = meta - 3;
            if (val < 0 || val >= VALUES.length) {
                return ALUMINUM_DECORATION_BLOCK_0;
            }
            return VALUES[val];
        }

        @Override
        @Nonnull
        public String getName() {
            return this.name;
        }
    }
}