/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.api.prefab.block.IBlockEnumProvider;
import net.minecraft.item.ItemStack;

/**
 * Generic ItemBlock with description tooltip for blocks that expose {@link IBlockEnumProvider}.
 * Extends {@link ItemBlockDesc} to reuse its tooltip logic.
 */
public class ItemBlockNamedDesc extends ItemBlockDesc {
    public ItemBlockNamedDesc(net.minecraft.block.Block block) {
        super(block);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int meta) {
        return meta;
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        if (block instanceof IBlockEnumProvider provider) {
            return block.getTranslationKey() + "." + provider.byMetadata(stack.getItemDamage()).getName();
        }
        return super.getTranslationKey(stack);
    }
}
