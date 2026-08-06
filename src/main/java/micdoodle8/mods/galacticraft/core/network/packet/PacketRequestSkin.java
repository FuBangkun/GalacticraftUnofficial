package micdoodle8.mods.galacticraft.core.network.packet;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/**
 * Client → Server: request player skin.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_REQUEST_PLAYERSKIN}.
 */
public class PacketRequestSkin extends PacketBase {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private String playerName;

    public PacketRequestSkin() {
        super();
    }

    public PacketRequestSkin(World world, String playerName) {
        super(world);
        this.playerName = playerName;
    }

    public PacketRequestSkin(int dimensionID, String playerName) {
        super(dimensionID);
        this.playerName = playerName;
    }

    public String playerName() {
        return playerName;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, playerName);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.playerName = C_STR.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP sender)) {
            return;
        }
        EntityPlayerMP playerRequested = sender.server.getPlayerList().getPlayerByUsername(playerName);
        if (playerRequested == null) {
            return;
        }

        GameProfile gp = playerRequested.getGameProfile();
        if (gp == null) {
            return;
        }

        Property property = (Property) Iterables.getFirst(gp.getProperties().get("textures"), (Object) null);
        if (property == null) {
            return;
        }

        Galacticraft.packetPipeline.sendTo(
                new PacketPlayerSkin(getDimensionID(), playerName, property.getValue(), property.getSignature(), playerRequested.getUniqueID().toString()),
                sender);
    }
}
