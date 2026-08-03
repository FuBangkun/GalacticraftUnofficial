/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial.traits;

import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.api.celestial.ITrait;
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
    private LinkedList<SpawnListEntry> mobInfo = new LinkedList<>();
    @Setter
    private boolean singleBiome;
    private Biome singleBiomeInfo;

    public BiomeSpawnTrait() {
    }

    public BiomeSpawnTrait setBiomeInfo(Biome... biomes) {
        this.biomesToGenerate = new LinkedList<>();
        for (Biome b : biomes) {
            this.biomesToGenerate.add(b);
        }
        if (biomes.length == 1) {
            this.singleBiome = true;
            this.singleBiomeInfo = biomes[0];
        }
        return this;
    }

    public List<Biome> getBiomes() {
        return new ArrayList<>(this.biomesToGenerate);
    }

    public void setBiomes(Biome[] biomes) {
        if (biomes == null || biomes.length == 0) {
            this.biomesToGenerate = new LinkedList<>();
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
        for (Biome b : this.biomesToGenerate) {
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
