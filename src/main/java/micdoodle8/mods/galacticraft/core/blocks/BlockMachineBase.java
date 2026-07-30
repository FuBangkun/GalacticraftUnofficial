/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class BlockMachineBase extends BlockTileGC implements IShiftDescription, ISortableBlock {
    public static final int METADATA_MASK = 0x0C; // Used to select the machine type from metadata
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);

    protected EnumMachineBase<?>[] types;
    protected EnumMachineBase<?> typeBase;

    public BlockMachineBase(String assetName) {
        super(GCBlocks.machine);
        this.setHardness(1.0F);
        this.setSoundType(SoundType.METAL);
        this.setTranslationKey(assetName);
        this.initialiseTypes();
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    public static EnumFacing byIndex(IBlockState state) {
        if (state.getBlock() instanceof BlockMachineBase) {
            return state.getValue(BlockMachineBase.FACING);
        }
        return EnumFacing.NORTH;
    }

    protected abstract void initialiseTypes();

    @Override
    public void onBlockPlacedBy(World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state, EntityLivingBase placer, @Nonnull ItemStack stack) {
        int metadata = getMetaFromState(state);

        int angle = MathHelper.floor(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        int facingIndex = EnumFacing.byHorizontalIndex(angle).getOpposite().getHorizontalIndex();

        worldIn.setBlockState(pos, this.getStateFromMeta((metadata & METADATA_MASK) | facingIndex), 3);
    }

    /**
     * Called when the block is right-clicked by the player
     */
    @Override
    public boolean onMachineActivated(World world, BlockPos pos, IBlockState state, EntityPlayer entityPlayer, EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            entityPlayer.openGui(Galacticraft.instance, -1, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public boolean onSneakUseWrench(World world, BlockPos pos, EntityPlayer entityPlayer, EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {
        if (world.getTileEntity(pos) instanceof IMachineSides machineSides) {
            machineSides.nextSideConfiguration((TileEntity) machineSides);
            return true;
        }
        return false;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return this.typeBase.fromMetadata(getMetaFromState(state)).tileConstructor();
    }

    @Override
    public int damageDropped(@Nonnull IBlockState state) {
        return getMetaFromState(state) & METADATA_MASK;
    }

    public String getTranslationKey(int meta) {
        return this.typeBase.fromMetadata(meta).getTranslationKey();
    }

    @Override
    public String getShiftDescription(int meta) {
        return GCCoreUtil.translate(this.typeBase.fromMetadata(meta).getShiftDescriptionKey());
    }

    @Override
    public boolean showDescription(int meta) {
        return true;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.MACHINE;
    }

    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (var type : this.types) {
            list.add(new ItemStack(this, 1, type.getMetadata()));
        }
    }

    public interface EnumMachineBase<T extends Enum<T> & IStringSerializable> {
        int getMetadata();

        EnumMachineBase<T> fromMetadata(int meta);

        String getShiftDescriptionKey();

        String getTranslationKey();

        TileEntity tileConstructor();
    }
}