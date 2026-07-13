/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial.traits;

import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

public class GatewayTrait implements ITrait {
	private ResourceLocation targetNode;
	private int tierRequired;

	public GatewayTrait() {
	}

	public GatewayTrait(ResourceLocation targetNode) {
		this.targetNode = targetNode;
	}

	public GatewayTrait(ResourceLocation targetNode, int tierRequired) {
		this.targetNode = targetNode;
		this.tierRequired = tierRequired;
	}

	public ResourceLocation getTargetNode() {
		return targetNode;
	}

	public int getTierRequired() {
		return tierRequired;
	}

	public GatewayTrait setTierRequired(int tierRequired) {
		this.tierRequired = tierRequired;
		return this;
	}

	@Override
	public NBTTagCompound serializeNBT() {
		NBTTagCompound nbt = new NBTTagCompound();
		if (this.targetNode != null) {
			nbt.setString("targetDomain", this.targetNode.getNamespace());
			nbt.setString("targetPath", this.targetNode.getPath());
		}
		nbt.setInteger("tierRequired", this.tierRequired);
		return nbt;
	}

	@Override
	public void deserializeNBT(NBTTagCompound nbt) {
		if (nbt.hasKey("targetDomain") && nbt.hasKey("targetPath")) {
			this.targetNode = new ResourceLocation(nbt.getString("targetDomain"), nbt.getString("targetPath"));
		}
		this.tierRequired = nbt.getInteger("tierRequired");
	}
}
