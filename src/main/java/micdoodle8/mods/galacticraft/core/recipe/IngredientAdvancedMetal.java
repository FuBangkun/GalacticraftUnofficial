/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import com.google.gson.JsonObject;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import micdoodle8.mods.galacticraft.planets.moon.MoonItems;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.JsonUtils;
import net.minecraftforge.common.crafting.IIngredientFactory;
import net.minecraftforge.common.crafting.JsonContext;

@SuppressWarnings("unused")
public class IngredientAdvancedMetal implements IIngredientFactory {
    @Nonnull
    @Override
    public Ingredient parse(JsonContext context, JsonObject json) {
        String metal = JsonUtils.getString(json, "metal");
        return switch (metal) {
            case "meteoric_iron_ingot" -> Ingredient.fromStacks(new ItemStack(MoonItems.itemBasicMoon, 1, 0));
            case "meteoric_iron_plate" -> Ingredient.fromStacks(new ItemStack(MoonItems.itemBasicMoon, 1, 1));
            case "desh_ingot" -> Ingredient.fromStacks(new ItemStack(MarsItems.marsItemBasic, 1, 2));
            case "desh_plate" -> Ingredient.fromStacks(new ItemStack(MarsItems.marsItemBasic, 1, 4));
            case "titanium_ingot" -> Ingredient.fromStacks(new ItemStack(AsteroidsItems.basicItem, 1, 0));
            case "titanium_plate" -> Ingredient.fromStacks(new ItemStack(AsteroidsItems.basicItem, 1, 6));
            case "lead_ingot" -> Ingredient.fromStacks(new ItemStack(VenusItems.basicItem, 1, 1));
            default -> Ingredient.fromItem(GCItems.infiniteBattery);
        };
    }
}
