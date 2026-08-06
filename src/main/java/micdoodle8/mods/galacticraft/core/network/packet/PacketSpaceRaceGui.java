package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.gui.GuiIdsCore;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: open space race GUI.
 */
public class PacketSpaceRaceGui extends PacketBase implements IPacket.Clientbound {
    public PacketSpaceRaceGui() {
        super();
    }

    public PacketSpaceRaceGui(World world) {
        super(world);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        if (Minecraft.getMinecraft().currentScreen == null) {
            TickHandlerClient.spaceRaceGuiScheduled = false;
            player.openGui(Galacticraft.instance, GuiIdsCore.SPACE_RACE_START, resolveWorld(Side.CLIENT, player), (int) player.posX, (int) player.posY, (int) player.posZ);
        } else {
            TickHandlerClient.spaceRaceGuiScheduled = true;
        }
    }
}
