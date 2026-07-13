/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial.traits;

import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import java.util.ArrayList;
import java.util.List;

public class HazardTrait implements ITrait {
	public enum HazardType {
		EXTREME_HEAT,
		EXTREME_COLD,
		HIGH_RADIATION,
		CORROSIVE,
		TOXIC,
		VACUUM
	}

	private List<HazardType> hazards = new ArrayList<>();

	public HazardTrait() {
	}

	public HazardTrait(HazardType... hazards) {
		for (HazardType type : hazards) {
			this.hazards.add(type);
		}
	}

	public List<HazardType> getHazards() {
		return hazards;
	}

	public HazardTrait addHazard(HazardType type) {
		if (!this.hazards.contains(type)) {
			this.hazards.add(type);
		}
		return this;
	}

	public boolean hasHazard(HazardType type) {
		return this.hazards.contains(type);
	}

	@Override
	public NBTTagCompound serializeNBT() {
		NBTTagCompound nbt = new NBTTagCompound();
		NBTTagList list = new NBTTagList();
		for (HazardType hazard : this.hazards) {
			list.appendTag(new NBTTagString(hazard.name()));
		}
		nbt.setTag("hazards", list);
		return nbt;
	}

	@Override
	public void deserializeNBT(NBTTagCompound nbt) {
		this.hazards.clear();
		NBTTagList list = nbt.getTagList("hazards", 8);
		for (int i = 0; i < list.tagCount(); i++) {
			try {
				this.hazards.add(HazardType.valueOf(list.getStringTagAt(i)));
			} catch (IllegalArgumentException ignored) {
			}
		}
	}
}
