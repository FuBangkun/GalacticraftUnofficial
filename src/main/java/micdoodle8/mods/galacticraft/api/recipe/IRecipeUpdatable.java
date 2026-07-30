/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;

import java.util.List;

public interface IRecipeUpdatable extends IRecipe {
    /**
     * Replace all inputs which match ItemStack ingredient with a List<ItemStack>
     * (probably representing OreDict output).
     *
     * @param ingredient  the current simple ItemStack ingredient
     * @param replacement the List<ItemStack> to replace it with
     */
    void replaceInput(ItemStack ingredient, List<ItemStack> replacement);

    /**
     * Replace all inputs which are lists containing ItemStack ingredient with
     * simple ItemStack of ingredient.
     */
    void replaceInput(ItemStack ingredient);
}
