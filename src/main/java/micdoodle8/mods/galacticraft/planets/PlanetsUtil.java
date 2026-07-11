package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

public class PlanetsUtil {
	public static void registerBlock(Block block, Class<? extends ItemBlock> itemClass) {
		GCBlocks.register(Constants.MOD_ID_PLANETS, block, itemClass);
	}

	public static void registerItem(Item item) {
		String name = item.getTranslationKey().substring(5);
		GCCoreUtil.registerGalacticraftItem(name, item);
		GalacticraftCore.itemListTrue.add(item);
		item.setRegistryName(name);
		GalacticraftPlanets.proxy.postRegisterItem(item);
	}
}
