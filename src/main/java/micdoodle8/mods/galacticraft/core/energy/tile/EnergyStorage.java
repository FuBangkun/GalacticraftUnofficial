/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.tile;

import lombok.Getter;
import micdoodle8.mods.galacticraft.api.power.IEnergyStorageGC;
import net.minecraft.nbt.NBTTagCompound;

public class EnergyStorage extends net.minecraftforge.energy.EnergyStorage implements IEnergyStorageGC {

    @Getter
    protected int maxExtract;
    /**
     * Remaining per-tick extraction budget, used by energy source tiles.
     * Reset at the start of each produce() cycle.
     */
    public int maxExtractRemaining;

    public EnergyStorage(int capacity) {
        this(capacity, 60, 30);
    }

    public EnergyStorage(int capacity, int maxTransfer) {
        this(capacity, (int) (2.5F * maxTransfer), maxTransfer);
    }

    public EnergyStorage(int capacity, int maxReceive, int maxExtract) {
        super(capacity, maxReceive, maxExtract, 0);
        this.maxExtract = maxExtract;
        this.maxExtractRemaining = maxExtract;
    }

    public EnergyStorage readFromNBT(NBTTagCompound nbt) {
        if (nbt.hasKey("EnergyF")) {
            // Legacy: load from old float-based gJ NBT
            this.energy = Math.round(nbt.getFloat("EnergyF"));
        } else {
            this.energy = nbt.getInteger("Energy");
        }
        return this;
    }

    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        if (this.energy < 0) {
            this.energy = 0;
        }

        nbt.setInteger("Energy", Math.min(this.energy, this.capacity));
        return nbt;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;

        if (this.energy > capacity) {
            this.energy = capacity;
        }
    }

    public void setEnergyStored(int energy) {
        this.energy = Math.max(0, Math.min(energy, this.capacity));
    }

    /**
     * Sets the maximum energy transfer rate on input.
     * Call this AFTER setMaxExtract().
     */
    public void setMaxReceive(int maxReceive) {
        this.maxReceive = maxReceive;
    }

    /**
     * Sets the energy consumption/output rate per tick.
     * Also sets the receive rate to 2.5x the extract rate by default.
     * Call setMaxReceive() after this to override.
     */
    public void setMaxExtract(int maxExtract) {
        this.maxExtract = maxExtract;
        this.maxExtractRemaining = maxExtract;
        this.maxReceive = (int) (2.5F * maxExtract);
    }

    public int getMaxReceive() {
        return this.maxReceive;
    }

    @Override
    public float receiveEnergyGC(float maxReceive, boolean simulate) {
        return this.receiveEnergy(Math.round(maxReceive), simulate);
    }

    /**
     * Convenience method: receive energy with no simulation.
     */
    public float receiveEnergyGC(float maxReceive) {
        return this.receiveEnergy(Math.round(maxReceive), false);
    }

    @Override
    public float extractEnergyGC(float amount, boolean simulate) {
        return this.extractEnergy(Math.round(amount), simulate);
    }

    /**
     * Extract energy bypassing the per-tick maxExtract limit.
     */
    public float extractEnergyGCnoMax(float amount, boolean simulate) {
        float energyExtracted = Math.min(this.energy, amount);

        if (!simulate) {
            this.energy -= (int) energyExtracted;
        }

        return energyExtracted;
    }

    @Override
    public float getEnergyStoredGC() {
        return this.getEnergyStored();
    }

    @Override
    public float getCapacityGC() {
        return this.getMaxEnergyStored();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (obj instanceof EnergyStorage) {
            EnergyStorage storage = (EnergyStorage) obj;
            return storage.getEnergyStored() == this.getEnergyStored()
                    && storage.getMaxEnergyStored() == this.getMaxEnergyStored()
                    && storage.getMaxReceive() == this.getMaxReceive()
                    && storage.getMaxExtract() == this.getMaxExtract();
        }
        return false;
    }
}
