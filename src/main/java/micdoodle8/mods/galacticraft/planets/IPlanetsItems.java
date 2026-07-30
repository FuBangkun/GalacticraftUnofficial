package micdoodle8.mods.galacticraft.planets;

import net.minecraft.item.Item;

public interface IPlanetsItems {
    void initItems();

    void registerItems();

    default void registerHarvestLevels() {}

    default void oreDictRegistrations() {}

    default void registerItem(Item item) {
        PlanetsUtil.registerItem(item);
    }
}