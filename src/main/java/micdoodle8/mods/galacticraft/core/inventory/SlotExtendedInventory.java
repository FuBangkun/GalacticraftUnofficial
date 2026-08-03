/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlotExtendedInventory extends Slot {
    public SlotExtendedInventory(IInventory inventoryIn, int index, int xPosition, int yPosition) {
        super(inventoryIn, index, xPosition, yPosition);
    }

    @Override
    public int getSlotStackLimit() {
        return 1;
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return 1;
    }

    @Override
    public boolean isItemValid(ItemStack itemstack) {
        return GalacticraftRegistry.findMatchingGearID(itemstack, getTypeFromSlot()) >= 0;
    }

    private EnumExtendedInventorySlot getTypeFromSlot() {
        return switch (this.getSlotIndex()) {
            case 0 -> EnumExtendedInventorySlot.MASK;
            case 1 -> EnumExtendedInventorySlot.GEAR;
            case 2 -> EnumExtendedInventorySlot.LEFT_TANK;
            case 3 -> EnumExtendedInventorySlot.RIGHT_TANK;
            case 4 -> EnumExtendedInventorySlot.PARACHUTE;
            case 5 -> EnumExtendedInventorySlot.FREQUENCY_MODULE;
            case 6 -> EnumExtendedInventorySlot.THERMAL_HELMET;
            case 7 -> EnumExtendedInventorySlot.THERMAL_CHESTPLATE;
            case 8 -> EnumExtendedInventorySlot.THERMAL_LEGGINGS;
            case 9 -> EnumExtendedInventorySlot.THERMAL_BOOTS;
            case 10 -> EnumExtendedInventorySlot.SHIELD_CONTROLLER;
            default -> null;
        };
    }
}
