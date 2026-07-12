/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.planets.IPlanetsItems;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBatteryAtomic;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemThermalPaddingTier2;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemVolcanicPickaxe;
import net.minecraft.item.Item;
import net.minecraftforge.common.util.EnumHelper;

public class VenusItems implements IPlanetsItems {
	public static final VenusItems INSTANCE = new VenusItems();

	public static Item thermalPaddingTier2;
	public static Item basicItem;
	public static Item volcanicPickaxe;
	public static Item bucketSulphuricAcid;
	public static Item atomicBattery;

	public static Item.ToolMaterial TOOL_VOLCANIC = EnumHelper.addToolMaterial("volcanic", 3, 1561, 32.0F, 1.5F, 10);

	@Override
	public void initItems() {
		thermalPaddingTier2 = new ItemThermalPaddingTier2("thermal_padding_t2");
		basicItem = new ItemBasicVenus("basic_item_venus");
		volcanicPickaxe = new ItemVolcanicPickaxe("volcanic_pickaxe");
		atomicBattery = new ItemBatteryAtomic("atomic_battery");
	}

	@Override
	public void registerItems() {
		registerItem(thermalPaddingTier2);
		registerItem(basicItem);
		registerItem(volcanicPickaxe);
		registerItem(atomicBattery);
	}

	@Override
	public void registerHarvestLevels() {

	}

	@Override
	public void oreDictRegistrations() {

	}
}
