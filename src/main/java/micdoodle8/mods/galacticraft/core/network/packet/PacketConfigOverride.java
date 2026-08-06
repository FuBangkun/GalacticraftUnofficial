package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Server → Client: override client-side server configs.
 */
public class PacketConfigOverride extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<Float> C_FLOAT = PacketCodec.FLOAT;
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<String[]> C_STR_ARRAY = PacketCodec.STRING_ARRAY;

    private int modeFlag;
    private int suffocationDamage;
    private int suffocationCooldown;
    private int rocketFuelFactor;
    private String otherModsSilicon;
    private float energyF0, energyF1, energyF2, energyF3;
    private int energyInt;
    private String[] detectableIDs;

    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    public PacketConfigOverride() {
        super();
    }

    public PacketConfigOverride(int dimensionID, int modeFlag, int suffocationDamage, int suffocationCooldown,
                                int rocketFuelFactor, String otherModsSilicon,
                                float energyF0, float energyF1, float energyF2, float energyF3,
                                int energyInt, String[] detectableIDs) {
        super(dimensionID);
        this.modeFlag = modeFlag;
        this.suffocationDamage = suffocationDamage;
        this.suffocationCooldown = suffocationCooldown;
        this.rocketFuelFactor = rocketFuelFactor;
        this.otherModsSilicon = otherModsSilicon;
        this.energyF0 = energyF0;
        this.energyF1 = energyF1;
        this.energyF2 = energyF2;
        this.energyF3 = energyF3;
        this.energyInt = energyInt;
        this.detectableIDs = detectableIDs;
    }

    public int modeFlag() {
        return modeFlag;
    }

    public int suffocationDamage() {
        return suffocationDamage;
    }

    public int suffocationCooldown() {
        return suffocationCooldown;
    }

    public int rocketFuelFactor() {
        return rocketFuelFactor;
    }

    public String otherModsSilicon() {
        return otherModsSilicon;
    }

    public float energyF0() {
        return energyF0;
    }

    public float energyF1() {
        return energyF1;
    }

    public float energyF2() {
        return energyF2;
    }

    public float energyF3() {
        return energyF3;
    }

    public int energyInt() {
        return energyInt;
    }

    public String[] detectableIDs() {
        return detectableIDs;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, modeFlag);
        C_INT.encode(buffer, suffocationDamage);
        C_INT.encode(buffer, suffocationCooldown);
        C_INT.encode(buffer, rocketFuelFactor);
        C_STR.encode(buffer, otherModsSilicon);
        C_FLOAT.encode(buffer, energyF0);
        C_FLOAT.encode(buffer, energyF1);
        C_FLOAT.encode(buffer, energyF2);
        C_FLOAT.encode(buffer, energyF3);
        C_INT.encode(buffer, energyInt);
        C_STR_ARRAY.encode(buffer, detectableIDs);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.modeFlag = C_INT.decode(buffer);
        this.suffocationDamage = C_INT.decode(buffer);
        this.suffocationCooldown = C_INT.decode(buffer);
        this.rocketFuelFactor = C_INT.decode(buffer);
        this.otherModsSilicon = C_STR.decode(buffer);
        this.energyF0 = C_FLOAT.decode(buffer);
        this.energyF1 = C_FLOAT.decode(buffer);
        this.energyF2 = C_FLOAT.decode(buffer);
        this.energyF3 = C_FLOAT.decode(buffer);
        this.energyInt = C_INT.decode(buffer);
        this.detectableIDs = C_STR_ARRAY.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
        ConfigManagerCore.saveClientConfigOverrideable(this.getDimensionID());
        ConfigManagerCore.setConfigOverride(this);
    }
}
