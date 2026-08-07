/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.prefab.block.BlockBasicBase;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Metadata map:
 * 3, 4 = Aluminum/Tin Decoration; 5 = Copper Ore; 6 = Tin Ore; 7 = Aluminum Ore;
 * 8 = Silicon Ore; 9 = Copper Block; 10 = Tin Block; 11 = Aluminum Block;
 * 12 = Meteoric Iron Block; 13 = Silicon Block;
 */
public class BlockBasic extends BlockBasicBase {

    public static final PropertyEnum<EnumBlockBasic> BASIC_TYPE = PropertyEnum.create("basictype", EnumBlockBasic.class);

    public BlockBasic(String assetName) {
        super(assetName, Material.ROCK);
        this.setHardness(1.0F);
        this.blockResistance = 15F;
    }

    @Override
    public PropertyEnum<? extends IBlockEnum> getPropertyType() {
        return BASIC_TYPE;
    }

    @Override
    protected IBlockEnum getDefaultType() {
        return EnumBlockBasic.TIN_DECORATION_BLOCK;
    }

    @Override
    protected Item hookGetItemDropped(IBlockState state) {
        return state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_SILICON
            ? GCItems.basicItem
            : super.hookGetItemDropped(state);
    }

    @Override
    protected int hookDamageDropped(IBlockState state) {
        var type = state.getValue(BASIC_TYPE);
        return type == EnumBlockBasic.ORE_SILICON ? 2 : type.getMetadata();
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, @Nonnull Random random) {
        var isSilicon = state.getValue(BASIC_TYPE) == EnumBlockBasic.ORE_SILICON;
        int bonus = (ConfigManagerCore.difficulty.quickMode && isSilicon) ? 1 : 0;

        if (fortune > 0 && Item.getItemFromBlock(this) != this.hookGetItemDropped(state)) {
            int j = Math.max(0, random.nextInt(fortune + 2) - 1);
            return this.quantityDropped(random) * (j + 1) + bonus;
        }
        return this.quantityDropped(random) + bonus;
    }

    @Override
    protected float hookGetExplosionResistance(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE)) {
            case TIN_DECORATION_BLOCK, TIN_WALL_BLOCK -> 2.0F;
            case BLOCK_METEOR_IRON -> 8.0F;
            case BLOCK_COPPER, BLOCK_TIN, BLOCK_ALUMINUM, BLOCK_SILICON -> 6.0F;
            default -> super.hookGetExplosionResistance(state);
        };
    }

    @Override
    protected float hookGetBlockHardness(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE)) {
            case ORE_COPPER, ORE_TIN -> 5.0F;
            case ORE_ALUMINUM -> 6.0F;
            case ORE_SILICON -> 3.0F;
            default -> super.hookGetBlockHardness(state);
        };
    }

    @Override
    protected boolean hookIsValueable(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE)) {
            case ORE_COPPER, ORE_TIN, ORE_ALUMINUM, ORE_SILICON -> true;
            default -> false;
        };
    }

    @Override
    public boolean isValueable(IBlockState state) {
        // Special case for silicon (matches original getPickBlock behavior)
        return super.isValueable(state);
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

    @Override
    protected EnumSortCategoryBlock hookGetCategory(int meta) {
        var type = EnumBlockBasic.byMetadata(meta);
        return switch (type) {
            case TIN_DECORATION_BLOCK, TIN_WALL_BLOCK -> EnumSortCategoryBlock.DECORATION;
            case ORE_COPPER, ORE_TIN, ORE_ALUMINUM, ORE_SILICON -> EnumSortCategoryBlock.ORE;
            case BLOCK_COPPER, BLOCK_TIN, BLOCK_ALUMINUM, BLOCK_METEOR_IRON, BLOCK_SILICON -> EnumSortCategoryBlock.INGOT_BLOCK;
        };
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
