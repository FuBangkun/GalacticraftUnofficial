/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.items;

import micdoodle8.mods.galacticraft.api.prefab.item.ItemBasicBase;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class ItemBasicVenus extends ItemBasicBase implements IShiftDescription {

    public ItemBasicVenus(String name) {
        super(name);
    }

    @Override
    protected Class<? extends IItemEnum> getEnumClass() {
        return EnumBasicVenus.class;
    }

    @Override
    protected EnumSortCategoryItem hookGetCategory(ItemStack stack) {
        return switch (stack.getItemDamage()) {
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
