package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.items.IItemEnum;
import micdoodle8.mods.galacticraft.core.items.ItemParachute;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.UUID;

/**
 * Server → Client: update a player's gear slot.
 */
public class PacketGearSlotUpdate extends PacketBase implements IPacket.Clientbound {
    private String playerName;
    private int modelChangeType;
    private int slotType;
    private int subtype;

    /**
     * No-arg constructor required by FMLIndexedMessageToMessageCodec
     */
    public PacketGearSlotUpdate() {
        super();
    }

    public PacketGearSlotUpdate(int dimensionID, String name, int modelChange, int slot, int sub) {
        super(dimensionID);
        this.playerName = name;
        this.modelChangeType = modelChange;
        this.slotType = slot;
        this.subtype = sub;
    }

    public PacketGearSlotUpdate(World world, String name, int modelChange, int slot, int sub) {
        super(world);
        this.playerName = name;
        this.modelChangeType = modelChange;
        this.slotType = slot;
        this.subtype = sub;
    }

    public String playerName() {
        return playerName;
    }

    public int modelChangeType() {
        return modelChangeType;
    }

    public int slotType() {
        return slotType;
    }

    public int subtype() {
        return subtype;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        ByteBufUtils.writeUTF8String(buffer, playerName);
        buffer.writeInt(modelChangeType);
        buffer.writeInt(slotType);
        buffer.writeInt(subtype);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.playerName = ByteBufUtils.readUTF8String(buffer);
        this.modelChangeType = buffer.readInt();
        this.slotType = buffer.readInt();
        this.subtype = buffer.readInt();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        EntityPlayer gearDataPlayer = world.getPlayerEntityByName(playerName);
        if (gearDataPlayer == null) {
            return;
        }

        PlayerGearData gearData = ClientProxyCore.playerItemData.get(PlayerUtil.getName(gearDataPlayer));
        UUID gearDataPlayerID = gearDataPlayer.getUniqueID();

        if (gearData == null) {
            gearData = new PlayerGearData(player);
            if (!ClientProxyCore.gearDataRequests.contains(gearDataPlayerID)) {
                Galacticraft.packetPipeline.sendToServer(new PacketRequestGearData(world, 1, gearDataPlayerID));
                ClientProxyCore.gearDataRequests.add(gearDataPlayerID);
            }
        } else {
            ClientProxyCore.gearDataRequests.remove(gearDataPlayerID);
        }

        EnumExtendedInventorySlot slot = EnumExtendedInventorySlot.values()[slotType];
        GCPlayerHandler.EnumModelPacketType typeChange = GCPlayerHandler.EnumModelPacketType.values()[modelChangeType];

        switch (slot) {
            case MASK -> gearData.setMask(subtype);
            case GEAR -> gearData.setGear(subtype);
            case LEFT_TANK -> gearData.setLeftTank(subtype);
            case RIGHT_TANK -> gearData.setRightTank(subtype);
            case PARACHUTE -> {
                if (typeChange == GCPlayerHandler.EnumModelPacketType.ADD && subtype != -1) {
                    String paraName = IItemEnum.byMetadata(ItemParachute.EnumParaChute.class, subtype).getName();
                    gearData.setParachute(new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/" + paraName + ".png"));
                } else {
                    gearData.setParachute(null);
                }
            }
            case FREQUENCY_MODULE -> gearData.setFrequencyModule(subtype);
            case THERMAL_HELMET -> gearData.setThermalPadding(0, subtype);
            case THERMAL_CHESTPLATE -> gearData.setThermalPadding(1, subtype);
            case THERMAL_LEGGINGS -> gearData.setThermalPadding(2, subtype);
            case THERMAL_BOOTS -> gearData.setThermalPadding(3, subtype);
            case SHIELD_CONTROLLER -> gearData.setShieldController(subtype);
            default -> {
            }
        }

        ClientProxyCore.playerItemData.put(playerName, gearData);
    }
}
