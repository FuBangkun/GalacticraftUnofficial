/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.items;

import micdoodle8.mods.galacticraft.api.prefab.item.ItemBasicBase;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.item.ItemStack;

public class ItemMoon extends ItemBasicBase {

    public ItemMoon(String str) {
        super(str);
    }

    @Override
    protected Class<? extends IItemEnum> getEnumClass() {
        return EnumMoon.class;
    }

    @Override
    protected EnumSortCategoryItem hookGetCategory(ItemStack stack) {
        return stack.getItemDamage() == 0 ? EnumSortCategoryItem.INGOT : EnumSortCategoryItem.PLATE;
    }

    @Override
    protected float hookGetSmeltingExperience(ItemStack stack) {
        return stack.getItemDamage() == 1 ? 1F : -1F;
    }

    public enum EnumMoon implements IItemEnum {
        INGOT_METEORIC_IRON,
        PLATE_METEORIC_IRON
    }
}
