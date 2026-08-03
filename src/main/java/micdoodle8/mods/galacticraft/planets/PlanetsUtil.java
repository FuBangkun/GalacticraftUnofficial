package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.GCEntityRegistry;
import micdoodle8.mods.galacticraft.core.util.GCItemRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

public final class PlanetsUtil {
    private PlanetsUtil() {
    }

    public static void registerBlock(Block block, Class<? extends ItemBlock> itemClass) {
        GCBlocks.register(Reference.MOD_ID, block, itemClass);
    }

    public static void registerItem(Item item) {
        var translationKey = item.getTranslationKey();
        var name = translationKey.startsWith("item.") ? translationKey.substring(5) : translationKey;

        GCItemRegistry.registerGalacticraftItem(name, item);
        Galacticraft.itemListTrue.add(item);
        item.setRegistryName(name);
        GalacticraftPlanets.getProxy().postRegisterItem(item);
    }
}