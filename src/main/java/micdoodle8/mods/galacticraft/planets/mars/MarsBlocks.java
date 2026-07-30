/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.core.blocks.BlockStairsGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockBasicMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMarsT2;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockMachine;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockMars;
import net.minecraft.block.Block;

public class MarsBlocks implements IPlanetsBlocks {
    public static final MarsBlocks INSTANCE = new MarsBlocks();

    public static Block marsBlock;
    public static Block machine;
    public static Block machineT2;
    public static Block marsCobblestoneStairs;

    @Override
    public void initBlocks() {
        marsBlock = new BlockBasicMars("mars").setHardness(2.2F);
        machine = new BlockMachineMars("mars_machine").setHardness(1.8F);
        machineT2 = new BlockMachineMarsT2("mars_machine_t2").setHardness(1.8F);
        marsCobblestoneStairs = new BlockStairsGC("mars_stairs_cobblestone", marsBlock.getDefaultState().withProperty(BlockBasicMars.BASIC_TYPE, BlockBasicMars.EnumBlockBasic.COBBLESTONE)).setHardness(1.5F);
    }

    @Override
    public void setHarvestLevels() {
        setHarvestLevel(marsBlock, "pickaxe", 1, 0); // Copper ore
        setHarvestLevel(marsBlock, "pickaxe", 1, 1); // Tin ore
        setHarvestLevel(marsBlock, "pickaxe", 3, 2); // Desh ore
        setHarvestLevel(marsBlock, "pickaxe", 1, 3); // Iron ore
        setHarvestLevel(marsBlock, "pickaxe", 0, 4); // Cobblestone
        setHarvestLevel(marsBlock, "pickaxe", 0, 7); // Decoration
        setHarvestLevel(marsBlock, "pickaxe", 1, 8); // Stone
        setHarvestLevel(marsBlock, "shovel", 0, 5);  // Top dirt
        setHarvestLevel(marsBlock, "shovel", 0, 6);  // Dirt
    }

    @Override
    public void registerBlocks() {
        registerBlock(marsBlock, ItemBlockMars.class);
        registerBlock(machine, ItemBlockMachine.class);
        registerBlock(machineT2, ItemBlockMachine.class);
        registerBlock(marsCobblestoneStairs, ItemBlockGC.class);
    }

    @Override
    public void oreDictRegistration() {
        registerOre("oreCopper", marsBlock, 0);
        registerOre("oreTin", marsBlock, 1);
        registerOre("oreIron", marsBlock, 3);
        registerOre("oreDesh", marsBlock, 2);
        registerOre("blockDesh", marsBlock, 7);
    }
}