/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.client.gui.container.*;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiCelestialSelection;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiJoinSpaceRace;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiNewSpaceRace;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiPreLaunchChecklist;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.inventory.*;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.tile.*;
import micdoodle8.mods.galacticraft.core.util.GCBlockPosHelper;
import micdoodle8.mods.galacticraft.core.util.GCItemHelper;
import micdoodle8.mods.galacticraft.core.util.GCServerUtil;
import micdoodle8.mods.galacticraft.core.util.GCNetworkUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtilMisc;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        EntityPlayerMP playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerBase == null) {
            player.sendMessage(new TextComponentString("Galacticraft player instance null server-side. This is a bug."));
            return null;
        }

        GCPlayerStats stats = GCPlayerStats.get(playerBase);

        if (ID == GuiIdsCore.ROCKET_INVENTORY && player.getRidingEntity() instanceof EntityTieredRocket) {
            return new ContainerRocketInventory(player.inventory, (EntityTieredRocket) player.getRidingEntity(), ((EntityTieredRocket) player.getRidingEntity()).getType(), player);
        } else if (ID == GuiIdsCore.EXTENDED_INVENTORY) {
            return new ContainerExtendedInventory(player, stats.getExtendedInventory());
        }

        BlockPos pos = new BlockPos(x, y, z);
        TileEntity tile = world.getTileEntity(pos);

        if (tile != null) {
            switch (tile) {
                case TileEntityCrafting tileEntityCrafting -> {
                    return new ContainerCrafting(player.inventory, tileEntityCrafting);
                }
                case TileEntityRefinery tileEntityRefinery -> {
                    return new ContainerRefinery(player.inventory, tileEntityRefinery, player);
                }
                case TileEntityOxygenCollector tileEntityOxygenCollector -> {
                    return new ContainerOxygenCollector(player.inventory, tileEntityOxygenCollector);
                }
                case TileEntityOxygenDistributor tileEntityOxygenDistributor -> {
                    return new ContainerOxygenDistributor(player.inventory, tileEntityOxygenDistributor);
                }
                case TileEntityFuelLoader tileEntityFuelLoader -> {
                    return new ContainerFuelLoader(player.inventory, tileEntityFuelLoader);
                }
                case TileEntityOxygenSealer tileEntityOxygenSealer -> {
                    return new ContainerOxygenSealer(player.inventory, tileEntityOxygenSealer);
                }
                case TileEntityCargoLoader tileEntityCargoLoader -> {
                    return new ContainerCargoLoader(player.inventory, tileEntityCargoLoader);
                }
                case TileEntityCargoUnloader tileEntityCargoUnloader -> {
                    return new ContainerCargoLoader(player.inventory, tileEntityCargoUnloader);
                }
                case TileEntityParaChest tileEntityParaChest -> {
                    return new ContainerParaChest(player.inventory, tileEntityParaChest, player);
                }
                case TileEntitySolar tileEntitySolar -> {
                    return new ContainerSolar(player.inventory, tileEntitySolar);
                }
                case TileEntityEnergyStorageModule tileEntityEnergyStorageModule -> {
                    return new ContainerEnergyStorageModule(player.inventory, tileEntityEnergyStorageModule);
                }
                case TileEntityCoalGenerator tileEntityCoalGenerator -> {
                    return new ContainerCoalGenerator(player.inventory, tileEntityCoalGenerator);
                }
                case TileEntityElectricFurnace tileEntityElectricFurnace -> {
                    return new ContainerElectricFurnace(player.inventory, tileEntityElectricFurnace);
                }
                case TileEntityIngotCompressor tileEntityIngotCompressor -> {
                    return new ContainerIngotCompressor(player.inventory, tileEntityIngotCompressor);
                }
                case TileEntityElectricIngotCompressor tileEntityElectricIngotCompressor -> {
                    return new ContainerElectricIngotCompressor(player.inventory, tileEntityElectricIngotCompressor);
                }
                case TileEntityCircuitFabricator tileEntityCircuitFabricator -> {
                    return new ContainerCircuitFabricator(player.inventory, tileEntityCircuitFabricator);
                }
                case TileEntityOxygenStorageModule tileEntityOxygenStorageModule -> {
                    return new ContainerOxygenStorageModule(player.inventory, tileEntityOxygenStorageModule);
                }
                case TileEntityOxygenCompressor tileEntityOxygenCompressor -> {
                    return new ContainerOxygenCompressor(player.inventory, tileEntityOxygenCompressor, player);
                }
                case TileEntityOxygenDecompressor tileEntityOxygenDecompressor -> {
                    return new ContainerOxygenDecompressor(player.inventory, tileEntityOxygenDecompressor, player);
                }
                case TileEntityDeconstructor tileEntityDeconstructor -> {
                    return new ContainerDeconstructor(player.inventory, tileEntityDeconstructor);
                }
                case TileEntityPainter tileEntityPainter -> {
                    return new ContainerPainter(player.inventory, tileEntityPainter);
                }
                default -> {
                }
            }
        }

        for (ISchematicPage page : stats.getUnlockedSchematics()) {
            if (ID == page.getGuiID()) {
                return page.getResultContainer(playerBase, new BlockPos(x, y, z));
            }
        }

        // Delegate to the planets module for planets-specific GUIs
        return GalacticraftPlanets.getProxy().getServerGuiElement(ID, player, world, x, y, z);
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (GCServerUtil.getEffectiveSide() == Side.CLIENT) {
            return this.getClientGuiElement(ID, player, world, new BlockPos(x, y, z));
        }

        return null;
    }

    @SideOnly(Side.CLIENT)
    private Object getClientGuiElement(int ID, EntityPlayer player, World world, BlockPos position) {
        EntityPlayerSP playerClient = PlayerUtil.getPlayerBaseClientFromPlayer(player, false);

        if (ID == GuiIdsCore.GALAXY_MAP) {
            return new GuiCelestialSelection(true, null, true);
        } else if (ID == GuiIdsCore.ROCKET_INVENTORY && player.getRidingEntity() instanceof EntityTieredRocket) {
            return new GuiRocketInventory(player.inventory, (EntityTieredRocket) player.getRidingEntity(), ((EntityTieredRocket) player.getRidingEntity()).getType());
        } else if (ID == GuiIdsCore.EXTENDED_INVENTORY) {
            return new GuiExtendedInventory(player, ClientProxyCore.dummyInventory);
        } else if (ID == GuiIdsCore.SPACE_RACE_START) {
            return new GuiNewSpaceRace(player);
        } else if (ID == GuiIdsCore.SPACE_RACE_JOIN) {
            return new GuiJoinSpaceRace(playerClient);
        } else if (ID == GuiIdsCore.PRE_LAUNCH_CHECKLIST) {
            ItemStack checkList = GCItemHelper.getMatchingItemEitherHand(playerClient, GCItems.prelaunchChecklist);
            return new GuiPreLaunchChecklist(WorldUtilMisc.getAllChecklistKeys(),
                    checkList != null && checkList.hasTagCompound() ? (NBTTagCompound) checkList.getTagCompound().getTag("checklistData") : null);
        }

        TileEntity tile = world.getTileEntity(position);

        if (tile != null) {
            switch (tile) {
                case TileEntityCrafting tileEntityCrafting -> {
                    return new GuiCrafting(player.inventory, tileEntityCrafting);
                }
                case TileEntityRefinery tileEntityRefinery -> {
                    return new GuiRefinery(player.inventory, (TileEntityRefinery) world.getTileEntity(position));
                }
                case TileEntityOxygenCollector tileEntityOxygenCollector -> {
                    return new GuiOxygenCollector(player.inventory, tileEntityOxygenCollector);
                }
                case TileEntityOxygenDistributor tileEntityOxygenDistributor -> {
                    return new GuiOxygenDistributor(player.inventory, tileEntityOxygenDistributor);
                }
                case TileEntityFuelLoader tileEntityFuelLoader -> {
                    return new GuiFuelLoader(player.inventory, tileEntityFuelLoader);
                }
                case TileEntityOxygenSealer tileEntityOxygenSealer -> {
                    return new GuiOxygenSealer(player.inventory, tileEntityOxygenSealer);
                }
                case TileEntityCargoLoader tileEntityCargoLoader -> {
                    return new GuiCargoLoader(player.inventory, tileEntityCargoLoader);
                }
                case TileEntityCargoUnloader tileEntityCargoUnloader -> {
                    return new GuiCargoUnloader(player.inventory, tileEntityCargoUnloader);
                }
                case TileEntityParaChest tileEntityParaChest -> {
                    return new GuiParaChest(player.inventory, tileEntityParaChest);
                }
                case TileEntitySolar tileEntitySolar -> {
                    return new GuiSolar(player.inventory, tileEntitySolar);
                }
                case TileEntityAirLockController tileEntityAirLockController -> {
                    return new GuiAirLockController(tileEntityAirLockController);
                }
                case TileEntityEnergyStorageModule tileEntityEnergyStorageModule -> {
                    return new GuiEnergyStorageModule(player.inventory, tileEntityEnergyStorageModule);
                }
                case TileEntityCoalGenerator tileEntityCoalGenerator -> {
                    return new GuiCoalGenerator(player.inventory, tileEntityCoalGenerator);
                }
                case TileEntityElectricFurnace tileEntityElectricFurnace -> {
                    return new GuiElectricFurnace(player.inventory, tileEntityElectricFurnace);
                }
                case TileEntityIngotCompressor tileEntityIngotCompressor -> {
                    return new GuiIngotCompressor(player.inventory, tileEntityIngotCompressor);
                }
                case TileEntityElectricIngotCompressor tileEntityElectricIngotCompressor -> {
                    return new GuiElectricIngotCompressor(player.inventory, tileEntityElectricIngotCompressor);
                }
                case TileEntityCircuitFabricator tileEntityCircuitFabricator -> {
                    return new GuiCircuitFabricator(player.inventory, tileEntityCircuitFabricator);
                }
                case TileEntityOxygenStorageModule tileEntityOxygenStorageModule -> {
                    return new GuiOxygenStorageModule(player.inventory, tileEntityOxygenStorageModule);
                }
                case TileEntityOxygenCompressor tileEntityOxygenCompressor -> {
                    return new GuiOxygenCompressor(player.inventory, tileEntityOxygenCompressor);
                }
                case TileEntityOxygenDecompressor tileEntityOxygenDecompressor -> {
                    return new GuiOxygenDecompressor(player.inventory, tileEntityOxygenDecompressor);
                }
                case TileEntityDeconstructor tileEntityDeconstructor -> {
                    return new GuiDeconstructor(player.inventory, tileEntityDeconstructor);
                }
                case TileEntityPainter tileEntityPainter -> {
                    return new GuiPainter(player.inventory, tileEntityPainter);
                }
                default -> {
                }
            }
        }

        if (playerClient != null) {
            GCPlayerStatsClient stats = GCPlayerStatsClient.get(playerClient);

            for (ISchematicPage page : stats.getUnlockedSchematics()) {
                if (ID == page.getGuiID()) {
                    GuiScreen screen = page.getResultScreen(playerClient, position);

                    if (screen instanceof ISchematicResultPage) {
                        ((ISchematicResultPage) screen).setPageIndex(page.getPageID());
                    }

                    return screen;
                }
            }
        }

        // Delegate to the planets module for planets-specific GUIs
        return GalacticraftPlanets.getProxy().getClientGuiElement(ID, player, world, position.getX(), position.getY(), position.getZ());
    }
}
