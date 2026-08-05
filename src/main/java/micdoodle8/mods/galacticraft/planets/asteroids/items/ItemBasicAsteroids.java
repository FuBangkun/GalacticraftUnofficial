/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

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

public class ItemBasicAsteroids extends Item implements ISortableItem, GCRarity {

    public ItemBasicAsteroids(String name) {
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
            for (int i = 0; i < IItemEnum.all(EnumBasicAsteroids.class).length; i++) {
                list.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public String getTranslationKey(ItemStack par1ItemStack) {
        return "item." + IItemEnum.byMetadata(EnumBasicAsteroids.class, par1ItemStack.getItemDamage()).getName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack par1ItemStack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (par1ItemStack != null && par1ItemStack.getItemDamage() == EnumBasicAsteroids.REINFORCED_PLATE_T3.ordinal()) {
            tooltip.add(GCText.translate("item.tier3.desc"));
        }
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return switch (meta) {
            case 0 -> EnumSortCategoryItem.INGOT;
            case 5, 6 -> EnumSortCategoryItem.PLATE;
            default -> EnumSortCategoryItem.GENERAL;
        };
    }

    @Override
    public float getSmeltingExperience(ItemStack item) {
        return switch (item.getItemDamage()) {
            case 5 -> 2F;
            case 6 -> 1F;
            default -> -1F;
        };
    }

    public enum EnumBasicAsteroids implements IItemEnum {
        INGOT_TITANIUM,
        ENGINE_T2,
        ROCKET_FINS_T2,
        SHARD_IRON,
        SHARD_TITANIUM,
        REINFORCED_PLATE_T3,
        PLATE_TITANIUM,
        THERMAL_CLOTH,
        BEAM_CORE,
        DUST_TITANIUM
    }
}
