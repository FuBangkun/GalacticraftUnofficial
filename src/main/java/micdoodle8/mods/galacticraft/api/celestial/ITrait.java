/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial;

import net.minecraft.nbt.NBTTagCompound;

public interface ITrait {
	NBTTagCompound serializeNBT();

	void deserializeNBT(NBTTagCompound nbt);
}
