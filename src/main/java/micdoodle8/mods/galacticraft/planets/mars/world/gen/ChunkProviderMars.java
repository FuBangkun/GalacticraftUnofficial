/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import com.google.common.collect.Lists;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeAdaptive;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.ChunkProviderSpace;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenBaseMeta;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.List;

public class ChunkProviderMars extends ChunkProviderSpace {
    private final BiomeDecoratorMars marsBiomeDecorator = new BiomeDecoratorMars();
    private final MapGenCaveMars cavernGenerator = new MapGenCaveMars();

    public ChunkProviderMars(World par1World, long seed, boolean mapFeaturesEnabled) {
        super(par1World, seed);
    }

    @Override
    protected BiomeDecoratorSpace getBiomeGenerator() {
        return this.marsBiomeDecorator;
    }

    @Override
    protected Biome[] getBiomesForGeneration() {
        return new Biome[]{BiomeAdaptive.biomeDefault};
    }

    @Override
    protected int getSeaLevel() {
        return 93;
    }

    @Override
    protected List<MapGenBaseMeta> getWorldGenerators() {
        List<MapGenBaseMeta> generators = Lists.newArrayList();
        generators.add(this.cavernGenerator);
        return generators;
    }

    @Override
    protected IBlockState getGrassBlock() {
        return BiomeMars.BLOCK_TOP;
    }

    @Override
    protected IBlockState getDirtBlock() {
        return BiomeMars.BLOCK_FILL;
    }

    @Override
    protected IBlockState getStoneBlock() {
        return BiomeMars.BLOCK_LOWER;
    }

    @Override
    public double getHeightModifier() {
        return 12;
    }

    @Override
    public double getSmallFeatureHeightModifier() {
        return 26;
    }

    @Override
    public double getMountainHeightModifier() {
        return 95;
    }

    @Override
    public double getValleyHeightModifier() {
        return 50;
    }

    @Override
    public int getCraterProbability() {
        return 2000;
    }

    @Override
    public void onChunkProvide(int cX, int cZ, ChunkPrimer primer) {
    }

    @Override
    public void onPopulate(int cX, int cZ) {
    }

    @Override
    public void recreateStructures(@Nonnull Chunk chunk, int x, int z) {
    }
}
