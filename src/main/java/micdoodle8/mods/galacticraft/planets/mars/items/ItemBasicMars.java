/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class ItemBasicMars extends Item implements ISortableItem, GCRarity {

    public ItemBasicMars(String name) {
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
            for (int i = 0; i < IItemEnum.all(EnumBasicMars.class).length; i++) {
                list.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public String getTranslationKey(ItemStack par1ItemStack) {
        return "item." + IItemEnum.byMetadata(EnumBasicMars.class, par1ItemStack.getItemDamage()).getName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack par1ItemStack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (par1ItemStack != null && par1ItemStack.getItemDamage() == EnumBasicMars.REINFORCED_PLATE_T2.ordinal()) {
            tooltip.add(GCText.translate("item.tier2.desc"));
        }
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return switch (meta) {
            case 2 -> EnumSortCategoryItem.INGOT;
            case 3, 4 -> EnumSortCategoryItem.PLATE;
            default -> EnumSortCategoryItem.GENERAL;
        };
    }

    @Override
    public float getSmeltingExperience(ItemStack item) {
        return switch (item.getItemDamage()) {
            case 3 -> 1.5F;
            case 4 -> 1F;
            default -> -1F;
        };
    }

    public enum EnumBasicMars implements IItemEnum {
        RAW_DESH,
        STICK_DESH,
        INGOT_DESH,
        REINFORCED_PLATE_T2,
        PLATE_DESH,
        FLUID_MANIP
    }
}
