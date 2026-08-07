/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.schematic;

import micdoodle8.mods.galacticraft.api.recipe.SchematicPageBase;
import micdoodle8.mods.galacticraft.core.client.gui.GuiIdsCore;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiSchematicTier1Rocket;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematicTier1Rocket;
import micdoodle8.mods.galacticraft.planets.moon.ConfigManagerMoon;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class SchematicRocketT1 extends SchematicPageBase {

    public SchematicRocketT1() {
        super(ConfigManagerMoon.schematic.idSchematicRocketT1,
            GuiIdsCore.NASA_WORKBENCH_ROCKET,
            null); // null is OK, used only as a flag by SchematicRegistry
    }

    @SideOnly(Side.CLIENT)
    @Override
    public GuiScreen getResultScreen(EntityPlayer player, BlockPos pos) {
        return new GuiSchematicTier1Rocket(player.inventory, pos);
    }

    @Override
    public Container getResultContainer(EntityPlayer player, BlockPos pos) {
        return new ContainerSchematicTier1Rocket(player.inventory, pos);
    }
}
