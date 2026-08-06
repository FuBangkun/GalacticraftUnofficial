package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: reset third person view.
 */
public class PacketResetThirdPerson extends PacketBase implements IPacket.Clientbound {
    public PacketResetThirdPerson() {
        super();
    }

    public PacketResetThirdPerson(World world) {
        super(world);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        Minecraft.getMinecraft().gameSettings.thirdPersonView = GCPlayerStatsClient.get(player).getThirdPersonView();
    }
}
