package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiLaunchControllerAdvanced;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Server → Client: open launch controller GUI.
 */
public class PacketOpenLaunchControllerGui extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private int windowId;
    private int type;
    private BlockPos pos;

    public PacketOpenLaunchControllerGui() {
        super();
    }

    public PacketOpenLaunchControllerGui(World world, int windowId, int type, BlockPos pos) {
        super(world);
        this.windowId = windowId;
        this.type = type;
        this.pos = pos;
    }

    public int windowId() {
        return windowId;
    }

    public int type() {
        return type;
    }

    public BlockPos pos() {
        return pos;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, windowId);
        C_INT.encode(buffer, type);
        C_POS.encode(buffer, pos);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.windowId = C_INT.decode(buffer);
        this.type = C_INT.decode(buffer);
        this.pos = C_POS.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        World world = resolveWorld(Side.CLIENT, player);
        if (type == 0) {
            TileEntity tile = world.getTileEntity(pos);
            if (tile instanceof TileEntityLaunchController controller) {
                FMLClientHandler.instance().getClient().displayGuiScreen(new GuiLaunchControllerAdvanced(player.inventory, controller));
            }
            player.openContainer.windowId = windowId;
        }
        // Request container slot refresh
        Galacticraft.packetPipeline.sendToServer(new PacketContainerSlotRefresh(world, player.openContainer.windowId));
    }
}
