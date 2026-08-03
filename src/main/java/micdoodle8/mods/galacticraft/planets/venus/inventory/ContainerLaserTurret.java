/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.inventory;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerLaserTurret extends Container {
    private final TileEntityLaserTurret tileEntity;

    public ContainerLaserTurret(InventoryPlayer playerInventory, TileEntityLaserTurret laserTurret) {
        this.tileEntity = laserTurret;

        this.addSlotToContainer(new SlotSpecific(laserTurret, 0, 82, 103, IItemElectric.class));

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 137 + row * 18));
            }
        }

        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(playerInventory, col, 8 + col * 18, 195));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.tileEntity.isUsableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        ItemStack itemStackResult = ItemStack.EMPTY;
        final Slot slot = this.inventorySlots.get(slotIndex);
        final int totalSlots = this.inventorySlots.size();

        if (slot != null && slot.getHasStack()) {
            final ItemStack stack = slot.getStack();
            itemStackResult = stack.copy();
            boolean movedToMachineSlot = false;

            if (slotIndex == 0) {
                if (!this.mergeItemStack(stack, totalSlots - 36, totalSlots, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (EnergyUtil.isElectricItem(stack.getItem())) {
                    if (!this.mergeItemStack(stack, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                    movedToMachineSlot = true;
                } else {
                    if (slotIndex < totalSlots - 9) {
                        if (!this.mergeItemStack(stack, totalSlots - 9, totalSlots, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.mergeItemStack(stack, totalSlots - 36, totalSlots - 9, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (stack.isEmpty()) {
                if (movedToMachineSlot && itemStackResult.getCount() > 1) {
                    ItemStack remainder = itemStackResult.copy();
                    remainder.shrink(1);
                    slot.putStack(remainder);
                } else {
                    slot.putStack(ItemStack.EMPTY);
                }
            } else {
                slot.onSlotChanged();
            }

            if (stack.getCount() == itemStackResult.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack);
        }

        return itemStackResult;
    }
}