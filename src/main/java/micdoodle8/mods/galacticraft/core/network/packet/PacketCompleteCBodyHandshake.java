package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Client → Server: complete celestial body handshake.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_COMPLETE_CBODY_HANDSHAKE}.
 */
public class PacketCompleteCBodyHandshake extends PacketBase {
    private static final PacketCodec<String[]> C_STR_ARRAY = PacketCodec.STRING_ARRAY;

    private String[] objKeys;

    public PacketCompleteCBodyHandshake() {
        super();
    }

    public PacketCompleteCBodyHandshake(World world, String[] objKeys) {
        super(world);
        this.objKeys = objKeys;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR_ARRAY.encode(buffer, objKeys);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.objKeys = C_STR_ARRAY.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        EntityPlayerMP playerBase = (EntityPlayerMP) player;
        List<CelestialNode> clientObjects = new ArrayList<>();
        for (String key : objKeys) {
            clientObjects.add(GalaxyRegistry.getCelestialObjectFromTranslationKey(key));
        }
        List<CelestialNode> serverObjects = UniversalRegistry.streamAll().toList();
        StringBuilder missingObjects = new StringBuilder();

        for (CelestialNode celestialObject : serverObjects) {
            if (!clientObjects.contains(celestialObject)) {
                missingObjects.append(celestialObject.getName()).append("\n");
            }
        }

        if (!missingObjects.isEmpty()) {
            playerBase.connection.disconnect(new TextComponentString("Missing Galacticraft Celestial Objects:\n\n " + missingObjects));
        }
    }
}