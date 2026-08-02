/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.core.items.ItemBucketGC;
import micdoodle8.mods.galacticraft.planets.IPlanetsItems;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBatteryAtomic;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemThermalPaddingTier2;
import net.minecraft.item.Item;

public class VenusItems implements IPlanetsItems {
    public static final VenusItems INSTANCE = new VenusItems();

    public static Item thermalPaddingTier2;
    public static Item basicItem;
    public static Item bucketSulphuricAcid;
    public static Item atomicBattery;

    @Override
    public void initItems() {
        thermalPaddingTier2 = new ItemThermalPaddingTier2("thermal_padding_t2");
        basicItem = new ItemBasicVenus("basic_item_venus");
        atomicBattery = new ItemBatteryAtomic("atomic_battery");
        bucketSulphuricAcid = new ItemBucketGC(VenusBlocks.sulphuricAcid, VenusFluids.sulphuricAcid).setTranslationKey("bucket_sulphuric_acid");
    }

    @Override
    public void registerItems() {
        registerItem(thermalPaddingTier2);
        registerItem(basicItem);
        registerItem(atomicBattery);
        registerItem(bucketSulphuricAcid);
        EventHandlerGC.bucketList.put(VenusBlocks.sulphuricAcid, bucketSulphuricAcid);
    }
}