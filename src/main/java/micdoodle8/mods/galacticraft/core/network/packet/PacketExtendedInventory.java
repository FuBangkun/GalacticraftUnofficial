package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.gui.GuiIdsCore;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: request to open extended inventory GUI.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_OPEN_EXTENDED_INVENTORY}.
 */
public class PacketExtendedInventory extends PacketBase {

    public PacketExtendedInventory() {
        super();
    }

    public PacketExtendedInventory(World world) {
        super(world);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        player.openGui(Galacticraft.instance, GuiIdsCore.EXTENDED_INVENTORY, resolveWorld(Side.SERVER, player), 0, 0, 0);
    }
}
