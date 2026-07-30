/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import micdoodle8.mods.galacticraft.api.world.BiomeData;
import micdoodle8.mods.galacticraft.api.world.BiomeGenBaseGC;
import micdoodle8.mods.galacticraft.planets.mars.MarsBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

public class BiomeMars extends BiomeGenBaseGC {
    public static final Biome marsFlat = new BiomeGenFlatMars(BiomeData.builder().biomeName("Mars Flat").baseHeight(2.5F).heightVariation(0.4F).build());

    public static final IBlockState BLOCK_TOP = MarsBlocks.marsBlock.getStateFromMeta(5);
    public static final IBlockState BLOCK_FILL = MarsBlocks.marsBlock.getStateFromMeta(6);
    public static final IBlockState BLOCK_LOWER = MarsBlocks.marsBlock.getStateFromMeta(8);

    BiomeMars(BiomeData properties) {
        super(properties, true);
    }

    @Override
    public float getSpawningChance() {
        return 0.01F;
    }

    @Override
    public void genTerrainBlocks(World worldIn, Random rand, ChunkPrimer chunkPrimerIn, int x, int z, double noiseVal) {
        this.fillerBlock = BLOCK_LOWER;
        this.topBlock = BLOCK_TOP;
        super.genTerrainBlocks(worldIn, rand, chunkPrimerIn, x, z, noiseVal);
    }
}
