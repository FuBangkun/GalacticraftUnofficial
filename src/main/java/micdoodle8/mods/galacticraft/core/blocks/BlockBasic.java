/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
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
        this.setDefaultState(this.blockState.getBaseState().withProperty(BASIC_TYPE, EnumBlockBasic.TIN_DECORATION_BLOCK));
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
        return type == EnumBlockBasic.ORE_SILICON ? 2 : type.getMetadata();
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
            case TIN_DECORATION_BLOCK, TIN_WALL_BLOCK -> 2.0F; // Soft decoration blocks
            case BLOCK_METEOR_IRON -> 8.0F;                                   // Tougher than diamond
            case BLOCK_COPPER, BLOCK_TIN, BLOCK_ALUMINUM, BLOCK_SILICON -> 6.0F; // Metal blocks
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
        for (var type : IBlockEnum.all(EnumBlockBasic.class)) {
            list.add(new ItemStack(this, 1, type.getMetadata()));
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
            return new ItemStack(Item.getItemFromBlock(this), 1, EnumBlockBasic.ORE_SILICON.getMetadata());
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
        return state.getValue(BASIC_TYPE).getMetadata();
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
            case TIN_DECORATION_BLOCK, TIN_WALL_BLOCK -> EnumSortCategoryBlock.DECORATION;
            case ORE_COPPER, ORE_TIN, ORE_ALUMINUM, ORE_SILICON -> EnumSortCategoryBlock.ORE;
            case BLOCK_COPPER, BLOCK_TIN, BLOCK_ALUMINUM, BLOCK_METEOR_IRON, BLOCK_SILICON -> EnumSortCategoryBlock.INGOT_BLOCK;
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

    public enum EnumBlockBasic implements IBlockEnum {

        TIN_DECORATION_BLOCK(3, "tin_decoration_block"),
        TIN_WALL_BLOCK(4, "tin_wall_block"),
        ORE_COPPER(5, "ore_copper"),
        ORE_TIN(6, "ore_tin"),
        ORE_ALUMINUM(7, "ore_aluminum"),
        ORE_SILICON(8, "ore_silicon"),
        BLOCK_COPPER(9, "block_copper"),
        BLOCK_TIN(10, "block_tin"),
        BLOCK_ALUMINUM(11, "block_aluminum"),
        BLOCK_METEOR_IRON(12, "block_meteoric_iron"),
        BLOCK_SILICON(13, "block_silicon");

        private static final EnumBlockBasic[] META_LOOKUP = new EnumBlockBasic[14];

        static {
            for (EnumBlockBasic type : values()) {
                META_LOOKUP[type.getMetadata()] = type;
            }
        }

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
            return this.name != null ? this.name : this.name().toLowerCase();
        }

        public static EnumBlockBasic byMetadata(int meta) {
            if (meta < 0 || meta >= META_LOOKUP.length || META_LOOKUP[meta] == null) {
                return TIN_DECORATION_BLOCK;
            }
            return META_LOOKUP[meta];
        }
    }
}