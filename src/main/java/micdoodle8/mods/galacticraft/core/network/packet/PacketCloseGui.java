package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: close current GUI.
 */
public class PacketCloseGui extends PacketBase implements IPacket.Clientbound {
    public PacketCloseGui() {
        super();
    }

    public PacketCloseGui(World world) {
        super(world);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        FMLClientHandler.instance().getClient().displayGuiScreen(null);
    }
}
