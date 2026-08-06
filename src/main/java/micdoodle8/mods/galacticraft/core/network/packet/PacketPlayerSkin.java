package micdoodle8.mods.galacticraft.core.network.packet;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: send player skin texture data.
 */
public class PacketPlayerSkin extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private String playerName;
    private String textureValue;
    private String textureSignature;
    private String uuid;

    public PacketPlayerSkin() {
        super();
    }

    public PacketPlayerSkin(int dimID, String playerName, String value, String signature, String uuid) {
        super(dimID);
        this.playerName = playerName;
        this.textureValue = value;
        this.textureSignature = signature;
        this.uuid = uuid;
    }

    public String playerName() {
        return playerName;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, playerName);
        C_STR.encode(buffer, textureValue);
        C_STR.encode(buffer, textureSignature);
        C_STR.encode(buffer, uuid);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.playerName = C_STR.decode(buffer);
        this.textureValue = C_STR.decode(buffer);
        this.textureSignature = C_STR.decode(buffer);
        this.uuid = C_STR.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        GameProfile gp = PlayerUtil.getOtherPlayerProfile(playerName);
        if (gp == null) {
            gp = PlayerUtil.makeOtherPlayerProfile(playerName, uuid);
        }
        gp.getProperties().put("textures", new Property("textures", textureValue, textureSignature));
    }
}
