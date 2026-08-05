/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;

public class ItemBlockWallGC extends ItemBlock implements GCRarity {

    public ItemBlockWallGC(Block block) {
        super(block);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int meta) {
        return meta;
    }

    @Override
    public String getTranslationKey(ItemStack itemstack) {
        return super.getTranslationKey() + "." + IItemEnum.byMetadata(EnumWallType.class, itemstack.getItemDamage()).getName();
    }

    public enum EnumWallType implements IItemEnum {

        TIN_1 {
            @Override
            public String getName() {
                return "tin";
            }
        },
        TIN_2 {
            @Override
            public String getName() {
                return "tin";
            }
        },
        MOON,
        MARS
    }
}
