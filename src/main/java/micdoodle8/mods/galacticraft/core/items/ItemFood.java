/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemFood extends net.minecraft.item.ItemFood implements ISortableItem, GCRarity {
	public static final String[] names = {
			"apple",             // 0
			"carrot",            // 1
			"melon",             // 2
			"potato",            // 3
			"mushroom_stew",     // 4
			"bread",             // 5
			"porkchop",          // 6
			"cooked_porkchop",   // 7
			"fish",              // 8
			"salmon",            // 9
			"cooked_fish",       // 10
			"cooked_salmon",     // 11
			"cookie",            // 12
			"beef",              // 13
			"cooked_beef",       // 14
			"chicken",           // 15
			"cooked_chicken",    // 16
			"baked_potato",      // 17
			"pumpkin_pie",       // 18
			"rabbit",            // 19
			"cooked_rabbit",     // 20
			"rabbit_stew",       // 21
			"mutton",            // 22
			"cooked_mutton",     // 23
			"beetroot",          // 24
			"beetroot_soup"      // 25
	};

	public ItemFood(String assetName) {
		super(2, 0.3F, false);
		this.setMaxDamage(0);
		this.setHasSubtypes(true);
		this.setTranslationKey(assetName);
	}

	@Override
	public CreativeTabs getCreativeTab() {
		return GalacticraftCore.galacticraftItemsTab;
	}

	@Override
	@Nonnull
	public String getTranslationKey(@Nonnull ItemStack itemStack) {
		return "item.canned_food";
	}

	@Override
	public void getSubItems(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
		if (tab == GalacticraftCore.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
			for (int i = 0; i < names.length; i++) {
				list.add(new ItemStack(this, 1, i));
			}
		}
	}

	@Override
	public int getMetadata(int par1) {
		return par1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack par1ItemStack, @Nullable World worldIn, @Nonnull List<String> tooltip, @Nonnull ITooltipFlag flagIn) {
		int meta = par1ItemStack.getItemDamage();
		if (meta >= 0 && meta < names.length) {
			tooltip.add(EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("item.canned_food." + names[meta] + ".name"));
		}
	}

	@Override
	public int getHealAmount(ItemStack par1ItemStack) {
		switch (par1ItemStack.getItemDamage()) {
			case 0:  // apple
			case 1:  // carrot
				return 8;
			case 2:  // melon
				return 4;
			case 3:  // potato
				return 2;
			case 4:  // mushroom_stew
			case 6:  // porkchop
			case 13: // beef
			case 19: // rabbit
			case 25: // beetroot_soup
				return 6;
			case 5:  // bread
			case 10: // cooked_fish
			case 17: // baked_potato
			case 20: // cooked_rabbit
			case 21: // rabbit_stew
				return 10;
			case 7:  // cooked_porkchop
			case 14: // cooked_beef
			case 18: // pumpkin_pie
				return 16;
			case 8:  // fish
			case 9:  // salmon
			case 12: // cookie
			case 15: // chicken
				return 4;
			case 11: // cooked_salmon
			case 16: // cooked_chicken
			case 23: // cooked_mutton
				return 12;
			case 22: // mutton
				return 8;
			case 24: // beetroot
				return 2;
			default:
				return 0;
		}
	}

	@Override
	public float getSaturationModifier(ItemStack par1ItemStack) {
		switch (par1ItemStack.getItemDamage()) {
			case 0:  // apple
			case 2:  // melon
			case 3:  // potato
			case 8:  // fish
			case 9:  // salmon
			case 12: // cookie
			case 24: // beetroot
				return 0.3F;
			case 1:  // carrot
			case 4:  // mushroom_stew
			case 5:  // bread
			case 10: // cooked_fish
			case 15: // chicken
			case 17: // baked_potato
			case 18: // pumpkin_pie
			case 19: // rabbit
			case 20: // cooked_rabbit
			case 21: // rabbit_stew
			case 25: // beetroot_soup
				return 0.6F;
			case 6:  // porkchop
			case 13: // beef
			case 22: // mutton
				return 0.3F;
			case 7:  // cooked_porkchop
			case 11: // cooked_salmon
			case 14: // cooked_beef
			case 16: // cooked_chicken
			case 23: // cooked_mutton
				return 0.8F;
			default:
				return 0.0F;
		}
	}

	@Override
	@Nonnull
	public ItemStack onItemUseFinish(@Nonnull ItemStack stack, @Nonnull World worldIn, @Nonnull EntityLivingBase entityLiving) {
		if (entityLiving instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer) entityLiving;
			player.getFoodStats().addStats(this, stack);

			net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(GCItems.canister, 1, 0));
		}

		worldIn.playSound(null, entityLiving.posX, entityLiving.posY, entityLiving.posZ, SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.PLAYERS, 0.5F, worldIn.rand.nextFloat() * 0.1F + 0.9F);

		stack.shrink(1);
		return stack;
	}

	@Override
	public EnumSortCategoryItem getCategory(int meta) {
		return EnumSortCategoryItem.GENERAL;
	}
}