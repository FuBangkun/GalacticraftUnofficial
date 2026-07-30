/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import net.minecraft.item.Item;

/**
 * Used to register canisters with partially filled textures
 */
public record PartialCanister(Item item, String modID, String baseName, int textureCount) {
}
