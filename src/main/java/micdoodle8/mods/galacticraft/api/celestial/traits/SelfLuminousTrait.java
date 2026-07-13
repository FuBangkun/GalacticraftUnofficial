package micdoodle8.mods.galacticraft.api.celestial.traits;

import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import net.minecraft.nbt.NBTTagCompound;

public class SelfLuminousTrait implements ITrait {
    private float luminosity = 1.0F;
    private float coronaSize = 1.5F;
    private int colorHex = 0xFFFFFF;
    private boolean coronaEnabled = true;

    public SelfLuminousTrait() {}

    public SelfLuminousTrait(float luminosity, float coronaSize, int colorHex) {
        this.luminosity = luminosity;
        this.coronaSize = coronaSize;
        this.colorHex = colorHex;
    }

    public float getLuminosity() { return luminosity; }
    public SelfLuminousTrait setLuminosity(float luminosity) { this.luminosity = luminosity; return this; }

    public float getCoronaSize() { return coronaSize; }
    public SelfLuminousTrait setCoronaSize(float coronaSize) { this.coronaSize = coronaSize; return this; }

    public int getColorHex() { return colorHex; }
    public SelfLuminousTrait setColorHex(int colorHex) { this.colorHex = colorHex; return this; }

    public boolean isCoronaEnabled() { return coronaEnabled; }
    public SelfLuminousTrait setCoronaEnabled(boolean coronaEnabled) { this.coronaEnabled = coronaEnabled; return this; }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setFloat("luminosity", luminosity);
        nbt.setFloat("coronaSize", coronaSize);
        nbt.setInteger("colorHex", colorHex);
        nbt.setBoolean("coronaEnabled", coronaEnabled);
        return nbt;
    }

    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        this.luminosity = nbt.getFloat("luminosity");
        this.coronaSize = nbt.getFloat("coronaSize");
        this.colorHex = nbt.getInteger("colorHex");
        this.coronaEnabled = nbt.getBoolean("coronaEnabled");
    }
}
