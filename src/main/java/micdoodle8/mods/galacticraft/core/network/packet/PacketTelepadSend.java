package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: teleport entity via telepad.
 */
public class PacketTelepadSend extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<BlockVec3> C_VEC3 = PacketCodec.BLOCKVEC3;
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private BlockVec3 pos;
    private int entityID;

    public PacketTelepadSend() {
        super();
    }

    public PacketTelepadSend(World world, BlockVec3 pos, int entityID) {
        super(world);
        this.pos = pos;
        this.entityID = entityID;
    }

    public BlockVec3 pos() {
        return pos;
    }

    public int entityID() {
        return entityID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_VEC3.encode(buffer, pos);
        C_INT.encode(buffer, entityID);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pos = C_VEC3.decode(buffer);
        this.entityID = C_INT.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        if (player instanceof EntityPlayerSP) {
            Entity entity = resolveWorld(Side.CLIENT, player).getEntityByID(entityID);
            if (entity instanceof EntityLivingBase living) {
                living.setPosition(pos.x + 0.5, pos.y + 2.2, pos.z + 0.5);
            }
        }
    }
}
