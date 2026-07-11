/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import net.minecraft.block.BlockDragonEgg;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;

public class BlockCreeperEgg extends BlockDragonEgg implements IShiftDescription, ISortableBlock {
	protected static final AxisAlignedBB DRAGON_EGG_AABB = new AxisAlignedBB(0.0625D, 0.0D, 0.0625D, 0.9375D, 1.0D, 0.9375D);

	public BlockCreeperEgg(String assetName) {
		super();
		this.setTranslationKey(assetName);
	}

	@Override
	public AxisAlignedBB getBoundingBox(@Nonnull IBlockState state, @Nonnull IBlockAccess source, @Nonnull BlockPos pos) {
		return DRAGON_EGG_AABB;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public CreativeTabs getCreativeTab() {
		return GalacticraftCore.galacticraftBlocksTab;
	}

	@Override
	public boolean onBlockActivated(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull EntityPlayer playerIn, @Nonnull EnumHand hand, @Nonnull EnumFacing side, float hitX, float hitY, float hitZ) {
		return false;
	}

	@Override
	public void onBlockClicked(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull EntityPlayer playerIn) {

	}

	@Override
	@SideOnly(Side.CLIENT)
	public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
		return ItemStack.EMPTY;
	}

	@Override
	public void onBlockExploded(World world, @Nonnull BlockPos pos, @Nonnull Explosion explosion) {
		if (!world.isRemote) {
			EntityEvolvedCreeper creeper = new EntityEvolvedCreeper(world);
			creeper.setPosition(pos.getX() + 0.5, pos.getY() + 3, pos.getZ() + 0.5);
			creeper.setChild(true);
			world.spawnEntity(creeper);
		}

		world.setBlockToAir(pos);
		this.onExplosionDestroy(world, pos, explosion);
	}

	@Override
	public boolean canDropFromExplosion(@Nonnull Explosion explose) {
		return false;
	}

	// Can only be harvested with a Sticky Desh Pickaxe
	@Override
	public boolean canHarvestBlock(@Nonnull IBlockAccess world, @Nonnull BlockPos pos, EntityPlayer player) {
		ItemStack stack = player.inventory.getCurrentItem();
		if (stack.isEmpty()) {
			return player.canHarvestBlock(world.getBlockState(pos));
		}
		return stack.getItem() == MarsItems.deshPickSlime;
	}

	@SuppressWarnings("deprecation")
	@Override
	public float getPlayerRelativeBlockHardness(@Nonnull IBlockState state, EntityPlayer player, @Nonnull World worldIn, @Nonnull BlockPos pos) {
		if (player.inventory.getCurrentItem().getItem() == MarsItems.deshPickSlime) {
			return 0.2F;
		}

		return super.getPlayerRelativeBlockHardness(state, player, worldIn, pos);
	}

	@Override
	public String getShiftDescription(int meta) {
		return GCCoreUtil.translate(this.getTranslationKey() + ".description");
	}

	@Override
	public boolean showDescription(int meta) {
		return true;
	}

	@Override
	public EnumSortCategoryBlock getCategory(int meta) {
		return EnumSortCategoryBlock.EGG;
	}
}
