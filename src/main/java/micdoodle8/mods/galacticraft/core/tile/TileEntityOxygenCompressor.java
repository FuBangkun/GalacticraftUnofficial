/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.api.item.IItemOxygenSupply;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenCompressor;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenTank;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;

import java.util.EnumSet;

public class TileEntityOxygenCompressor extends TileEntityOxygen {
    public static final int TANK_TRANSFER_SPEED = 2;
    private boolean usingEnergy = false;

    public TileEntityOxygenCompressor() {
        super("container.oxygencompressor.name", 1200, 16);
        this.storage.setMaxExtract(15);
        inventory = NonNullList.withSize(3, ItemStack.EMPTY);
    }

    @Override
    public void update() {
        if (!this.world.isRemote) {
            ItemStack oxygenItemStack = this.getStackInSlot(2);
            if (oxygenItemStack != null && oxygenItemStack.getItem() instanceof IItemOxygenSupply oxygenItem) {
                int oxygenDraw = (int) Math.floor(Math.min(this.oxygenPerTick * 2.5F, this.getMaxOxygenStored() - this.getOxygenStored()));
                this.setOxygenStored(getOxygenStored() + oxygenItem.discharge(oxygenItemStack, oxygenDraw));
                if (this.getOxygenStored() > this.getMaxOxygenStored()) {
                    this.setOxygenStored(this.getOxygenStored());
                }
            }
        }

        super.update();

        if (!this.world.isRemote) {
            this.usingEnergy = false;
            if (this.getOxygenStored() > 0 && this.hasEnoughEnergyToRun) {
                ItemStack tank0 = this.getInventory().getFirst();

                if (!tank0.isEmpty()) {
                    if (tank0.getItem() instanceof ItemOxygenTank && tank0.getItemDamage() > 0) {
                        tank0.setItemDamage(tank0.getItemDamage() - TileEntityOxygenCompressor.TANK_TRANSFER_SPEED);
                        this.setOxygenStored(this.getOxygenStored() - TileEntityOxygenCompressor.TANK_TRANSFER_SPEED);
                        this.usingEnergy = true;
                    }
                }
            }
        }
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    // ISidedInventory Implementation:

    @Override
    public int[] getSlotsForFace(EnumFacing side) {
        return new int[]
                {0, 1, 2};
    }

    @Override
    public boolean canInsertItem(int slotID, ItemStack itemstack, EnumFacing side) {
        if (this.isItemValidForSlot(slotID, itemstack)) {
            return switch (slotID) {
                case 0 -> itemstack.getItemDamage() > 1;
                case 1 -> ItemElectricBase.isElectricItemCharged(itemstack);
                case 2 -> itemstack.getItemDamage() < itemstack.getItem().getMaxDamage();
                default -> false;
            };
        }
        return false;
    }

    @Override
    public boolean canExtractItem(int slotID, ItemStack itemstack, EnumFacing side) {
        return switch (slotID) {
            case 0 -> itemstack.getItem() instanceof ItemOxygenTank && itemstack.getItemDamage() == 0;
            case 1 -> ItemElectricBase.isElectricItemEmpty(itemstack);
            case 2 -> FluidUtil.isEmptyContainer(itemstack);
            default -> false;
        };
    }

    @Override
    public boolean isItemValidForSlot(int slotID, ItemStack itemstack) {
        return switch (slotID) {
            case 0 -> itemstack.getItem() instanceof ItemOxygenTank;
            case 1 -> ItemElectricBase.isElectricItem(itemstack.getItem());
            case 2 -> itemstack.getItem() instanceof IItemOxygenSupply;
            default -> false;
        };

    }

    @Override
    public boolean shouldUseEnergy() {
        return this.usingEnergy;
    }

    @Override
    public EnumFacing byIndex() {
        IBlockState state = this.world.getBlockState(getPos());
        if (state.getBlock() instanceof BlockOxygenCompressor) {
            return state.getValue(BlockOxygenCompressor.FACING).rotateY();
        }
        return EnumFacing.NORTH;
    }

    @Override
    public EnumFacing getElectricInputDirection() {
        return this.byIndex();
    }

    @Override
    public ItemStack getBatteryInSlot() {
        return this.getStackInSlot(1);
    }

    @Override
    public boolean shouldUseOxygen() {
        return false;
    }

    @Override
    public EnumSet<EnumFacing> getOxygenInputDirections() {
        return EnumSet.of(this.getElectricInputDirection().getOpposite());
    }
}
