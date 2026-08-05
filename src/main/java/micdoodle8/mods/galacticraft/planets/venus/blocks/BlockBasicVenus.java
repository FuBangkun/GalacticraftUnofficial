/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.blocks;

import com.google.common.base.Predicate;
import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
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

import java.util.ArrayList;
import java.util.Random;

public class BlockBasicVenus extends Block implements IDetectableResource, ITerraformableBlock, ISortableBlock {
    public static final PropertyEnum<EnumBlockBasicVenus> BASIC_TYPE_VENUS = PropertyEnum.create("basictypevenus", EnumBlockBasicVenus.class);

    public BlockBasicVenus(String assetName) {
        super(Material.ROCK);
        this.blockHardness = 2.2F;
        this.blockResistance = 2.5F;
        this.setDefaultState(this.blockState.getBaseState().withProperty(BASIC_TYPE_VENUS, EnumBlockBasicVenus.ROCK_SOFT));
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    public void harvestBlock(@Nonnull World worldIn, EntityPlayer player, @Nonnull BlockPos pos, @Nonnull IBlockState state, TileEntity te, @Nonnull ItemStack tool) {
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
            if (state.getValue(BASIC_TYPE_VENUS) == EnumBlockBasicVenus.ROCK_MAGMA) {
                worldIn.setBlockState(pos, Blocks.FLOWING_LAVA.getDefaultState());
            }
        }
    }

    @Override
    public float getExplosionResistance(World world, @Nonnull BlockPos pos, Entity exploder, @Nonnull Explosion explosion) {
        EnumBlockBasicVenus type = world.getBlockState(pos).getValue(BASIC_TYPE_VENUS);

        if (type == EnumBlockBasicVenus.ROCK_HARD) {
            return 6.0F;
        } else if (type == EnumBlockBasicVenus.ORE_ALUMINUM || type == EnumBlockBasicVenus.ORE_COPPER || type == EnumBlockBasicVenus.ORE_GALENA || type == EnumBlockBasicVenus.ORE_QUARTZ
                || type == EnumBlockBasicVenus.ORE_SILICON || type == EnumBlockBasicVenus.ORE_TIN || type == EnumBlockBasicVenus.ORE_SOLAR_DUST) {
            return 3.0F;
        }

        return this.blockResistance / 5.0F;
    }

    @Override
    public float getBlockHardness(IBlockState blockState, @Nonnull World worldIn, @Nonnull BlockPos pos) {
        EnumBlockBasicVenus type = blockState.getValue(BASIC_TYPE_VENUS);

        if (type == EnumBlockBasicVenus.ROCK_HARD) {
            return 1.5F;
        }

        if (type == EnumBlockBasicVenus.ROCK_SOFT) {
            return 0.9F;
        }

        if (type == EnumBlockBasicVenus.ORE_ALUMINUM || type == EnumBlockBasicVenus.ORE_COPPER || type == EnumBlockBasicVenus.ORE_GALENA || type == EnumBlockBasicVenus.ORE_QUARTZ
                || type == EnumBlockBasicVenus.ORE_SILICON || type == EnumBlockBasicVenus.ORE_TIN || type == EnumBlockBasicVenus.ORE_SOLAR_DUST) {
            return 5.0F;
        }

        return this.blockHardness;
    }

    @Override
    @Nonnull
    public Item getItemDropped(IBlockState state, @Nonnull Random rand, int fortune) {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        return switch (type) {
            case ORE_SILICON -> GCItems.basicItem;
            case ORE_QUARTZ -> Items.QUARTZ;
            case ORE_SOLAR_DUST -> VenusItems.basicItem;
            default -> Item.getItemFromBlock(this);
        };
    }

