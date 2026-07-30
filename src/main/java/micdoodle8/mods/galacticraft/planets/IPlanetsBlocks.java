package micdoodle8.mods.galacticraft.planets;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public interface IPlanetsBlocks {
    void initBlocks();

    void registerBlocks();

    default void setHarvestLevels() {}

    default void oreDictRegistration() {}

    default void setHarvestLevel(Block block, String toolClass, int level, int meta) {
        block.setHarvestLevel(toolClass, level, block.getStateFromMeta(meta));
    }

    default void setHarvestLevel(Block block, String toolClass, int level) {
        block.setHarvestLevel(toolClass, level);
    }

    default void registerBlock(Block block, Class<? extends ItemBlock> itemClass) {
        PlanetsUtil.registerBlock(block, itemClass);
    }

    default void registerOre(String name, Block ore, int meta) {
        OreDictionary.registerOre(name, new ItemStack(ore, 1, meta));
    }
}