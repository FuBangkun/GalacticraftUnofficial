/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public class ItemRocketEngineGC extends Item implements ISortableItem, GCRarity {

    public ItemRocketEngineGC(String assetName) {
        super();
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setTranslationKey(assetName);
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return Galacticraft.galacticraftItemsTab;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return this.getTranslationKey() + "." + IItemEnum.byMetadata(EnumRocketEngine.class, itemStack.getItemDamage()).getName();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (int i = 0; i < IItemEnum.all(EnumRocketEngine.class).length; i++) {
                list.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return EnumSortCategoryItem.GENERAL;
    }

    public enum EnumRocketEngine implements IItemEnum {
        ENGINE_T1,
        BOOSTER_T1
    }
}
