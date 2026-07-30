/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import com.google.gson.JsonObject;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.util.JsonUtils;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IConditionFactory;
import net.minecraftforge.common.crafting.JsonContext;

import java.util.function.BooleanSupplier;

@SuppressWarnings("unused")
public class ConditionEnabled implements IConditionFactory {
    @Override
    public BooleanSupplier parse(JsonContext context, JsonObject json) {
        if (JsonUtils.hasField(json, "data")) {
            String data = JsonUtils.getString(json, "data");
            switch (data) {
                case "can_default" -> {
                    return () -> !ConfigManagerCore.compatibility.alternateCanisterRecipe;
                }
                case "can_alt" -> {
                    return () -> ConfigManagerCore.compatibility.alternateCanisterRecipe;
                }
                case "aa_loaded" -> {
                    return () -> !CompatibilityManager.modAALoaded;
                }
            }
            Galacticraft.LOGGER.error("Unrecognised condition data: {}", data);
        }

        throw new IllegalStateException("Galacticraft recipe JSON condition error in recipe for " + CraftingHelper.getItemStack(json, context));
    }
}
