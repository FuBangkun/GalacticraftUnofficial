/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial.traits;

import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import net.minecraft.nbt.NBTTagCompound;

public class EnergyEmitterTrait implements ITrait {
	private float energyLevel;

	public EnergyEmitterTrait() {
	}

	public EnergyEmitterTrait(float energyLevel) {
		this.energyLevel = energyLevel;
	}

	public float getEnergyLevel() {
		return energyLevel;
	}

	public EnergyEmitterTrait setEnergyLevel(float energyLevel) {
		this.energyLevel = energyLevel;
		return this;
	}

	@Override
	public NBTTagCompound serializeNBT() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setFloat("energyLevel", this.energyLevel);
		return nbt;
	}

	@Override
	public void deserializeNBT(NBTTagCompound nbt) {
		this.energyLevel = nbt.getFloat("energyLevel");
	}
}
