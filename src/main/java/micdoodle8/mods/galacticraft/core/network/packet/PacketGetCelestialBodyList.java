package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Server → Client: request celestial body list from server.
 */
public class PacketGetCelestialBodyList extends PacketBase implements IPacket.Clientbound {
    public PacketGetCelestialBodyList() {
        super();
    }

    public PacketGetCelestialBodyList(World world) {
        super(world);
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        if (!(player instanceof EntityPlayerSP)) {
            return;
        }
        World world = resolveWorld(Side.CLIENT, player);
        String[] objKeys = GalaxyRegistry.getAllTransltionKeys();
        Galacticraft.packetPipeline.sendToServer(new PacketCompleteCBodyHandshake(world, objKeys));
    }
}