/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial.traits;

import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import java.util.ArrayList;
import java.util.List;

public class AtmosphereTrait implements ITrait {
	private Boolean breathable;
	private boolean hasPrecipitation;
	private boolean corrosive;
	private float thermalLevel;
	private float windLevel;
	private float density;
	private List<EnumAtmosphericGas> composition = new ArrayList<>();

	public AtmosphereTrait() {
	}

	public AtmosphereTrait(Boolean breathable, boolean hasPrecipitation, boolean corrosive, float thermalLevel, float windLevel, float density) {
		this.breathable = breathable;
		this.hasPrecipitation = hasPrecipitation;
		this.corrosive = corrosive;
		this.thermalLevel = thermalLevel;
		this.windLevel = windLevel;
		this.density = density;
	}

	public boolean isBreathable() {
		if (this.breathable == null) {
			return this.isGasPresent(EnumAtmosphericGas.OXYGEN) && !this.isGasPresent(EnumAtmosphericGas.CO2);
		}
		return this.breathable;
	}

	public boolean hasPrecipitation() {
		return hasPrecipitation;
	}

	public boolean isCorrosive() {
		return corrosive;
	}

	public float getThermalLevel() {
		return thermalLevel;
	}

	public float getWindLevel() {
		return windLevel;
	}

	public float getDensity() {
		return density;
	}

	public List<EnumAtmosphericGas> getComposition() {
		return composition;
	}

	public AtmosphereTrait addGas(EnumAtmosphericGas gas) {
		this.composition.add(gas);
		return this;
	}

	public AtmosphereTrait addGases(EnumAtmosphericGas... gases) {
		for (EnumAtmosphericGas gas : gases) {
			this.composition.add(gas);
		}
		return this;
	}

	public boolean isGasPresent(EnumAtmosphericGas gas) {
		return this.composition.contains(gas);
	}

	public boolean hasNoGases() {
		return this.composition.isEmpty();
	}

	@Override
	public NBTTagCompound serializeNBT() {
		NBTTagCompound nbt = new NBTTagCompound();
		if (this.breathable != null) {
			nbt.setBoolean("breathable", this.breathable);
			nbt.setBoolean("breathableSet", true);
		}
		nbt.setBoolean("hasPrecipitation", this.hasPrecipitation);
		nbt.setBoolean("corrosive", this.corrosive);
		nbt.setFloat("thermalLevel", this.thermalLevel);
		nbt.setFloat("windLevel", this.windLevel);
		nbt.setFloat("density", this.density);
		NBTTagList list = new NBTTagList();
		for (EnumAtmosphericGas gas : this.composition) {
			list.appendTag(new NBTTagString(gas.name()));
		}
		nbt.setTag("composition", list);
		return nbt;
	}

	@Override
	public void deserializeNBT(NBTTagCompound nbt) {
		if (nbt.getBoolean("breathableSet")) {
			this.breathable = nbt.getBoolean("breathable");
		} else {
			this.breathable = null;
		}
		this.hasPrecipitation = nbt.getBoolean("hasPrecipitation");
		this.corrosive = nbt.getBoolean("corrosive");
		this.thermalLevel = nbt.getFloat("thermalLevel");
		this.windLevel = nbt.getFloat("windLevel");
		this.density = nbt.getFloat("density");
		this.composition.clear();
		NBTTagList list = nbt.getTagList("composition", 8);
		for (int i = 0; i < list.tagCount(); i++) {
			try {
				this.composition.add(EnumAtmosphericGas.valueOf(list.getStringTagAt(i)));
			} catch (IllegalArgumentException ignored) {
			}
		}
	}
}
