package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: display rocket controls message.
 */
public class PacketRocketControls extends PacketBase implements IPacket.Clientbound {
    public PacketRocketControls() {
        super();
    }

    public PacketRocketControls(World world) {
        super(world);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        player.sendMessage(new TextComponentString(GameSettings.getKeyDisplayString(
                micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient.spaceKey.getKeyCode()) + "  - " + GCText.translate("gui.rocket.launch.name")));
        player.sendMessage(new TextComponentString(GameSettings.getKeyDisplayString(
                micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient.leftKey.getKeyCode()) + " / "
                + GameSettings.getKeyDisplayString(micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient.rightKey.getKeyCode()) + "  - " + GCText.translate("gui.rocket.turn.name")));
        player.sendMessage(new TextComponentString(GameSettings.getKeyDisplayString(
                micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient.accelerateKey.getKeyCode()) + " / "
                + GameSettings.getKeyDisplayString(micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient.decelerateKey.getKeyCode()) + "  - " + GCText.translate("gui.rocket.updown.name")));
        player.sendMessage(new TextComponentString(GameSettings.getKeyDisplayString(
                micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient.openFuelGui.getKeyCode()) + "       - " + GCText.translate("gui.rocket.inv.name")));
    }
}
