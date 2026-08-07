/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.recipe;

import net.minecraft.item.ItemStack;

/**
 * Base class for schematic pages that eliminates boilerplate delegation.
 * Subclasses only need to provide page ID, GUI ID, required item, and
 * the screen/container factories.
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * public class SchematicRocketT1 extends SchematicPageBase {
 *     public SchematicRocketT1() {
 *         super(ConfigManagerMoon.schematic.idSchematicRocketT1,
 *               GuiIdsCore.NASA_WORKBENCH_ROCKET, null);
 *     }
 *     // ... getResultScreen / getResultContainer
 * }
 * }</pre>
 */
public abstract class SchematicPageBase extends SchematicPage {

    private final int pageID;
    private final int guiID;
    private final ItemStack requiredItem;

    /**
     * @param pageID       the unique page ID (configurable for addon compatibility)
     * @param guiID        the GUI ID for this schematic
     * @param requiredItem the item required to unlock this schematic (null for none)
     */
    protected SchematicPageBase(int pageID, int guiID, ItemStack requiredItem) {
        this.pageID = pageID;
        this.guiID = guiID;
        this.requiredItem = requiredItem;
    }

    @Override
    public int getPageID() {
        return pageID;
    }

    @Override
    public int getGuiID() {
        return guiID;
    }

    @Override
    public ItemStack getRequiredItem() {
        return requiredItem;
    }
}
