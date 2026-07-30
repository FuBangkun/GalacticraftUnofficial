/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.client;

import jakarta.annotation.Nonnull;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.ItemStack;

public interface IItemMeshDefinitionCustom extends ItemMeshDefinition {
    static ItemMeshDefinition create(IItemMeshDefinitionCustom lambda) {
        return lambda;
    }

    ModelResourceLocation getLocation(ItemStack stack);

    @Override
    @Nonnull
    default ModelResourceLocation getModelLocation(@Nonnull ItemStack stack) {
        return getLocation(stack);
    }
}
