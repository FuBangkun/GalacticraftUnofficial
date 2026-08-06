package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

/**
 * Client → Server: update pre-launch checklist data.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_UPDATE_CHECKLIST}.
 */
public class PacketUpdateChecklist extends PacketBase {
    private static final PacketCodec<NBTTagCompound> C_NBT = PacketCodec.NBT;

    private NBTTagCompound checklistData;

    public PacketUpdateChecklist() {
        super();
    }

    public PacketUpdateChecklist(World world, NBTTagCompound checklistData) {
        super(world);
        this.checklistData = checklistData;
    }

    public NBTTagCompound checklistData() {
        return checklistData;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_NBT.encode(buffer, checklistData);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.checklistData = C_NBT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        for (EnumHand hand : EnumHand.values()) {
            ItemStack stack = player.getHeldItem(hand);
            if (stack != null && stack.getItem() == GCItems.prelaunchChecklist) {
                NBTTagCompound tagCompound = stack.getTagCompound();
                if (tagCompound == null) {
                    tagCompound = new NBTTagCompound();
                }
                tagCompound.setTag("checklistData", checklistData);
                stack.setTagCompound(tagCompound);
            }
        }
    }
}