    @Override
    public int damageDropped(IBlockState state) {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        return switch (type) {
            case ORE_SILICON -> 2;
            case ORE_QUARTZ -> 0;
            case ORE_SOLAR_DUST -> 4;
            default -> getMetaFromState(state);
        };
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, @Nonnull Random random) {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        if (type == EnumBlockBasicVenus.ORE_SILICON) {
            if (fortune > 0) {
                int j = random.nextInt(fortune + 2) - 1;

                if (j < 0) {
                    j = 0;
                }

                return this.quantityDropped(random) * (j + 1);
            }
        }
        return this.quantityDropped(random);
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        if (this.getItemDropped(state, rand, fortune) != Item.getItemFromBlock(this)) {
            return switch (type) {
                case ORE_QUARTZ, ORE_SILICON -> MathHelper.getInt(rand, 2, 5);
                default -> 0;
            };
        }
        return 0;
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        return new ItemStack(Item.getItemFromBlock(this), 1, this.getMetaFromState(state));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (EnumBlockBasicVenus type : EnumBlockBasicVenus.values()) {
            list.add(new ItemStack(this, 1, type.getMetadata()));
        }
    }

    @Override
    public boolean isValueable(IBlockState state) {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        return switch (type) {
            case ORE_ALUMINUM, ORE_COPPER, ORE_GALENA, ORE_QUARTZ, ORE_SILICON, ORE_TIN, ORE_SOLAR_DUST -> true;
            default -> false;
        };
    }

    @Override
    public boolean canSustainPlant(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing direction, @Nonnull IPlantable plantable) {
        return false;
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        EnumBlockBasicVenus type = world.getBlockState(pos).getValue(BASIC_TYPE_VENUS);

        if (type == EnumBlockBasicVenus.ROCK_HARD || type == EnumBlockBasicVenus.ROCK_SOFT) {
            BlockPos above = pos.offset(EnumFacing.UP);
            IBlockState stateAbove = world.getBlockState(above);
            return stateAbove.getBlock().isAir(stateAbove, world, above);
        }

        return false;
    }

    @Override
    public boolean isReplaceableOreGen(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull Predicate<IBlockState> target) {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        return type == EnumBlockBasicVenus.ROCK_HARD;
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(BASIC_TYPE_VENUS, IBlockEnum.byMetadata(EnumBlockBasicVenus.class, meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BASIC_TYPE_VENUS).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BASIC_TYPE_VENUS);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        EnumBlockBasicVenus type = getStateFromMeta(meta).getValue(BASIC_TYPE_VENUS);
        return switch (type) {
            case ORE_ALUMINUM, ORE_COPPER, ORE_GALENA, ORE_QUARTZ, ORE_SILICON, ORE_TIN, ORE_SOLAR_DUST ->
                    EnumSortCategoryBlock.ORE;
            case LEAD_BLOCK -> EnumSortCategoryBlock.INGOT_BLOCK;
            default -> EnumSortCategoryBlock.GENERAL;
        };
    }

    public enum EnumBlockBasicVenus implements IBlockEnum {

        ROCK_SOFT(0, "venus_rock_0"),
        ROCK_HARD(1, "venus_rock_1"),
        ROCK_MAGMA(2, "venus_rock_2"),
        ROCK_VOLCANIC_DEPOSIT(3, "venus_rock_3"),
        ORE_ALUMINUM(4, "venus_ore_aluminum"),
        ORE_COPPER(5, "venus_ore_copper"),
        ORE_GALENA(6, "venus_ore_galena"),
        ORE_QUARTZ(7, "venus_ore_quartz"),
        ORE_SILICON(8, "venus_ore_silicon"),
        ORE_TIN(9, "venus_ore_tin"),
        LEAD_BLOCK(10, "lead_block"),
        ORE_SOLAR_DUST(11, "venus_ore_solar");

        private final int meta;
        private final String name;

        EnumBlockBasicVenus(int meta) {
            this(meta, null);
        }

        EnumBlockBasicVenus(int meta, String name) {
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

        public ItemStack getItemStack() {
            return new ItemStack(VenusBlocks.venusBlock, 1, this.meta);
        }
    }
}
