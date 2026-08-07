/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.jei.methanesynth;

import micdoodle8.mods.galacticraft.core.client.jei.refinery.RefineryRecipeWrapper;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MethaneSynthRecipeMaker {

    public static List<RefineryRecipeWrapper> getRecipesList() {
        List<RefineryRecipeWrapper> recipes = new ArrayList<>();

        recipes.add(new RefineryRecipeWrapper(new ItemStack(AsteroidsItems.atmosphericValve), new ItemStack(AsteroidsItems.methaneCanister, 1, 1)));
        recipes.add(new RefineryRecipeWrapper(new ItemStack(MarsItems.carbonFragments, 25, 0), new ItemStack(AsteroidsItems.methaneCanister, 1, 1)));

        return recipes;
    }
}
