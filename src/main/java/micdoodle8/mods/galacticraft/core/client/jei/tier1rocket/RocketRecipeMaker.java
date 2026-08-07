/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.tier1rocket;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.INasaWorkbenchRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;

public class RocketRecipeMaker {

    public static List<INasaWorkbenchRecipe> getRecipesList() {
        return dedupByChests(GalacticraftRegistry.getRocketT1Recipes());
    }

    /**
     * Deduplicates NASA workbench recipes by chest count, keeping only the
     * first recipe for each unique count. Shared by Tier 2/T3/Cargo rocket makers.
     */
    public static List<INasaWorkbenchRecipe> dedupByChests(Collection<INasaWorkbenchRecipe> recipes) {
        List<INasaWorkbenchRecipe> result = new ArrayList<>();
        int chestCount = -1;
        for (INasaWorkbenchRecipe recipe : recipes) {
            int chests = countChests(recipe);
            if (chests == chestCount) {
                continue;
            }
            chestCount = chests;
            result.add(recipe);
        }
        return result;
    }

    public static int countChests(INasaWorkbenchRecipe recipe) {
        int count = 0;
        NonNullList<ItemStack> woodChests = OreDictionary.getOres("chestWood");
        for (ItemStack woodChest : woodChests) {
            for (Entry<Integer, ItemStack> e : recipe.getRecipeInput().entrySet()) {
                if (ItemStack.areItemsEqual(woodChest, e.getValue())) {
                    count++;
                }
            }
        }
        return count;
    }
}
