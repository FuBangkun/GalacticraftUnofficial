/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.items;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public class ItemMoon extends Item implements ISortableItem, GCRarity {

    public ItemMoon(String str) {
        super();
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setTranslationKey(str);
        this.setCreativeTab(Galacticraft.galacticraftItemsTab);
    }

    @Override
    public void getSubItems(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (int i = 0; i < IItemEnum.all(EnumMoon.class).length; i++) {
                list.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    @Nonnull
    public String getTranslationKey(ItemStack par1ItemStack) {
        return "item." + IItemEnum.byMetadata(EnumMoon.class, par1ItemStack.getItemDamage()).getName();
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        if (meta == 0) {
            return EnumSortCategoryItem.INGOT;
        }
        return EnumSortCategoryItem.PLATE;
    }

    @Override
    public float getSmeltingExperience(ItemStack item) {
        if (item.getItemDamage() == 1) {
            return 1F;
        }
        return -1F;
    }

    public enum EnumMoon implements IItemEnum {
        INGOT_METEORIC_IRON,
        PLATE_METEORIC_IRON
    }
}
