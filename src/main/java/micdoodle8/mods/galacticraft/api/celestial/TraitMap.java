package micdoodle8.mods.galacticraft.api.celestial;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.HashMap;
import java.util.Map;

public class TraitMap {
    private final Map<Class<? extends ITrait>, ITrait> traits = new HashMap<>();

    public <T extends ITrait> void addTrait(T trait) {
        this.traits.put(trait.getClass(), trait);
    }

    @SuppressWarnings("unchecked")
    public <T extends ITrait> T getTrait(Class<T> type) {
        return (T) this.traits.get(type);
    }

    public boolean hasTrait(Class<? extends ITrait> type) {
        return this.traits.containsKey(type);
    }

    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        for (Map.Entry<Class<? extends ITrait>, ITrait> entry : this.traits.entrySet()) {
            NBTTagCompound traitNbt = new NBTTagCompound();
            traitNbt.setString("type", entry.getKey().getName());
            traitNbt.setTag("data", entry.getValue().serializeNBT());
            list.appendTag(traitNbt);
        }
        nbt.setTag("traits", list);
        return nbt;
    }

    public void deserializeNBT(NBTTagCompound nbt) {
        this.traits.clear();
        NBTTagList list = nbt.getTagList("traits", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound traitNbt = list.getCompoundTagAt(i);
            String typeName = traitNbt.getString("type");
            try {
                Class<?> clazz = Class.forName(typeName);
                if (ITrait.class.isAssignableFrom(clazz)) {
                    @SuppressWarnings("unchecked")
                    Class<? extends ITrait> traitClass = (Class<? extends ITrait>) clazz;
                    ITrait trait = traitClass.getDeclaredConstructor().newInstance();
                    trait.deserializeNBT(traitNbt.getCompoundTag("data"));
                    this.traits.put(traitClass, trait);
                }
            } catch (Exception ignored) {
            }
        }
    }
}
