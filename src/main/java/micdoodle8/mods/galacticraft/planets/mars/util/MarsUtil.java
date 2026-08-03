/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.util;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.inventory.ContainerRocketInventory;
import micdoodle8.mods.galacticraft.core.recipe.NasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerLaunchControllerAdvanced;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars.EnumSimplePacketMars;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import java.util.HashMap;

public class MarsUtil {

    public static void addRocketBenchT2Recipe(ItemStack result, HashMap<Integer, ItemStack> input) {
        GalacticraftRegistry.addT2RocketRecipe(new NasaWorkbenchRecipe(result, input));
    }

    public static void adCargoRocketRecipe(ItemStack result, HashMap<Integer, ItemStack> input) {
        GalacticraftRegistry.addCargoRocketRecipe(new NasaWorkbenchRecipe(result, input));
    }

    public static void openCargoRocketInventory(EntityPlayerMP player, EntityCargoRocket rocket) {
        player.getNextWindowId();
        player.closeContainer();
        int windowId = player.currentWindowId;
        Galacticraft.packetPipeline.sendTo(new PacketSimpleMars(EnumSimplePacketMars.C_OPEN_CUSTOM_GUI, GCDimensionUtil.getDimensionID(player.world), new Object[]
                {windowId, 1, rocket.getEntityId()}), player);
        player.openContainer = new ContainerRocketInventory(player.inventory, rocket, rocket.rocketType, player);
        player.openContainer.windowId = windowId;
        player.openContainer.addListener(player);
    }

    public static void openAdvancedLaunchController(EntityPlayerMP player, TileEntityLaunchController launchController) {
        player.getNextWindowId();
        player.closeContainer();
        int windowId = player.currentWindowId;
        Galacticraft.packetPipeline.sendTo(new PacketSimpleMars(EnumSimplePacketMars.C_OPEN_CUSTOM_GUI_TILE, GCDimensionUtil.getDimensionID(player.world), new Object[]
                {windowId, 0, launchController.getPos()}), player);
        player.openContainer = new ContainerLaunchControllerAdvanced(player.inventory, launchController, player);
        player.openContainer.windowId = windowId;
        player.openContainer.addListener(player);
    }
}
