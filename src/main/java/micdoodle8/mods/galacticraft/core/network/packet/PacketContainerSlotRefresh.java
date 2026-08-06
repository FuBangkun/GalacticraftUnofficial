package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.Collections;

/**
 * Client → Server: request container slot refresh.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_REQUEST_CONTAINER_SLOT_REFRESH}.
 */
public class PacketContainerSlotRefresh extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int windowId;

    public PacketContainerSlotRefresh() {
        super();
    }

    public PacketContainerSlotRefresh(World world, int windowId) {
        super(world);
        this.windowId = windowId;
    }

    public int windowId() {
        return windowId;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, windowId);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.windowId = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (player instanceof EntityPlayerMP mp && mp.openContainer.windowId == windowId) {
            Collections.fill(mp.openContainer.inventoryItemStacks, ItemStack.EMPTY);
        }
    }
}