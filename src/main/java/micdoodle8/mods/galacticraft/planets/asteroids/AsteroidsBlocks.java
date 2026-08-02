/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids;

import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.*;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockWalkway;
import net.minecraft.block.Block;

public class AsteroidsBlocks implements IPlanetsBlocks {
    public static final AsteroidsBlocks INSTANCE = new AsteroidsBlocks();

    public static Block blockWalkway;
    public static Block blockBasic;
    public static Block beamReflector;
    public static Block beamReceiver;
    public static Block shortRangeTelepad;
    public static Block fakeTelepad;
    public static Block blockDenseIce;
    public static Block blockMinerBase;
    public static Block minerBaseFull;
    public static Block spaceWart;

    @Override
    public void initBlocks() {
        blockWalkway = new BlockWalkway("walkway");
        blockBasic = new BlockBasicAsteroids("asteroids_block");
        beamReflector = new BlockBeamReflector("beam_reflector");
        beamReceiver = new BlockBeamReceiver("beam_receiver");
        shortRangeTelepad = new BlockShortRangeTelepad("telepad_short");
        fakeTelepad = new BlockTelepadFake("telepad_fake");
        blockDenseIce = new BlockIceAsteroids("dense_ice");
        blockMinerBase = new BlockMinerBase("miner_base");
        minerBaseFull = new BlockMinerBaseFull("miner_base_full");
        spaceWart = new BlockSpaceWart("spacewart");
    }

    @Override
    public void registerBlocks() {
        registerBlock(blockBasic, ItemBlockAsteroids.class);
        registerBlock(blockWalkway, ItemBlockWalkway.class);
        registerBlock(beamReflector, ItemBlockDesc.class);
        registerBlock(beamReceiver, ItemBlockDesc.class);
        registerBlock(shortRangeTelepad, ItemBlockShortRangeTelepad.class);
        registerBlock(fakeTelepad, null);
        registerBlock(blockDenseIce, ItemBlockGC.class);
        registerBlock(blockMinerBase, ItemBlockDesc.class);
        registerBlock(minerBaseFull, null);
        registerBlock(spaceWart, null);
    }

    @Override
    public void setHarvestLevels() {
        setHarvestLevel(blockBasic, "pickaxe", 0, 0); // Rock
        setHarvestLevel(blockBasic, "pickaxe", 0, 1); // Rock
        setHarvestLevel(blockBasic, "pickaxe", 0, 2); // Rock
        setHarvestLevel(blockBasic, "pickaxe", 2, 3); // Aluminium
        setHarvestLevel(blockBasic, "pickaxe", 3, 4); // Ilmenite
        setHarvestLevel(blockBasic, "pickaxe", 2, 5); // Iron
    }

    @Override
    public void oreDictRegistration() {
        registerOre("oreAluminum", blockBasic, 3);
        registerOre("oreAluminium", blockBasic, 3);
        registerOre("oreNaturalAluminum", blockBasic, 3);
        registerOre("oreIlmenite", blockBasic, 4);
        registerOre("oreIron", blockBasic, 5);
        registerOre("blockTitanium", blockBasic, 6);
    }
}