/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.prefab.item.ItemBasicBase;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class ItemBasicAsteroids extends ItemBasicBase {

    public ItemBasicAsteroids(String name) {
        super(name);
    }

    @Override
    protected Class<? extends IItemEnum> getEnumClass() {
        return EnumBasicAsteroids.class;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (stack.getItemDamage() == EnumBasicAsteroids.REINFORCED_PLATE_T3.ordinal()) {
            tooltip.add(GCText.translate("item.tier3.desc"));
        }
    }

    @Override
    protected EnumSortCategoryItem hookGetCategory(ItemStack stack) {
        return switch (stack.getItemDamage()) {
            case 0 -> EnumSortCategoryItem.INGOT;
            case 5, 6 -> EnumSortCategoryItem.PLATE;
            default -> EnumSortCategoryItem.GENERAL;
        };
    }

    @Override
    protected float hookGetSmeltingExperience(ItemStack stack) {
        return switch (stack.getItemDamage()) {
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
