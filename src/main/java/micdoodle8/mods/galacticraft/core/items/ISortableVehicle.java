package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryVehicle;

public interface ISortableVehicle {
    EnumSortCategoryVehicle getCategory(int meta);
}