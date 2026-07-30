/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class ItemArmorGC extends ItemArmor implements ISortableItem, GCRarity {
    public ItemArmorGC(EntityEquipmentSlot armorIndex, String assetSuffix) {
        super(GCItems.ARMOR_STEEL, 0, armorIndex);
        this.setTranslationKey("steel_" + assetSuffix);
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return Galacticraft.galacticraftItemsTab;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        if (this.getArmorMaterial() == GCItems.ARMOR_STEEL) {
            if (stack.getItem() == GCItems.steelHelmet) {
                return new ResourceLocation(Reference.MOD_ID, "textures/model/armor/steel_1.png").toString();
            } else if (stack.getItem() == GCItems.steelChestplate || stack.getItem() == GCItems.steelBoots) {
                return new ResourceLocation(Reference.MOD_ID, "textures/model/armor/steel_2.png").toString();
            } else if (stack.getItem() == GCItems.steelLeggings) {
                return new ResourceLocation(Reference.MOD_ID, "textures/model/armor/steel_3.png").toString();
            }
        }

        return null;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return EnumSortCategoryItem.ARMOR;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == GCItems.basicItem && repair.getItemDamage() == 9;
    }
}
