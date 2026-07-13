/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial.traits;

import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import net.minecraft.nbt.NBTTagCompound;

public class SpaceStationTrait implements ITrait {
	@Override
	public NBTTagCompound serializeNBT() {
		return new NBTTagCompound();
	}

	@Override
	public void deserializeNBT(NBTTagCompound nbt) {
	}
}
