/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.items;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemDesc;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemBasicVenus extends ItemDesc implements ISortableItem, GCRarity {

    public ItemBasicVenus(String name) {
        super();
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setTranslationKey(name);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public CreativeTabs getCreativeTab() {
        return Galacticraft.galacticraftItemsTab;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (int i = 0; i < IItemEnum.all(EnumBasicVenus.class).length; i++) {
                list.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public String getTranslationKey(ItemStack par1ItemStack) {
        return "item." + IItemEnum.byMetadata(EnumBasicVenus.class, par1ItemStack.getItemDamage()).getName();
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return switch (meta) {
            case 0 -> EnumSortCategoryItem.GEAR;
            case 1 -> EnumSortCategoryItem.INGOT;
            default -> EnumSortCategoryItem.GENERAL;
        };
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer player, EnumHand hand) {
        ItemStack itemStack = player.getHeldItem(hand);

        if (player instanceof EntityPlayerMP && itemStack.getItemDamage() == 0) {
            GCPlayerStats stats = GCPlayerStats.get(player);
            ItemStack gear = stats.getExtendedInventory().getStackInSlot(10);

            if (gear.isEmpty()) {
                stats.getExtendedInventory().setInventorySlotContents(10, itemStack.copy());
                itemStack.setCount(0);
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, itemStack);
    }

    @Override
    public String getShiftDescription(int meta) {
        if (meta == 0) {
            return GCText.translate("item.shield_controller.description");
        }

        return "";
    }

    @Override
    public boolean showDescription(int meta) {
        return meta == 0;
    }

    public enum EnumBasicVenus implements IItemEnum {
        SHIELD_CONTROLLER,
        INGOT_LEAD,
        RADIOISOTOPE_CORE,
        ISOTHERMAL_FABRIC,
        DUST_SOLAR,
        SOLAR_PANEL_ARRAY,
        WAFER_SOLAR_ARRAY
    }
}
