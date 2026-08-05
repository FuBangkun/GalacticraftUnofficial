/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class ItemBlockCargoLoader extends ItemBlockDesc implements GCRarity {
    public ItemBlockCargoLoader(Block block) {
        super(block);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public String getTranslationKey(ItemStack par1ItemStack) {
        if (par1ItemStack.getItemDamage() < 4) {
            return "tile.cargo_loader";
        } else {
            return "tile.cargo_unloader";
        }
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }
}
