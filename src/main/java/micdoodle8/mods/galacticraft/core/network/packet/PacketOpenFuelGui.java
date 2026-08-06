package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.GCOpenContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: request to open fuel GUI.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_OPEN_FUEL_GUI}.
 */
public class PacketOpenFuelGui extends PacketBase {

    public PacketOpenFuelGui() {
        super();
    }

    public PacketOpenFuelGui(World world) {
        super(world);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP emp)) {
            return;
        }
        if (player.getRidingEntity() instanceof EntityBuggy buggy) {
            GCOpenContainer.openBuggyInv(emp, buggy, buggy.getType());
        } else if (player.getRidingEntity() instanceof EntitySpaceshipBase) {
            player.openGui(Galacticraft.instance, micdoodle8.mods.galacticraft.core.client.gui.GuiIdsCore.ROCKET_INVENTORY,
                    resolveWorld(Side.SERVER, player), (int) player.posX, (int) player.posY, (int) player.posZ);
        }
    }
}
