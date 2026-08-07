/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.item;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

/**
 * Generic base class for planet material metadata items.
 * Eliminates the duplicated skeleton shared by ItemBasic (core), ItemBasicMars,
 * ItemBasicAsteroids, ItemBasicVenus, ItemMoon, etc.
 * <p>
 * Each subclass declares a nested {@code enum EnumBasicX implements IItemEnum}
 * and overrides the hooks.
 */
public abstract class ItemBasicBase extends Item implements ISortableItem, GCRarity {

    protected ItemBasicBase(String name) {
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setTranslationKey(name);
    }

    /** @return the enum class for subtypes. */
    protected abstract Class<? extends IItemEnum> getEnumClass();

    @Override
    public CreativeTabs getCreativeTab() {
        return Galacticraft.galacticraftItemsTab;
    }

    /** @return the sort category for the given item. Default: GENERAL. */
    protected EnumSortCategoryItem hookGetCategory(ItemStack stack) {
        return EnumSortCategoryItem.GENERAL;
    }

    /** @return the smelting experience for the given item. Default: -1 (no XP). */
    protected float hookGetSmeltingExperience(ItemStack stack) {
        return -1F;
    }

    // =========================================================================
    // Generic implementations
    // =========================================================================

    @SuppressWarnings("unchecked")
    private <T extends Enum<T> & IItemEnum> T[] enumValues() {
        Class<T> clazz = (Class<T>) getEnumClass();
        return clazz.getEnumConstants();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (var type : enumValues()) {
                list.add(new ItemStack(this, 1, type.getMetadata()));
            }
        }
    }

    private <T extends Enum<T> & IItemEnum> T fromMeta(int meta) {
        T[] values = enumValues();
        return (meta >= 0 && meta < values.length) ? values[meta] : values[0];
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return "item." + fromMeta(stack.getItemDamage()).getName();
    }

    @Override
    public int getMetadata(int meta) {
        return meta;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return hookGetCategory(new ItemStack(this, 1, meta));
    }

    @Override
    public float getSmeltingExperience(ItemStack item) {
        return hookGetSmeltingExperience(item);
    }
}
