/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import micdoodle8.mods.galacticraft.api.prefab.item.ItemBasicBase;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemBasicMars extends ItemBasicBase {

    public ItemBasicMars(String name) {
        super(name);
    }

    @Override
    protected Class<? extends IItemEnum> getEnumClass() {
        return EnumBasicMars.class;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (stack.getItemDamage() == EnumBasicMars.REINFORCED_PLATE_T2.ordinal()) {
            tooltip.add(GCText.translate("item.tier2.desc"));
        }
    }

    @Override
    protected EnumSortCategoryItem hookGetCategory(ItemStack stack) {
        return switch (stack.getItemDamage()) {
            case 2 -> EnumSortCategoryItem.INGOT;  // INGOT_DESH
            case 3, 4 -> EnumSortCategoryItem.PLATE;  // REINFORCED_PLATE_T2, PLATE_DESH
            default -> EnumSortCategoryItem.GENERAL;
        };
    }

    @Override
    protected float hookGetSmeltingExperience(ItemStack stack) {
        return switch (stack.getItemDamage()) {
            case 4 -> 1.5F;  // PLATE_DESH
            case 3 -> 1F;    // REINFORCED_PLATE_T2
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
