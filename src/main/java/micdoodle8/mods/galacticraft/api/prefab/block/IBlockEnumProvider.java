/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.block;

import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;

/**
 * Interface for blocks that expose an enum lookup by metadata.
 * Used by {@link micdoodle8.mods.galacticraft.core.items.ItemBlockNamed} to
 * resolve enum names for item tooltips.
 */
public interface IBlockEnumProvider {

    /**
     * Look up the enum constant by metadata value.
     *
     * @param meta the metadata value
     * @return the matching enum constant, or the first one if not found
     */
    IBlockEnum byMetadata(int meta);
}
