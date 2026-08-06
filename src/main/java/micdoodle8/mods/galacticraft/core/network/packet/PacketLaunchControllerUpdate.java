package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: update launch controller settings.
 * Replaces {@code PacketSimpleMars.EnumSimplePacketMars.S_UPDATE_ADVANCED_GUI}.
 *
 * <p>Action types:
 * <ul>
 *   <li>0: set frequency</li>
 *   <li>1: set launch dropdown selection</li>
 *   <li>2: set destination frequency</li>
 *   <li>3: toggle launch pad removal disabled</li>
 *   <li>4: toggle launch scheduling enabled</li>
 *   <li>5: request client update</li>
 * </ul>
 */
public class PacketLaunchControllerUpdate extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;

    private int action;
    private BlockPos pos;
    private int value;

    public PacketLaunchControllerUpdate() {
        super();
    }

    public PacketLaunchControllerUpdate(World world, int action, BlockPos pos, int value) {
        super(world);
        this.action = action;
        this.pos = pos;
        this.value = value;
    }

    public int action() {
        return action;
    }

    public BlockPos pos() {
        return pos;
    }

    public int value() {
        return value;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, action);
        C_POS.encode(buffer, pos);
        C_INT.encode(buffer, value);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.action = C_INT.decode(buffer);
        this.pos = C_POS.decode(buffer);
        this.value = C_INT.decode(buffer);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        TileEntity tile = resolveWorld(Side.SERVER, player).getTileEntity(pos);
        if (!(tile instanceof TileEntityLaunchController launchController)) {
            return;
        }

        switch (action) {
            case 0 -> launchController.setFrequency(value);
            case 1 -> launchController.setLaunchDropdownSelection(value);
            case 2 -> launchController.setDestinationFrequency(value);
            case 3 -> launchController.launchPadRemovalDisabled = value == 1;
            case 4 -> launchController.setLaunchSchedulingEnabled(value == 1);
            case 5 -> launchController.requiresClientUpdate = true;
        }
    }
}
