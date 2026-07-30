/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.world.gen;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import micdoodle8.mods.galacticraft.planets.moon.ConfigManagerMoon;
import micdoodle8.mods.galacticraft.planets.moon.MoonBlocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeDecorator;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.MinecraftForge;

import java.util.Random;

public class BiomeDecoratorMoon extends BiomeDecorator {
    private final WorldGenerator dirtGen;
    private final WorldGenerator copperGen;
    private final WorldGenerator tinGen;
    private World world;
    private Random randomGenerator;

    public BiomeDecoratorMoon() {
        this.copperGen = new WorldGenMinableMeta(MoonBlocks.blockMoon, 4, 0, true, MoonBlocks.blockMoon, 3);
        this.tinGen = new WorldGenMinableMeta(MoonBlocks.blockMoon, 4, 1, true, MoonBlocks.blockMoon, 3);
        this.dirtGen = new WorldGenMinableMeta(MoonBlocks.blockMoon, 32, 2, true, MoonBlocks.blockMoon, 3);
    }

    @Override
    public void decorate(@Nonnull World worldIn, @Nonnull Random random, @Nonnull Biome p_180292_3_, @Nonnull BlockPos pos) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating!!");
        } else {
            this.world = worldIn;
            this.randomGenerator = random;
            this.chunkPos = pos;
            this.generateMoon();
            this.world = null;
            this.randomGenerator = null;
        }
    }

    private void genStandardOre(int amountPerChunk, WorldGenerator worldGenerator, int minY, int maxY) {
        for (int var5 = 0; var5 < amountPerChunk; ++var5) {
            BlockPos blockpos = this.chunkPos.add(this.randomGenerator.nextInt(16), this.randomGenerator.nextInt(maxY - minY) + minY, this.randomGenerator.nextInt(16));
            worldGenerator.generate(this.world, this.randomGenerator, blockpos);
        }
    }

    private void generateMoon() {
        MinecraftForge.EVENT_BUS.post(new GCCoreEventPopulate.Pre(this.world, this.randomGenerator, chunkPos));
        this.genStandardOre(20, this.dirtGen, 0, 200);
        if (!ConfigManagerMoon.worldgen.disableCopperMoon) {
            this.genStandardOre(26, this.copperGen, 0, 60);
        }
        if (!ConfigManagerMoon.worldgen.disableTinMoon) {
            this.genStandardOre(23, this.tinGen, 0, 60);
        }
        MinecraftForge.EVENT_BUS.post(new GCCoreEventPopulate.Post(this.world, this.randomGenerator, chunkPos));
    }
}
