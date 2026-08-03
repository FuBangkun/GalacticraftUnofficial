/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.ingotcompressor;

import jakarta.annotation.Nonnull;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import micdoodle8.mods.galacticraft.api.recipe.ShapedRecipesGC;
import micdoodle8.mods.galacticraft.core.client.jei.GalacticraftJEI;
import micdoodle8.mods.galacticraft.core.util.GCRenderUtil;
import micdoodle8.mods.galacticraft.core.util.GCOpenContainer;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import java.awt.*;
import java.util.Arrays;

public class IngotCompressorShapedRecipeWrapper implements IRecipeWrapper {

    @Nonnull
    private final ShapedRecipesGC recipe;

    public IngotCompressorShapedRecipeWrapper(@Nonnull ShapedRecipesGC recipe) {
        this.recipe = recipe;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInputs(ItemStack.class, Arrays.asList(recipe.recipeItems));
        ingredients.setOutput(ItemStack.class, recipe.getRecipeOutput());
    }

    @Override
    public void drawInfo(@Nonnull Minecraft mc, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
        if (GalacticraftJEI.hidden.contains(this)) {
            FontRenderer fontRendererObj = mc.fontRenderer;
            String experienceString = "Asteroids Challenge";
            GCRenderUtil.drawStringCentered(experienceString, 69, 8, Color.gray.getRGB(), fontRendererObj);
            experienceString = "game mode only!";
            GCRenderUtil.drawStringCentered(experienceString, 69, 20, Color.gray.getRGB(), fontRendererObj);
            return;
        }
        FurnaceRecipes furnaceRecipes = FurnaceRecipes.instance();
        float experience = 0;

        try {
            experience = furnaceRecipes.getSmeltingExperience(this.recipe.getRecipeOutput());
        } catch (Exception _) {
        }

        if (experience > 0) {
            String experienceString = GCText.translateWithFormat("gui.jei.category.smelting.experience", experience);
            FontRenderer fontRendererObj = mc.fontRenderer;
            int stringWidth = fontRendererObj.getStringWidth(experienceString);
            fontRendererObj.drawString(experienceString, recipeWidth + 6 - stringWidth, 8, Color.gray.getRGB());
        }
    }

    public boolean matches(ShapedRecipesGC test) {
        return this.recipe == test;
    }
}
