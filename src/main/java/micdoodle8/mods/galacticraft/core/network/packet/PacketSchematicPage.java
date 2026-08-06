package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: open schematic page GUI.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_OPEN_SCHEMATIC_PAGE}.
 */
public class PacketSchematicPage extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;

    private int pageID;
    private int x, y, z;

    public PacketSchematicPage() {
        super();
    }

    public PacketSchematicPage(World world, int pageID, int x, int y, int z) {
        super(world);
        this.pageID = pageID;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int pageID() {
        return pageID;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, pageID);
        C_INT.encode(buffer, x);
        C_INT.encode(buffer, y);
        C_INT.encode(buffer, z);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.pageID = C_INT.decode(buffer);
        this.x = C_INT.decode(buffer);
        this.y = C_INT.decode(buffer);
        this.z = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        player.openGui(micdoodle8.mods.galacticraft.core.Galacticraft.instance,
                SchematicRegistry.getMatchingRecipeForID(pageID).getGuiID(),
                resolveWorld(Side.SERVER, player), x, y, z);
    }
}
