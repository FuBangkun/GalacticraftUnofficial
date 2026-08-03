/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.inventory.InventoryExtended;
import micdoodle8.mods.galacticraft.core.util.DimensionLookup;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

public class CommandGCInv extends CommandBase {
    protected static final Map<String, ItemStack[]> savedata = new HashMap<>();
    private static final Set<String> dontload = new HashSet<>();
    private static boolean firstuse = true;
    private static GCInvSaveData savefile;

    public static void doLoad(EntityPlayerMP thePlayer) {
        String theName = PlayerUtil.getName(thePlayer).toLowerCase();
        if (!CommandGCInv.dontload.contains(theName))
        // This is a simple flag: if the playername is in dontload then no
        // restore command has yet been run.
        // Dontload resets to nothing on server restart so that all will
        // auto-restore on a server restart.
        {
            ItemStack[] saveinv = CommandGCInv.savedata.get(theName);
            InventoryExtended gcInventory = GCPlayerStats.get(thePlayer).getExtendedInventory();
            for (int i = 0; i < gcInventory.getSizeInventory(); i++) {
                gcInventory.setInventorySlotContents(i, saveinv[i]);
            }
            CommandGCInv.savedata.remove(theName);
            CommandGCInv.writefile();
            Galacticraft.LOGGER.info("[GCInv] Restored GC inventory slots of {}", PlayerUtil.getName(thePlayer));

        } else {
            Galacticraft.LOGGER.warn("[GCInv] Player {} was spawned without restoring the GCInv save.  Run /gcinv restore playername to restore it.", PlayerUtil.getName(thePlayer));
        }
    }

    private static void writefile() {
        CommandGCInv.savefile.writeToNBT(new NBTTagCompound());
        CommandGCInv.savefile.markDirty();
    }

    private static void initialise() {
        World world0 = DimensionLookup.getWorldForDimensionServer(0);
        if (world0 == null) {
            return;
        }
        CommandGCInv.savefile = (GCInvSaveData) world0.loadData(GCInvSaveData.class, GCInvSaveData.SAVE_ID);
        if (CommandGCInv.savefile == null) {
            CommandGCInv.savefile = new GCInvSaveData();
            world0.setData(GCInvSaveData.SAVE_ID, CommandGCInv.savefile);
        }
    }

    public static ItemStack[] getSaveData(String p) {
        if (CommandGCInv.firstuse) {
            CommandGCInv.firstuse = false;
            CommandGCInv.initialise();
        }

        return CommandGCInv.savedata.get(p);
    }

    @Override
    public String getUsage(ICommandSender var1) {
        return "/" + this.getName() + " [save|restore|drop|clear] <playername>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getName() {
        return "gcinv";
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "save", "restore", "drop", "clear");
        }
        if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] par1ArrayOfStr, int par2) {
        return par2 == 1;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (CommandGCInv.firstuse) {
            CommandGCInv.firstuse = false;
            CommandGCInv.initialise();
        }

        if (args.length == 2) {
            try {
                EntityPlayerMP thePlayer = PlayerUtil.getPlayerBaseServerFromPlayerUsername(args[1], true);
                if (thePlayer != null && !thePlayer.isDead && thePlayer.world != null) {
                    GCPlayerStats stats = GCPlayerStats.get(thePlayer);

                    if ("drop".equalsIgnoreCase(args[0])) {
                        InventoryExtended gcInventory = stats.getExtendedInventory();
                        gcInventory.dropExtendedItems(thePlayer);
                    } else if ("save".equalsIgnoreCase(args[0])) {
                        InventoryExtended gcInventory = stats.getExtendedInventory();
                        ItemStack[] saveinv = new ItemStack[gcInventory.getSizeInventory()];
                        for (int i = 0; i < gcInventory.getSizeInventory(); i++) {
                            saveinv[i] = gcInventory.getStackInSlot(i);
                            gcInventory.setInventorySlotContents(i, ItemStack.EMPTY);
                        }

                        CommandGCInv.savedata.put(args[1].toLowerCase(), saveinv);
                        CommandGCInv.dontload.add(args[1].toLowerCase());
                        CommandGCInv.writefile();
                        Galacticraft.LOGGER.info("[GCInv] Saving and clearing GC inventory slots of {}", PlayerUtil.getName(thePlayer));
                    } else if ("restore".equalsIgnoreCase(args[0])) {
                        ItemStack[] saveinv = CommandGCInv.savedata.get(args[1].toLowerCase());
                        CommandGCInv.dontload.remove(args[1].toLowerCase());
                        if (saveinv == null) {
                            Galacticraft.LOGGER.warn("[GCInv] Tried to restore but player {} had no saved GC inventory items.", PlayerUtil.getName(thePlayer));
                            return;
                        }

                        CommandGCInv.doLoad(thePlayer);
                    } else if ("clear".equalsIgnoreCase(args[0])) {
                        InventoryExtended gcInventory = stats.getExtendedInventory();
                        for (int i = 0; i < gcInventory.getSizeInventory(); i++) {
                            gcInventory.setInventorySlotContents(i, ItemStack.EMPTY);
                        }
                    } else {
                        throw new WrongUsageException("Invalid GCInv command. Usage: " + this.getUsage(sender));
                    }
                } else {
                    // Special rule for 'restore' command if player not found -
                    // look to see if the player is offline (i.e. had a saved
                    // inventory already)
                    if ("restore".equalsIgnoreCase(args[0])) {
                        ItemStack[] saveinv = CommandGCInv.savedata.get(args[1].toLowerCase());
                        if (saveinv != null) {
                            Galacticraft.LOGGER.info("[GCInv] Restore command for offline player {}, setting to restore GCInv on next login.", args[1]);
                            CommandGCInv.dontload.remove(args[1].toLowerCase());
                            // Now it can autoload on next player logon
                            return;
                        }
                    }

                    // No player found, and not a 'restore' command
                    if ("clear".equalsIgnoreCase(args[0]) || "save".equalsIgnoreCase(args[0]) || "drop".equalsIgnoreCase(args[0])) {
                        Galacticraft.LOGGER.warn("GCInv command: player {} not found.", args[1]);
                    } else {
                        throw new WrongUsageException("Invalid GCInv command. Usage: " + this.getUsage(sender));
                    }
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
        } else {
            throw new WrongUsageException("Not enough command arguments! Usage: " + this.getUsage(sender));
        }
    }
}
