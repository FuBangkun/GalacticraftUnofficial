/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockLaser;
import micdoodle8.mods.galacticraft.planets.venus.blocks.*;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBlockBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBlockTorchWeb;
import net.minecraft.block.Block;
import net.minecraftforge.oredict.OreDictionary;

public class VenusBlocks implements IPlanetsBlocks {
	public static final VenusBlocks INSTANCE = new VenusBlocks();

	public static Block venusBlock;
	public static Block spout;
	public static Block bossSpawner;
	public static Block treasureChestTier3;
	public static Block torchWeb;
	public static Block sulphuricAcid;
	public static Block geothermalGenerator;
	public static Block crashedProbe;
	public static Block scorchedRock;
	public static Block solarArrayModule;
	public static Block solarArrayController;
	public static Block laserTurret;

	@Override
	public void initBlocks() {
		venusBlock = new BlockBasicVenus("venus");
		spout = new BlockSpout("spout");
		bossSpawner = new BlockBossSpawnerVenus("boss_spawner_venus");
		treasureChestTier3 = new BlockTier3TreasureChest("treasure_t3");
		torchWeb = new BlockTorchWeb("web_torch");
		geothermalGenerator = new BlockGeothermalGenerator("geothermal_generator");
		crashedProbe = new BlockCrashedProbe("crashed_probe");
		scorchedRock = new BlockScorchedRock("venus_rock_scorched");
		solarArrayModule = new BlockSolarArrayModule("solar_array_module");
		solarArrayController = new BlockSolarArrayController("solar_array_controller");
		laserTurret = new BlockLaserTurret("laser_turret");

		GCBlocks.hiddenBlocks.add(bossSpawner);
	}

	@Override
	public void setHarvestLevels() {
		setHarvestLevel(venusBlock, "pickaxe", 1, 0);
		setHarvestLevel(venusBlock, "pickaxe", 1, 1);
		setHarvestLevel(venusBlock, "pickaxe", 1, 2);
		setHarvestLevel(venusBlock, "pickaxe", 1, 3);
		setHarvestLevel(spout, "pickaxe", 1);
	}

	@Override
	public void registerBlocks() {
		registerBlock(venusBlock, ItemBlockBasicVenus.class);
		registerBlock(spout, ItemBlockGC.class);
		registerBlock(bossSpawner, ItemBlockGC.class);
		registerBlock(treasureChestTier3, ItemBlockDesc.class);
		registerBlock(torchWeb, ItemBlockTorchWeb.class);
		registerBlock(geothermalGenerator, ItemBlockDesc.class);
		registerBlock(crashedProbe, ItemBlockDesc.class);
		registerBlock(scorchedRock, ItemBlockGC.class);
		registerBlock(solarArrayModule, ItemBlockDesc.class);
		registerBlock(solarArrayController, ItemBlockDesc.class);
		registerBlock(laserTurret, ItemBlockLaser.class);
	}

	@Override
	public void oreDictRegistration() {
		OreDictionary.registerOre("oreCopper", BlockBasicVenus.EnumBlockBasicVenus.ORE_COPPER.getItemStack());
		OreDictionary.registerOre("oreTin", BlockBasicVenus.EnumBlockBasicVenus.ORE_TIN.getItemStack());
		OreDictionary.registerOre("oreAluminum", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM.getItemStack());
		OreDictionary.registerOre("oreAluminium", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM.getItemStack());
		OreDictionary.registerOre("oreNaturalAluminum", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM.getItemStack());
		OreDictionary.registerOre("oreQuartz", BlockBasicVenus.EnumBlockBasicVenus.ORE_QUARTZ.getItemStack());
		OreDictionary.registerOre("oreLead", BlockBasicVenus.EnumBlockBasicVenus.ORE_GALENA.getItemStack());
		OreDictionary.registerOre("oreSilicon", BlockBasicVenus.EnumBlockBasicVenus.ORE_SILICON.getItemStack());
		OreDictionary.registerOre("oreSolar", BlockBasicVenus.EnumBlockBasicVenus.ORE_SOLAR_DUST.getItemStack());

		OreDictionary.registerOre("blockLead", BlockBasicVenus.EnumBlockBasicVenus.LEAD_BLOCK.getItemStack());
	}
}
