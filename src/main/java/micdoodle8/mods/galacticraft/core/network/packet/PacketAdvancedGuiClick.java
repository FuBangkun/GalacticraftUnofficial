package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.entities.IBubbleProvider;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: advanced GUI click event.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_ON_ADVANCED_GUI_CLICKED_INT}
 * and {@code S_ON_ADVANCED_GUI_CLICKED_STRING}.
 */
public class PacketAdvancedGuiClick extends PacketBase {
    private static final PacketCodec<Integer> C_INT = PacketCodec.INT;
    private static final PacketCodec<BlockPos> C_POS = PacketCodec.BLOCKPOS;
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;

    private int action;
    private BlockPos pos;
    private int intValue;
    private String stringValue;
    private boolean isString;

    public PacketAdvancedGuiClick() {
        super();
    }

    public PacketAdvancedGuiClick(World world, int action, BlockPos pos, int value) {
        super(world);
        this.action = action;
        this.pos = pos;
        this.intValue = value;
        this.isString = false;
    }

    public PacketAdvancedGuiClick(World world, int action, BlockPos pos, String value) {
        super(world);
        this.action = action;
        this.pos = pos;
        this.stringValue = value;
        this.isString = true;
    }

    public int action() {
        return action;
    }

    public BlockPos pos() {
        return pos;
    }

    public int intValue() {
        return intValue;
    }

    public String stringValue() {
        return stringValue;
    }

    public boolean isString() {
        return isString;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_INT.encode(buffer, action);
        C_POS.encode(buffer, pos);
        buffer.writeBoolean(isString);
        if (isString) {
            C_STR.encode(buffer, stringValue);
        } else {
            C_INT.encode(buffer, intValue);
        }
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.action = C_INT.decode(buffer);
        this.pos = C_POS.decode(buffer);
        this.isString = buffer.readBoolean();
        if (isString) {
            this.stringValue = C_STR.decode(buffer);
        } else {
            this.intValue = C_INT.decode(buffer);
        }
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        World world = resolveWorld(Side.SERVER, player);
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityAirLockController controller) {
            handleAirLock(controller);
        } else if (tile instanceof IBubbleProvider distributor) {
            handleBubble(distributor);
        }
    }

    private void handleAirLock(TileEntityAirLockController controller) {
        if (isString) {
            controller.playerToOpenFor = stringValue;
            return;
        }
        switch (action) {
            case 0 -> controller.redstoneActivation = intValue == 1;
            case 1 -> controller.playerDistanceActivation = intValue == 1;
            case 2 -> controller.playerDistanceSelection = intValue;
            case 3 -> controller.playerNameMatches = intValue == 1;
            case 4 -> controller.invertSelection = intValue == 1;
            case 5 -> controller.horizontalModeEnabled = intValue == 1;
        }
    }

    private void handleBubble(IBubbleProvider distributor) {
        if (action == 6) {
            distributor.setBubbleVisible(intValue == 1);
        }
    }
}
