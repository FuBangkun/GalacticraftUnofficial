package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.inventory.ContainerBuggy;
import micdoodle8.mods.galacticraft.core.inventory.ContainerParaChest;
import micdoodle8.mods.galacticraft.core.network.packet.PacketParaChestGui;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;

/**
 * GUI / container opening helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 */
public class GCOpenContainer {

    public static void openBuggyInv(EntityPlayerMP player, IInventory buggyInv, int type) {
        player.getNextWindowId();
        player.closeContainer();
        int id = player.currentWindowId;
        Galacticraft.packetPipeline.sendTo(new PacketParaChestGui(player.world, id, 0, 0), player);
        player.openContainer = new ContainerBuggy(player.inventory, buggyInv, type, player);
        player.openContainer.windowId = id;
        player.openContainer.addListener(player);
    }

    public static void openParachestInv(EntityPlayerMP player, EntityLanderBase landerInv) {
        player.getNextWindowId();
        player.closeContainer();
        int windowId = player.currentWindowId;
        Galacticraft.packetPipeline.sendTo(new PacketParaChestGui(player.world, windowId, 1, landerInv.getEntityId()), player);
        player.openContainer = new ContainerParaChest(player.inventory, landerInv, player);
        player.openContainer.windowId = windowId;
        player.openContainer.addListener(player);
    }
}
