/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.items.ItemCanisterOxygenInfinite;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenTank;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.Objects;

public class ContainerExtendedInventory extends Container {
    private static final int PLAYER_INV_START = 0;
    private static final int PLAYER_INV_END = 36;
    private static final int ARMOR_SLOTS_START = 36;
    private static final int ARMOR_SLOTS_END = 40;
    private static final int EXTENDED_OXYGEN_START = 42;
    private static final int EXTENDED_OXYGEN_END = 44;
    private static final int EXTENDED_SLOTS_END = 51;

    public final InventoryPlayer inventoryPlayer;
    public final InventoryExtended extendedInventory;

    public ContainerExtendedInventory(EntityPlayer player, InventoryExtended extendedInventory) {
        this.inventoryPlayer = Objects.requireNonNull(player.inventory, "Player inventory cannot be null");
        this.extendedInventory = Objects.requireNonNull(extendedInventory, "Extended inventory cannot be null");

        this.initPlayerSlots(player);
        this.initExtendedSlots();
    }

    private void initPlayerSlots(EntityPlayer player) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 142));
        }

        for (int row = 0; row < 4; ++row) {
            this.addSlotToContainer(new SlotArmorGC(player, player.inventory, 39 - row, 61, 8 + row * 18, row));
        }
    }

    private void initExtendedSlots() {
        this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 0, 125, 26));
        this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 1, 125, 44));
        this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 2, 116, 62));
        this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 3, 134, 62));
        this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 4, 143, 26));
        this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 5, 107, 26));

        for (int i = 0; i < 4; ++i) {
            this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 6 + i, 79, 8 + i * 18));
        }

        this.addSlotToContainer(new SlotExtendedInventory(this.extendedInventory, 10, 125, 8));
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        var copyStack = ItemStack.EMPTY;
        final Slot slot = this.inventorySlots.get(slotIndex);

        if (slot == null || !slot.getHasStack()) {
            return copyStack;
        }

        final ItemStack currentStack = slot.getStack();
        copyStack = currentStack.copy();

        if (slotIndex >= PLAYER_INV_END) {
            if (!this.mergeItemStack(currentStack, PLAYER_INV_START, PLAYER_INV_END, true)) {
                return ItemStack.EMPTY;
            }
        }
        else {
            boolean transferred = tryMergeIntoRange(currentStack, ARMOR_SLOTS_START, ARMOR_SLOTS_END);

            if (!transferred) {
                if (currentStack.getItem() instanceof ItemOxygenTank || currentStack.getItem() instanceof ItemCanisterOxygenInfinite) {
                    transferred = this.mergeOneItem(currentStack, EXTENDED_OXYGEN_START, EXTENDED_OXYGEN_END);
                } else {
                    transferred = tryMergeIntoRange(currentStack, ARMOR_SLOTS_END, EXTENDED_SLOTS_END);
                }
            }

            if (transferred) {
                if (currentStack.getCount() == copyStack.getCount()) {
                    return ItemStack.EMPTY;
                }
                slot.onTake(player, currentStack);
                return copyStack;
            }

            if (slotIndex < 27) {
                if (!this.mergeItemStack(currentStack, 27, 36, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.mergeItemStack(currentStack, 0, 27, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (currentStack.isEmpty() || currentStack.getCount() == 0) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }

        if (currentStack.getCount() == copyStack.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, currentStack);
        return copyStack;
    }

    private boolean tryMergeIntoRange(ItemStack stack, int start, int end) {
        for (int j = start; j < end; j++) {
            if (this.inventorySlots.get(j).isItemValid(stack)) {
                return this.mergeOneItem(stack, j, j + 1);
            }
        }
        return false;
    }

    protected boolean mergeOneItem(ItemStack stackToMerge, int startSlot, int endSlot) {
        if (stackToMerge.isEmpty() || stackToMerge.getCount() <= 0) {
            return false;
        }

        for (int k = startSlot; k < endSlot; k++) {
            Slot targetSlot = this.inventorySlots.get(k);

            if (targetSlot.getStack().isEmpty()) {
                ItemStack singleItemCopy = stackToMerge.copy();
                singleItemCopy.setCount(1);
                stackToMerge.shrink(1);

                targetSlot.putStack(singleItemCopy);
                targetSlot.onSlotChanged();
                return true;
            }
        }

        return false;
    }
}