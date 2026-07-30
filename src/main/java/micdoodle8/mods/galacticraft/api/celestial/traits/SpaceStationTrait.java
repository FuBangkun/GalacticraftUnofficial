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
