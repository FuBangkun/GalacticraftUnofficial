package micdoodle8.mods.galacticraft.core.network.packet;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Collections;

/**
 * Server → Client: update unlocked schematic list.
 */
public class PacketSchematicList extends PacketBase implements IPacket.Clientbound {
    private int[] schematicIds;

    public PacketSchematicList() {
        super();
    }

    public PacketSchematicList(World world, int[] schematicIds) {
        super(world);
        this.schematicIds = schematicIds;
    }

    public int[] schematicIds() {
        return schematicIds;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        PacketCodec.INT_ARRAY.encode(buffer, schematicIds);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.schematicIds = PacketCodec.INT_ARRAY.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        for (int schematicID : schematicIds) {
            if (schematicID != -2) {
                Collections.sort(stats.getUnlockedSchematics());
                ISchematicPage page = SchematicRegistry.getMatchingRecipeForID(schematicID);
                if (!stats.getUnlockedSchematics().contains(page)) {
                    stats.getUnlockedSchematics().add(page);
                }
            }
        }
    }
}
