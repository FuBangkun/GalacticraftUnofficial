/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.world.gen;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.world.BiomeGenBaseGC;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.layer.IntCache;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A Biome Provider for Galacticraft planets (and other bodies!) which only have
 * 1 biome
 * <p>
 * Makes use of Galacticraft's BiomeAdaptive so that only one Biome is
 * registered in Forge (this BiomeProvider in combination with BiomeAdaptive
 * makes sure the correct actual biome is seen)
 */
public class BiomeProviderDefault extends BiomeProviderSpace {
    private static final Biome[] biomeCache = new Biome[256];

    static {
        for (int i = 0; i < 16; ++i) {
            biomeCache[i] = BiomeAdaptive.biomeDefault;
        }
        System.arraycopy(biomeCache, 0, biomeCache, 16, 16);
        System.arraycopy(biomeCache, 0, biomeCache, 32, 32);
        System.arraycopy(biomeCache, 0, biomeCache, 64, 64);
        System.arraycopy(biomeCache, 0, biomeCache, 128, 128);
    }

    private final List<Biome> biomesToSpawnIn;
    private final BiomeGenBaseGC biomeTrue;
    private final CelestialNode body;

    public BiomeProviderDefault(CelestialNode theBody) {
        body = theBody;
        biomeTrue = BiomeAdaptive.getDefaultBiomeFor(body);
        this.biomesToSpawnIn = new ArrayList<>();
        this.biomesToSpawnIn.add(this.getBiome());
    }

    @Override
    public Biome getBiome() {
        if (body != null) {
            BiomeAdaptive.setBody(body);
        }
        return BiomeAdaptive.biomeDefault;
    }

    public Biome getBiomeTrue() {
        return biomeTrue;
    }

    @Override
    @Nonnull
    public List<Biome> getBiomesToSpawnIn() {
        return this.biomesToSpawnIn;
    }

    @Override
    @Nonnull
    public Biome getBiome(BlockPos pos, Biome defaultBiome) {
        return this.getBiome();
    }

    @Override
    @Nonnull
    public Biome[] getBiomesForGeneration(Biome[] arrayToReuse, int x, int z, int width, int length) {
        return this.getBiomes(arrayToReuse, x, z, width, length, true);
    }

    @Override
    @Nonnull
    public Biome[] getBiomes(Biome[] par1ArrayOfBiome, int par2, int par3, int par4, int par5) {
        return this.getBiomes(par1ArrayOfBiome, par2, par3, par4, par5, true);
    }

    @Override
    @Nonnull
    public Biome[] getBiomes(Biome[] listToReuse, int x, int z, int width, int length, boolean cacheFlag) {
        BiomeAdaptive.setBody(body);
        IntCache.resetIntCache();
        int size = width * length;

        if (listToReuse == null || listToReuse.length < size) {
            listToReuse = new Biome[size];
        }

        if (size <= 256) {
            System.arraycopy(biomeCache, 0, listToReuse, 0, size);
        } else {
            System.arraycopy(biomeCache, 0, listToReuse, 0, 256);
            for (int i = 256; i < size; i += i) {
                System.arraycopy(listToReuse, 0, listToReuse, i, Math.min((size - i), i));
            }
        }

        return listToReuse;
    }

    @Override
    public boolean areBiomesViable(int par1, int par2, int par3, List par4List) {
        return par4List.contains(this.getBiomeTrue());
    }

    @Override
    public BlockPos findBiomePosition(int par1, int par2, int par3, List par4List, Random par5Random) {
        final int var6 = par1 - par3 >> 2;
        final int var7 = par2 - par3 >> 2;
        return new BlockPos(var6 << 2, 0, var7 << 2);
    }

    @Override
    public void cleanupCache() {
    }
}
