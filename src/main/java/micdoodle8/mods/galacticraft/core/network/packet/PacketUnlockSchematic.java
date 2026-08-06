package micdoodle8.mods.galacticraft.core.network.packet;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematic;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client → Server: unlock new schematic.
 * Replaces {@code PacketSimple.EnumSimplePacket.S_UNLOCK_NEW_SCHEMATIC}.
 */
public class PacketUnlockSchematic extends PacketBase {

    public PacketUnlockSchematic() {
        super();
    }

    public PacketUnlockSchematic(World world) {
        super(world);
    }

    @Override
    public void handleClientSide(EntityPlayer player) { /* Server-only */ }

    @Override
    public void handleServerSide(EntityPlayer player) {
        if (!(player.openContainer instanceof ContainerSchematic schematicContainer)) {
            return;
        }

        ItemStack stack = schematicContainer.craftMatrix.getStackInSlot(0);
        if (stack.isEmpty()) {
            return;
        }

        ISchematicPage page = SchematicRegistry.getMatchingRecipeForItemStack(stack);
        if (page == null) {
            return;
        }

        if (!(player instanceof EntityPlayerMP emp)) {
            return;
        }

        SchematicRegistry.unlockNewPage(emp, stack);
        SpaceRaceManager.teamUnlockSchematic(emp, stack);
        stack.shrink(1);
        schematicContainer.craftMatrix.setInventorySlotContents(0, stack);
        schematicContainer.craftMatrix.markDirty();

        // Notify client of new schematic
        Galacticraft.packetPipeline.sendTo(
                new PacketSchematicList(resolveWorld(Side.SERVER, player), new int[]{page.getPageID()}),
                emp);
    }
}
