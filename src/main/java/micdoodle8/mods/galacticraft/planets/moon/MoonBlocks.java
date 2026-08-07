package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.core.blocks.BlockStairsGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.moon.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.planets.moon.blocks.BlockFallenMeteor;
import micdoodle8.mods.galacticraft.core.items.ItemBlockNamedDesc;
import net.minecraft.block.Block;

public class MoonBlocks implements IPlanetsBlocks {
    public static final MoonBlocks INSTANCE = new MoonBlocks();

    public static Block blockMoon;
    public static Block moonStoneStairs;
    public static Block fallenMeteor;

    @Override
    public void initBlocks() {
        blockMoon = new BlockBasicMoon("basic_block_moon");
        moonStoneStairs = new BlockStairsGC("moon_stairs_stone", blockMoon.getDefaultState().withProperty(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_STONE)).setHardness(1.5F);
        fallenMeteor = new BlockFallenMeteor("fallen_meteor");
    }

    @Override
    public void registerBlocks() {
        registerBlock(blockMoon, ItemBlockNamedDesc.class);
        registerBlock(moonStoneStairs, ItemBlockGC.class);
        registerBlock(fallenMeteor, ItemBlockDesc.class);
    }

    @Override
    public void setHarvestLevels() {
        setHarvestLevel(blockMoon, "pickaxe", 1, 0); // Copper ore
        setHarvestLevel(blockMoon, "pickaxe", 1, 1); // Tin ore
        setHarvestLevel(blockMoon, "shovel", 0, 2);  // Moon dirt
        setHarvestLevel(blockMoon, "pickaxe", 0, 3); // Moon rock

        setHarvestLevel(moonStoneStairs, "pickaxe", 1, 0);

        setHarvestLevel(fallenMeteor, "pickaxe", 3, 0);
    }

    @Override
    public void oreDictRegistration() {
        registerOre("oreCopper", blockMoon, 0);
        registerOre("oreTin", blockMoon, 1);
        registerOre("turfMoon", blockMoon, BlockBasicMoon.EnumBlockBasicMoon.MOON_TURF.getMetadata());
    }
}