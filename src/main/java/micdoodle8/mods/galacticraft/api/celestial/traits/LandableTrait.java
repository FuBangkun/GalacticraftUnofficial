package micdoodle8.mods.galacticraft.api.celestial.traits;

import lombok.Getter;
import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.WorldProvider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LandableTrait implements ITrait {
    @Getter
    private final List<String> checklistKeys = new ArrayList<>();
    @Getter
    private int dimensionId;
    @Getter
    private int dimensionIdStatic;
    @Getter
    private Class<? extends WorldProvider> providerClass;
    @Getter
    private int tierRequired;
    private boolean autoRegisterDimension = true;
    private boolean forceStaticLoad = true;
    @Getter
    private String dimensionSuffix;
    @Getter
    private boolean reachable;

    public LandableTrait() {
    }

    public LandableTrait(int dimensionId, Class<? extends WorldProvider> providerClass, int tierRequired) {
        this.dimensionId = dimensionId;
        this.providerClass = providerClass;
        this.tierRequired = tierRequired;
        this.reachable = providerClass != null;
    }

    public LandableTrait setDimensionIdStatic(int dimensionIdStatic) {
        this.dimensionIdStatic = dimensionIdStatic;
        return this;
    }

    public LandableTrait addChecklistKeys(String... keys) {
        this.checklistKeys.addAll(Arrays.asList(keys));
        return this;
    }

    public boolean shouldAutoRegisterDimension() {
        return autoRegisterDimension;
    }

    public LandableTrait setAutoRegisterDimension(boolean autoRegisterDimension) {
        this.autoRegisterDimension = autoRegisterDimension;
        if (!autoRegisterDimension && dimensionId < 0) {
            this.reachable = false;
        }
        return this;
    }

    public boolean shouldForceStaticLoad() {
        return forceStaticLoad;
    }

    public LandableTrait setForceStaticLoad(boolean forceStaticLoad) {
        this.forceStaticLoad = forceStaticLoad;
        return this;
    }

    public LandableTrait setDimensionSuffix(String dimensionSuffix) {
        this.dimensionSuffix = dimensionSuffix;
        return this;
    }

    public LandableTrait setReachable(boolean reachable) {
        this.reachable = reachable;
        return this;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("dimensionId", this.dimensionId);
        nbt.setInteger("dimensionIdStatic", this.dimensionIdStatic);
        nbt.setInteger("tierRequired", this.tierRequired);
        nbt.setBoolean("autoRegisterDimension", this.autoRegisterDimension);
        nbt.setBoolean("forceStaticLoad", this.forceStaticLoad);
        if (this.dimensionSuffix != null) {
            nbt.setString("dimensionSuffix", this.dimensionSuffix);
        }
        if (this.providerClass != null) {
            nbt.setString("providerClass", this.providerClass.getName());
        }
        NBTTagList list = new NBTTagList();
        for (String key : this.checklistKeys) {
            list.appendTag(new NBTTagString(key));
        }
        nbt.setTag("checklistKeys", list);
        return nbt;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void deserializeNBT(NBTTagCompound nbt) {
        this.dimensionId = nbt.getInteger("dimensionId");
        this.dimensionIdStatic = nbt.getInteger("dimensionIdStatic");
        this.tierRequired = nbt.getInteger("tierRequired");
        this.autoRegisterDimension = nbt.getBoolean("autoRegisterDimension");
        this.forceStaticLoad = nbt.getBoolean("forceStaticLoad");
        this.dimensionSuffix = nbt.hasKey("dimensionSuffix") ? nbt.getString("dimensionSuffix") : null;
        if (nbt.hasKey("providerClass")) {
            try {
                this.providerClass = (Class<? extends WorldProvider>) Class.forName(nbt.getString("providerClass"));
            } catch (ClassNotFoundException ignored) {
            }
        }
        this.checklistKeys.clear();
        NBTTagList list = nbt.getTagList("checklistKeys", 8);
        for (int i = 0; i < list.tagCount(); i++) {
            this.checklistKeys.add(list.getStringTagAt(i));
        }
    }
}
