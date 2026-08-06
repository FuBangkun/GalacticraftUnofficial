package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiBuggy;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiParaChest;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.inventory.IInventorySettable;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: open para-chest or buggy GUI.
 *
 * <p>Type 0: buggy inventory, type 1: para-chest inventory.
 */
public class PacketParaChestGui extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int windowId;
    private int type;
    private int entityId;

    public PacketParaChestGui() {
        super();
    }

    public PacketParaChestGui(World world, int windowId, int type, int entityId) {
        super(world);
        this.windowId = windowId;
        this.type = type;
        this.entityId = entityId;
    }

    public int windowId() {
        return windowId;
    }

    public int type() {
        return type;
    }

    public int entityId() {
        return entityId;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, windowId);
        C_INT.encode(buffer, type);
        C_INT.encode(buffer, entityId);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.windowId = C_INT.decode(buffer);
        this.type = C_INT.decode(buffer);
        this.entityId = C_INT.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        switch (type) {
            case 0 -> {
                if (player.getRidingEntity() instanceof EntityBuggy buggy) {
                    FMLClientHandler.instance().getClient().displayGuiScreen(
                            new GuiBuggy(player.inventory, buggy, buggy.getType()));
                    player.openContainer.windowId = windowId;
                }
            }
            case 1 -> {
                net.minecraft.entity.Entity entity = world.getEntityByID(entityId);
                if (entity instanceof IInventorySettable inv) {
                    FMLClientHandler.instance().getClient().displayGuiScreen(new GuiParaChest(player.inventory, inv));
                }
                player.openContainer.windowId = windowId;
            }
        }
    }
}
