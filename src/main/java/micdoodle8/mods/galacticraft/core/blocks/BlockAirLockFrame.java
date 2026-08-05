/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCText;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockAirLockFrame extends BlockAdvancedTile implements IShiftDescription, ISortableBlock {
    private static final PropertyEnum<EnumAirLockType> AIR_LOCK_TYPE = PropertyEnum.create("airlocktype", EnumAirLockType.class);

    public BlockAirLockFrame(String assetName) {
        super(Material.ROCK);
        this.setDefaultState(this.blockState.getBaseState().withProperty(AIR_LOCK_TYPE, EnumAirLockType.AIR_LOCK_FRAME));
        this.setHardness(1.0F);
        this.setSoundType(SoundType.METAL);
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, NonNullList<ItemStack> list) {
        list.add(new ItemStack(this, 1, EnumAirLockType.AIR_LOCK_FRAME.getMetadata()));
        list.add(new ItemStack(this, 1, EnumAirLockType.AIR_LOCK_CONTROLLER.getMetadata()));
    }

    @Override
    public boolean canPlaceBlockAt(@Nonnull World worldIn, @Nonnull BlockPos pos) {
        return true;
    }

    @Override
    public void onBlockPlacedBy(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull EntityLivingBase placer, @Nonnull ItemStack stack) {
        super.onBlockPlacedBy(worldIn, pos, state, placer, stack);

        TileEntity tile = worldIn.getTileEntity(pos);

        if (tile instanceof TileEntityAirLockController && placer instanceof EntityPlayer) {
            ((TileEntityAirLockController) tile).ownerName = PlayerUtil.getName(((EntityPlayer) placer));
        }
    }

    @Override
    public TileEntity createTileEntity(@Nonnull World world, IBlockState state) {
        if (state.getValue(AIR_LOCK_TYPE).getMetadata() == EnumAirLockType.AIR_LOCK_FRAME.getMetadata()) {
            return new TileEntityAirLock();
        } else {
            return new TileEntityAirLockController();
        }
    }

    @Override
    public boolean canConnectRedstone(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, EnumFacing side) {
        return true;
    }

    @Override
    public boolean onMachineActivated(World world, BlockPos pos, IBlockState state, EntityPlayer entityPlayer, EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {
        TileEntity tile = world.getTileEntity(pos);

        if (state.getValue(AIR_LOCK_TYPE).getMetadata() == EnumAirLockType.AIR_LOCK_CONTROLLER.getMetadata() && tile instanceof TileEntityAirLockController) {
            entityPlayer.openGui(Galacticraft.instance, -1, world, pos.getX(), pos.getY(), pos.getZ());
            return true;
        }

        return false;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity tile = worldIn.getTileEntity(pos);

        if (tile instanceof TileEntityAirLockController) {
            ((TileEntityAirLockController) tile).unsealAirLock();
        }

        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public int damageDropped(@Nonnull IBlockState state) {
        return getMetaFromState(state);
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(AIR_LOCK_TYPE, IBlockEnum.byMetadata(EnumAirLockType.class, meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(AIR_LOCK_TYPE).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, AIR_LOCK_TYPE);
    }

    @Override
    public String getShiftDescription(int itemDamage) {
        return GCText.translate(this.getTranslationKey() + ".description");
    }

    @Override
    public boolean showDescription(int itemDamage) {
        return true;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.MACHINE;
    }

    private enum EnumAirLockType implements IBlockEnum {
        AIR_LOCK_FRAME(0),
        AIR_LOCK_CONTROLLER(1);

        private final int meta;

        EnumAirLockType(int meta) {
            this.meta = meta;
        }

        @Override
        public int getMetadata() {
            return this.meta;
        }
    }
}
