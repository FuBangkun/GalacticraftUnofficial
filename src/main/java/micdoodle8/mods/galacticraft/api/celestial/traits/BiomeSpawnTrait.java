package micdoodle8.mods.galacticraft.api.celestial.traits;

import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.api.celestial.ITrait;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeAdaptive;
import micdoodle8.mods.galacticraft.api.world.BiomeGenBaseGC;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome.SpawnListEntry;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Getter
public class BiomeSpawnTrait implements ITrait {
    private LinkedList<Biome> biomesToGenerate = new LinkedList<>();
    private BiomeGenBaseGC[] biomesToAdapt;
    private LinkedList<SpawnListEntry> mobInfo = new LinkedList<>();
    @Setter
    private boolean singleBiome;
    private Biome singleBiomeInfo;

    public BiomeSpawnTrait() {
    }

    public BiomeSpawnTrait setBiomeInfo(Biome... biomes) {
        LinkedList<Biome> biomeInfo = new LinkedList<>();
        this.biomesToGenerate = new LinkedList<>();
        LinkedList<BiomeGenBaseGC> adaptiveBiomes = new LinkedList<>();
        int index = 0;
        for (Biome b : biomes) {
            biomeInfo.add(b);
            if (b instanceof BiomeGenBaseGC && ((BiomeGenBaseGC) b).isAdaptiveBiome) {
                this.biomesToGenerate.add(BiomeAdaptive.register(index++, (BiomeGenBaseGC) b));
                adaptiveBiomes.add((BiomeGenBaseGC) b);
            } else {
                this.biomesToGenerate.add(b);
            }
        }
        this.biomesToAdapt = adaptiveBiomes.toArray(new BiomeGenBaseGC[0]);
        if (biomes.length == 1) {
            this.singleBiome = true;
            this.singleBiomeInfo = biomes[0];
        }
        return this;
    }

    public List<Biome> getBiomes() {
        List<Biome> result = new ArrayList<>();
        for (Biome b : this.biomesToGenerate) {
            if (b instanceof BiomeAdaptive) {
                continue;
            }
            result.add(b);
        }
        return result;
    }

    public void setBiomes(Biome[] biomes) {
        if (biomes == null || biomes.length == 0) {
            this.biomesToGenerate = new LinkedList<>();
            this.biomesToAdapt = new BiomeGenBaseGC[0];
            return;
        }
        setBiomeInfo(biomes);
    }

    public BiomeSpawnTrait addMobInfo(SpawnListEntry entry) {
        if (this.mobInfo == null) {
            this.mobInfo = new LinkedList<>();
        }
        this.mobInfo.add(entry);
        return this;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        NBTTagList mobList = new NBTTagList();
        for (SpawnListEntry entry : this.mobInfo) {
            NBTTagCompound entryNbt = new NBTTagCompound();
            entryNbt.setString("entityClass", entry.entityClass.getName());
            entryNbt.setInteger("weight", entry.itemWeight);
            entryNbt.setInteger("minGroupCount", entry.minGroupCount);
            entryNbt.setInteger("maxGroupCount", entry.maxGroupCount);
            mobList.appendTag(entryNbt);
        }
        nbt.setTag("mobInfo", mobList);
        NBTTagList biomeList = new NBTTagList();
        for (Biome b : getBiomes()) {
            biomeList.appendTag(new NBTTagString(Biome.REGISTRY.getNameForObject(b).toString()));
        }
        nbt.setTag("biomes", biomeList);
        return nbt;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void deserializeNBT(NBTTagCompound nbt) {
        this.mobInfo.clear();
        NBTTagList mobList = nbt.getTagList("mobInfo", 10);
        for (int i = 0; i < mobList.tagCount(); i++) {
            NBTTagCompound entryNbt = mobList.getCompoundTagAt(i);
            try {
                Class<? extends net.minecraft.entity.EntityLiving> entityClass =
                        (Class<? extends net.minecraft.entity.EntityLiving>) Class.forName(entryNbt.getString("entityClass"));
                int weight = entryNbt.getInteger("weight");
                int min = entryNbt.getInteger("minGroupCount");
                int max = entryNbt.getInteger("maxGroupCount");
                this.mobInfo.add(new SpawnListEntry(entityClass, weight, min, max));
            } catch (Exception ignored) {
            }
        }
    }
}
