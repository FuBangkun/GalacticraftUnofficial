/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import jakarta.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public record StackSorted(Item item, int meta) {
    public StackSorted(Block block, int meta) {
        this(Item.getItemFromBlock(block), meta);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof StackSorted(Item item1, int meta1))) {
            return false;
        }
        if (obj == this) {
            return true;
        }

        return new EqualsBuilder().append(item, item1).append(meta, meta1).isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(item).append(meta).toHashCode();
    }

    @Nonnull
    @Override
    public String toString() {
        return "Item:(" + item + "),Meta:(" + meta + ")";
    }
}
