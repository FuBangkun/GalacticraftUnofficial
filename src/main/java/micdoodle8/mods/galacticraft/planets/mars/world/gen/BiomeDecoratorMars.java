/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.MarsBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecoratorMars extends BiomeDecoratorSpace {
    private final WorldGenerator dirtGen;
    private final WorldGenerator deshGen;
    private final WorldGenerator tinGen;
    private final WorldGenerator copperGen;
    private final WorldGenerator ironGen;
    private final WorldGenerator iceGen;
    private World currentWorld;

    public BiomeDecoratorMars() {
        this.copperGen = new WorldGenMinableMeta(MarsBlocks.marsBlock, 4, 0, true, MarsBlocks.marsBlock, 8);
        this.tinGen = new WorldGenMinableMeta(MarsBlocks.marsBlock, 4, 1, true, MarsBlocks.marsBlock, 8);
        this.deshGen = new WorldGenMinableMeta(MarsBlocks.marsBlock, 6, 2, true, MarsBlocks.marsBlock, 8);
        this.ironGen = new WorldGenMinableMeta(MarsBlocks.marsBlock, 8, 3, true, MarsBlocks.marsBlock, 8);
        this.dirtGen = new WorldGenMinableMeta(MarsBlocks.marsBlock, 32, 6, true, MarsBlocks.marsBlock, 8);
        this.iceGen = new WorldGenMinableMeta(Blocks.ICE, 18, 0, true, MarsBlocks.marsBlock, 6);
    }

    @Override
    protected void decorate() {
        this.generateOre(4, this.iceGen, 60, 120);
        this.generateOre(20, this.dirtGen, 0, 200);
        if (!ConfigManagerMars.worldgen.disableDeshGenMars) {
            this.generateOre(15, this.deshGen, 20, 64);
        }
        if (!ConfigManagerMars.worldgen.disableCopperGenMars) {
            this.generateOre(26, this.copperGen, 0, 60);
        }
        if (!ConfigManagerMars.worldgen.disableTinGenMars) {
            this.generateOre(23, this.tinGen, 0, 60);
        }
        if (!ConfigManagerMars.worldgen.disableIronGenMars) {
            this.generateOre(20, this.ironGen, 0, 64);
        }
    }

    @Override
    protected World getCurrentWorld() {
        return this.currentWorld;
    }

    @Override
    protected void setCurrentWorld(World world) {
        this.currentWorld = world;
    }
}
