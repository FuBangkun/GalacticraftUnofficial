/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.*;
import micdoodle8.mods.galacticraft.core.items.ItemBlockNamed;
import net.minecraft.block.Block;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.OreDictionary;

public class VenusBlocks implements IPlanetsBlocks {
    public static final VenusBlocks INSTANCE = new VenusBlocks();

    public static Block venusBlock;
    public static Block spout;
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
        geothermalGenerator = new BlockGeothermalGenerator("geothermal_generator");
        crashedProbe = new BlockCrashedProbe("crashed_probe");
        scorchedRock = new BlockScorchedRock("venus_rock_scorched");
        solarArrayModule = new BlockSolarArrayModule("solar_array_module");
        solarArrayController = new BlockSolarArrayController("solar_array_controller");
        laserTurret = new BlockLaserTurret("laser_turret");

        if (VenusFluids.sulphuricAcid.getBlock() == null) {
            sulphuricAcid = new BlockSulphuricAcid("sulphuric_acid");
            ((BlockSulphuricAcid) sulphuricAcid).setQuantaPerBlock(5);
        } else {
            sulphuricAcid = VenusFluids.sulphuricAcid.getBlock();
        }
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
        registerBlock(venusBlock, ItemBlockNamed.class);
        registerBlock(spout, ItemBlockGC.class);
        registerBlock(geothermalGenerator, ItemBlockDesc.class);
        registerBlock(crashedProbe, ItemBlockDesc.class);
        registerBlock(scorchedRock, ItemBlockGC.class);
        registerBlock(solarArrayModule, ItemBlockDesc.class);
        registerBlock(solarArrayController, ItemBlockDesc.class);
        registerBlock(laserTurret, ItemBlockDesc.class);
        registerBlock(sulphuricAcid, ItemBlockDesc.class);
        VenusFluids.sulphuricAcid.setBlock(sulphuricAcid);
        FluidRegistry.addBucketForFluid(VenusFluids.sulphuricAcid);
    }

    @Override
    public void oreDictRegistration() {
        OreDictionary.registerOre("oreCopper", BlockBasicVenus.EnumBlockBasicVenus.ORE_COPPER_VENUS.getItemStack());
        OreDictionary.registerOre("oreTin", BlockBasicVenus.EnumBlockBasicVenus.ORE_TIN_VENUS.getItemStack());
        OreDictionary.registerOre("oreAluminum", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM_VENUS.getItemStack());
        OreDictionary.registerOre("oreAluminium", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM_VENUS.getItemStack());
        OreDictionary.registerOre("oreNaturalAluminum", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM_VENUS.getItemStack());
        OreDictionary.registerOre("oreQuartz", BlockBasicVenus.EnumBlockBasicVenus.ORE_QUARTZ_VENUS.getItemStack());
        OreDictionary.registerOre("oreLead", BlockBasicVenus.EnumBlockBasicVenus.ORE_GALENA_VENUS.getItemStack());
        OreDictionary.registerOre("oreSilicon", BlockBasicVenus.EnumBlockBasicVenus.ORE_SILICON_VENUS.getItemStack());
        OreDictionary.registerOre("oreSolar", BlockBasicVenus.EnumBlockBasicVenus.ORE_SOLAR_VENUS.getItemStack());

        OreDictionary.registerOre("blockLead", BlockBasicVenus.EnumBlockBasicVenus.LEAD_BLOCK.getItemStack());
    }
}