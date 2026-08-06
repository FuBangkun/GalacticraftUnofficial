package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: open cargo rocket GUI.
 */
public class PacketOpenCargoRocketGui extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int windowId;
    private int type;
    private int entityID;

    public PacketOpenCargoRocketGui() {
        super();
    }

    public PacketOpenCargoRocketGui(World world, int windowId, int type, int entityID) {
        super(world);
        this.windowId = windowId;
        this.type = type;
        this.entityID = entityID;
    }

    public int windowId() {
        return windowId;
    }

    public int type() {
        return type;
    }

    public int entityID() {
        return entityID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, windowId);
        C_INT.encode(buffer, type);
        C_INT.encode(buffer, entityID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.windowId = C_INT.decode(buffer);
        this.type = C_INT.decode(buffer);
        this.entityID = C_INT.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        if (type == 1) {
            Entity entity = world.getEntityByID(entityID);
            if (entity instanceof EntityCargoRocket rocket) {
                FMLClientHandler.instance().getClient().displayGuiScreen(new GuiCargoRocket(player.inventory, rocket));
            }
            player.openContainer.windowId = windowId;
        }
        // Request container slot refresh
        Galacticraft.packetPipeline.sendToServer(new PacketContainerSlotRefresh(world, player.openContainer.windowId));
    }
}
