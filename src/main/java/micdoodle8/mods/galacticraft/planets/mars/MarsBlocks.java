/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockStairsGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.blocks.*;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockEgg;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockMachine;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockMars;
import net.minecraft.block.Block;

public class MarsBlocks implements IPlanetsBlocks {
	public static final MarsBlocks INSTANCE = new MarsBlocks();

	public static Block marsBlock;
	public static Block blockSludge;
	public static Block vine;
	public static Block rock;
	public static Block treasureChestTier2;
	public static Block machine;
	public static Block machineT2;
	public static Block creeperEgg;
	public static Block marsCobblestoneStairs;
	public static Block marsBricksStairs;
	public static Block bossSpawner;

	@Override
	public void initBlocks() {
		marsBlock = new BlockBasicMars("mars").setHardness(2.2F);
		vine = new BlockCavernousVine("cavern_vines").setHardness(0.1F);
		rock = new BlockSlimelingEgg("slimeling_egg").setHardness(0.75F);
		treasureChestTier2 = new BlockTier2TreasureChest("treasure_t2");
		machine = new BlockMachineMars("mars_machine").setHardness(1.8F);
		machineT2 = new BlockMachineMarsT2("mars_machine_t2").setHardness(1.8F);
		creeperEgg = new BlockCreeperEgg("creeper_egg").setHardness(-1.0F);
		bossSpawner = new BlockBossSpawnerMars("boss_spawner_mars");
		marsCobblestoneStairs = new BlockStairsGC("mars_stairs_cobblestone", marsBlock.getDefaultState().withProperty(BlockBasicMars.BASIC_TYPE, BlockBasicMars.EnumBlockBasic.COBBLESTONE)).setHardness(1.5F);
		marsBricksStairs = new BlockStairsGC("mars_stairs_brick", marsBlock.getDefaultState().withProperty(BlockBasicMars.BASIC_TYPE, BlockBasicMars.EnumBlockBasic.DUNGEON_BRICK)).setHardness(4.0F);

		GCBlocks.hiddenBlocks.add(bossSpawner);
	}

	@Override
	public void setHarvestLevels() {
		setHarvestLevel(marsBlock, "pickaxe", 1, 0); // Copper ore
		setHarvestLevel(marsBlock, "pickaxe", 1, 1); // Tin ore
		setHarvestLevel(marsBlock, "pickaxe", 3, 2); // Desh ore
		setHarvestLevel(marsBlock, "pickaxe", 1, 3); // Iron ore
		setHarvestLevel(marsBlock, "pickaxe", 0, 4); // Cobblestone
		setHarvestLevel(marsBlock, "pickaxe", 3, 7); // Dungeon brick
		setHarvestLevel(marsBlock, "pickaxe", 0, 8); // Decoration
		// block
		setHarvestLevel(marsBlock, "pickaxe", 1, 9); // Stone
		setHarvestLevel(marsBlock, "shovel", 0, 5); // Top dirt
		setHarvestLevel(marsBlock, "shovel", 0, 6); // Dirt
		setHarvestLevel(rock, "pickaxe", 3);
		//        setHarvestLevel(marsCobblestoneStairs, "pickaxe", 0);
		//        setHarvestLevel(marsBricksStairs, "pickaxe", 3);
	}

	@Override
	public void registerBlocks() {
		registerBlock(treasureChestTier2, ItemBlockDesc.class);
		registerBlock(marsBlock, ItemBlockMars.class);
		registerBlock(vine, ItemBlockDesc.class);
		registerBlock(rock, ItemBlockEgg.class);
		registerBlock(creeperEgg, ItemBlockDesc.class);
		registerBlock(machine, ItemBlockMachine.class);
		registerBlock(machineT2, ItemBlockMachine.class);
		registerBlock(bossSpawner, ItemBlockGC.class);
		registerBlock(marsCobblestoneStairs, ItemBlockGC.class);
		registerBlock(marsBricksStairs, ItemBlockGC.class);
	}

	@Override
	public void oreDictRegistration() {
		registerOre("oreCopper", marsBlock, 0);
		registerOre("oreTin", marsBlock, 1);
		registerOre("oreIron", marsBlock, 3);
		registerOre("oreDesh", marsBlock, 2);
		registerOre("blockDesh", marsBlock, 8);
	}
}
