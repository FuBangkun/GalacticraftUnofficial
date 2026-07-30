package micdoodle8.mods.galacticraft.api.celestial;

import net.minecraft.nbt.NBTTagCompound;

public interface ITrait {
    NBTTagCompound serializeNBT();

    void deserializeNBT(NBTTagCompound nbt);
}
