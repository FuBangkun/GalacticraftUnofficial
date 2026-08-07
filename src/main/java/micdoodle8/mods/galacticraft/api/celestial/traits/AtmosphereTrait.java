package micdoodle8.mods.galacticraft.api.celestial.traits;

import lombok.Getter;
import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AtmosphereTrait implements ITrait {
    @Getter
    private final List<EnumAtmosphericGas> composition = new ArrayList<>();
    private Boolean breathable;
    private boolean hasPrecipitation;
    @Getter
    private boolean corrosive;
    @Getter
    private float thermalLevel;
    @Getter
    private float windLevel;
    @Getter
    private float density;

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

    public Boolean getBreathableOverride() {
        return this.breathable;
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

    public AtmosphereTrait addGas(EnumAtmosphericGas gas) {
        this.composition.add(gas);
        return this;
    }

    public AtmosphereTrait addGases(EnumAtmosphericGas... gases) {
        this.composition.addAll(Arrays.asList(gases));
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
