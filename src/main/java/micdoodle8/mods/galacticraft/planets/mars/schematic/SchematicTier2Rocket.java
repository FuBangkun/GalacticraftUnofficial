/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.schematic;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.recipe.SchematicPageBase;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiSchematicTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerSchematicTier2Rocket;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class SchematicTier2Rocket extends SchematicPageBase {

    public SchematicTier2Rocket() {
        super(ConfigManagerMars.schematic.idSchematicRocketT2,
            PlanetsGuiIds.NASA_WORKBENCH_TIER_2_ROCKET + Reference.MOD_ID.hashCode(),
            new ItemStack(GCItems.schematic, 1, 1));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public GuiScreen getResultScreen(EntityPlayer player, BlockPos pos) {
        return new GuiSchematicTier2Rocket(player.inventory, pos);
    }

    @Override
    public Container getResultContainer(EntityPlayer player, BlockPos pos) {
        return new ContainerSchematicTier2Rocket(player.inventory, pos);
    }
}
