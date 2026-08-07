/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.blocks;

import com.google.common.base.Predicate;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.prefab.block.BlockBasicBase;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Random;

public class BlockBasicVenus extends BlockBasicBase {

    public static final PropertyEnum<EnumBlockBasicVenus> BASIC_TYPE_VENUS = PropertyEnum.create("basictypevenus", EnumBlockBasicVenus.class);

    public BlockBasicVenus(String assetName) {
        super(assetName, Material.ROCK);
        this.blockHardness = 2.2F;
        this.blockResistance = 2.5F;
    }

    @Override
    public PropertyEnum<? extends IBlockEnum> getPropertyType() {
        return BASIC_TYPE_VENUS;
    }

    @Override
    protected IBlockEnum getDefaultType() {
        return EnumBlockBasicVenus.VENUS_SOFT_ROCK;
    }

    @Override
    public void harvestBlock(@Nonnull World worldIn, EntityPlayer player, @Nonnull BlockPos pos, @Nonnull IBlockState state,
                            TileEntity te, @Nonnull ItemStack tool) {
        player.addStat(StatList.getBlockStats(this));
        player.addExhaustion(0.025F);

        if (this.canSilkHarvest(worldIn, pos, state, player) && EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
            ArrayList<ItemStack> items = new ArrayList<>();
            items.add(this.getSilkTouchDrop(state));
            net.minecraftforge.event.ForgeEventFactory.fireBlockHarvesting(items, worldIn, pos, state, 0, 1.0f, true, player);
            for (ItemStack is : items) {
                spawnAsEntity(worldIn, pos, is);
            }
        } else {
            int i = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, tool);
            harvesters.set(player);
            this.dropBlockAsItem(worldIn, pos, state, i);
            harvesters.remove();
            if (state.getValue(BASIC_TYPE_VENUS) == EnumBlockBasicVenus.VENUS_VOLCANIC_ROCK) {
                worldIn.setBlockState(pos, Blocks.FLOWING_LAVA.getDefaultState());
            }
        }
    }

    @Override
    protected float hookGetExplosionResistance(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_VENUS)) {
            case VENUS_HARD_ROCK -> 6.0F;
            case ORE_ALUMINUM_VENUS, ORE_COPPER_VENUS, ORE_GALENA_VENUS, ORE_QUARTZ_VENUS, ORE_SILICON_VENUS,
                 ORE_TIN_VENUS, ORE_SOLAR_VENUS -> 3.0F;
            default -> super.hookGetExplosionResistance(state);
        };
    }

    @Override
    protected float hookGetBlockHardness(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_VENUS)) {
            case VENUS_HARD_ROCK -> 1.5F;
            case VENUS_SOFT_ROCK -> 0.9F;
            case ORE_ALUMINUM_VENUS, ORE_COPPER_VENUS, ORE_GALENA_VENUS, ORE_QUARTZ_VENUS, ORE_SILICON_VENUS,
                 ORE_TIN_VENUS, ORE_SOLAR_VENUS -> 5.0F;
            default -> super.hookGetBlockHardness(state);
        };
    }

    @Override
    protected Item hookGetItemDropped(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_VENUS)) {
            case ORE_SILICON_VENUS -> GCItems.basicItem;
            case ORE_QUARTZ_VENUS -> Items.QUARTZ;
            case ORE_SOLAR_VENUS -> VenusItems.basicItem;
            default -> super.hookGetItemDropped(state);
        };
    }

    @Override
    protected int hookDamageDropped(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_VENUS)) {
            case ORE_SILICON_VENUS -> 2;
            case ORE_QUARTZ_VENUS -> 0;
            case ORE_SOLAR_VENUS -> 4;
            default -> getMetaFromState(state);
        };
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, @Nonnull Random random) {
        if (state.getValue(BASIC_TYPE_VENUS) == EnumBlockBasicVenus.ORE_SILICON_VENUS && fortune > 0) {
            int j = random.nextInt(fortune + 2) - 1;
            return this.quantityDropped(random) * (Math.max(j, 0) + 1);
        }
        return this.quantityDropped(random);
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        if (this.hookGetItemDropped(state) != Item.getItemFromBlock(this)) {
            return switch (state.getValue(BASIC_TYPE_VENUS)) {
                case ORE_QUARTZ_VENUS, ORE_SILICON_VENUS -> MathHelper.getInt(rand, 2, 5);
                default -> 0;
            };
        }
        return 0;
    }

    @Override
    protected boolean hookIsValueable(IBlockState state) {
        return switch (state.getValue(BASIC_TYPE_VENUS)) {
            case ORE_ALUMINUM_VENUS, ORE_COPPER_VENUS, ORE_GALENA_VENUS, ORE_QUARTZ_VENUS, ORE_SILICON_VENUS,
                 ORE_TIN_VENUS, ORE_SOLAR_VENUS -> true;
            default -> false;
        };
    }

    @Override
    protected boolean hookIsTerraformable(IBlockState state) {
        return state.getValue(BASIC_TYPE_VENUS) == EnumBlockBasicVenus.VENUS_HARD_ROCK
            || state.getValue(BASIC_TYPE_VENUS) == EnumBlockBasicVenus.VENUS_SOFT_ROCK;
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (!hookIsTerraformable(state)) {
            return false;
        }
        BlockPos above = pos.offset(net.minecraft.util.EnumFacing.UP);
        IBlockState stateAbove = world.getBlockState(above);
        return stateAbove.getBlock().isAir(stateAbove, world, above);
    }

    @Override
    public boolean isReplaceableOreGen(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos,
                                       @Nonnull Predicate<IBlockState> target) {
        return state.getValue(BASIC_TYPE_VENUS) == EnumBlockBasicVenus.VENUS_HARD_ROCK;
    }

    @Override
    protected EnumSortCategoryBlock hookGetCategory(int meta) {
        var type = IBlockEnum.byMetadata(EnumBlockBasicVenus.class, meta);
        return switch (type) {
            case ORE_ALUMINUM_VENUS, ORE_COPPER_VENUS, ORE_GALENA_VENUS, ORE_QUARTZ_VENUS, ORE_SILICON_VENUS,
                 ORE_TIN_VENUS, ORE_SOLAR_VENUS ->
                EnumSortCategoryBlock.ORE;
            case LEAD_BLOCK -> EnumSortCategoryBlock.INGOT_BLOCK;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    public enum EnumBlockBasicVenus implements IBlockEnum {
        VENUS_SOFT_ROCK,
        VENUS_HARD_ROCK,
        VENUS_VOLCANIC_ROCK,
        VENUS_PUMICE,
        ORE_ALUMINUM_VENUS,
        ORE_COPPER_VENUS,
        ORE_GALENA_VENUS,
        ORE_QUARTZ_VENUS,
        ORE_SILICON_VENUS,
        ORE_TIN_VENUS,
        LEAD_BLOCK,
        ORE_SOLAR_VENUS;

        public ItemStack getItemStack() {
            return new ItemStack(VenusBlocks.venusBlock, 1, ordinal());
        }
    }
}
