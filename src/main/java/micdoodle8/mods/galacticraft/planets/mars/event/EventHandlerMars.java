/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.event;

import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.api.tile.ILandingPadAttachable;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderPlayerGC;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC.OrientCameraEvent;
import micdoodle8.mods.galacticraft.core.event.EventLandingPadRemoval;
import micdoodle8.mods.galacticraft.core.event.EventWakePlayer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.core.util.WorldUtilMisc;
import micdoodle8.mods.galacticraft.mixin.early.EntityPlayerAccessor;
import micdoodle8.mods.galacticraft.planets.mars.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars.EnumMachineType;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

public class EventHandlerMars {
    @SubscribeEvent
    public void onPlayerWakeUp(EventWakePlayer event) {
        EntityPlayer player = event.getEntityPlayer();
        BlockPos c = player.bedLocation;
        IBlockState state = player.getEntityWorld().getBlockState(c);
        Block blockID = state.getBlock();

        if (blockID == MarsBlocks.machine && state.getValue(BlockMachineMars.TYPE) == EnumMachineType.CRYOGENIC_CHAMBER) {
            if (!event.immediately && event.updateWorld && event.setSpawn) {
                event.result = EntityPlayer.SleepResult.NOT_POSSIBLE_HERE;
            } else if (!event.immediately && !event.updateWorld && event.setSpawn) {
                if (!player.world.isRemote) {
                    player.heal(5.0F);
                    GCPlayerStats.get(player).setCryogenicChamberCooldown(6000);

                    WorldServer ws = (WorldServer) player.world;
                    ws.updateAllPlayersSleepingFlag();
                    if (ws.areAllPlayersAsleep() && ws.getGameRules().getBoolean("doDaylightCycle")) {
                        WorldUtilMisc.setNextMorning(ws);
                    }
                }
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onPlayerRotate(RenderPlayerGC.RotatePlayerEvent event) {
        BlockPos blockPos = event.getEntityPlayer().bedLocation;
        if (blockPos != null) {
            IBlockState state = event.getEntityPlayer().world.getBlockState(blockPos);
            if (state.getBlock() == GCBlocks.fakeBlock && state.getValue(BlockMulti.MULTI_TYPE) == BlockMulti.EnumBlockMultiType.CRYO_CHAMBER) {
                TileEntity tile = event.getEntityPlayer().world.getTileEntity(blockPos);
                if (tile instanceof TileEntityMulti) {
                    state = event.getEntityPlayer().world.getBlockState(((TileEntityMulti) tile).mainBlockPosition);
                }
            }

            if (state.getBlock() == MarsBlocks.machine && state.getValue(BlockMachineMars.TYPE) == BlockMachineMars.EnumMachineType.CRYOGENIC_CHAMBER) {
                event.shouldRotate = true;
                event.vanillaOverride = true;
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void orientCamera(OrientCameraEvent event) {
        EntityPlayer entity = Minecraft.getMinecraft().player;

        if (entity != null) {
            int x = MathHelper.floor(entity.posX);
            int y = MathHelper.floor(entity.posY);
            int z = MathHelper.floor(entity.posZ);
            TileEntity tile = Minecraft.getMinecraft().world.getTileEntity(new BlockPos(x, y - 1, z));

            if (tile instanceof TileEntityMulti) {
                tile = ((TileEntityMulti) tile).getMainBlockTile();
            }

            if (tile instanceof TileEntityCryogenicChamber) {
                GL11.glRotatef(180, 0.0F, 1.0F, 0.0F);

                switch (tile.getBlockMetadata() & 3) {
                    case 0:
                        GL11.glTranslatef(-0.4F, -0.5F, 4.1F);
                        break;
                    case 1, 2:
                        GL11.glTranslatef(0, -0.5F, 4.1F);
                        break;
                    case 3:
                        GL11.glTranslatef(0.0F, -0.5F, 4.1F);
                        break;
                }

                GL11.glRotatef(-180, 0.0F, 1.0F, 0.0F);

                GL11.glRotatef(((EntityPlayerAccessor) FMLClientHandler.instance().getClientPlayerEntity()).getSleepTimer() - 50, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.3F, 0.0F);
            }
        }
    }

    @SubscribeEvent
    public void onLandingPadRemoved(EventLandingPadRemoval event) {
        TileEntity tile = event.world.getTileEntity(event.pos);

        if (tile instanceof IFuelDock dock) {

            for (ILandingPadAttachable connectedTile : dock.getConnectedTiles()) {
                if (connectedTile instanceof TileEntityLaunchController launchController) {
                    if (launchController.getEnergyStoredGC() > 0.0F && launchController.launchPadRemovalDisabled && !launchController.getDisabled(0)) {
                        event.allow = false;
                        return;
                    }
                    break;
                }
            }
        }
    }
}
