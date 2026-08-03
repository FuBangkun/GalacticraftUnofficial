package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.Galacticraft;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Item / block registry helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 */
public class GCItemRegistry {

    public static void registerGalacticraftItem(String key, Item item) {
        registerGalacticraftItem(key, new ItemStack(item));
    }

    public static void registerGalacticraftItem(String key, Item item, int metadata) {
        registerGalacticraftItem(key, new ItemStack(item, 1, metadata));
    }

    public static void registerGalacticraftItem(String key, ItemStack stack) {
        Galacticraft.itemList.add(stack);
    }

    public static void registerGalacticraftBlock(String key, Block block) {
        Galacticraft.blocksList.add(block);
    }
}
