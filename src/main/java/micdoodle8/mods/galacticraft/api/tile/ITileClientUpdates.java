/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.tile;

import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.packet.PacketMachineData;
import micdoodle8.mods.galacticraft.core.network.packet.PacketRequestData;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/***
 * Sends basic tile load configuration data e.g. facing (if not obtainable from
 * blockState) to the client.
 * IMPORTANT: call this.clientValidate() from the tile's validate() method
 */
public interface ITileClientUpdates {
    /**
     * The supplied data array of ints ALWAYS has length 4. You don't have to
     * use all of them!
     *
     * @param data the data
     */
    void buildDataPacket(int[] data);

    /**
     * The supplied data list has 4 ints of data to use at positions 1 through
     * 4.
     *
     * @param data the data
     */
    @SideOnly(Side.CLIENT)
    void updateClient(List<Object> data);

    /**
     * Optimized overload for strongly-typed PacketMachineData: accepts int[]
     * directly without boxing to List&lt;Object&gt;.
     *
     * @param data the data array (always length 4)
     */
    @SideOnly(Side.CLIENT)
    default void updateClient(int[] data) {
        // Default implementation boxes to List<Object> for backward compatibility
        List<Object> boxed = new java.util.ArrayList<>(data.length);
        for (int i : data) {
            boxed.add(i);
        }
        updateClient(boxed);
    }

    /**
     * Implement validate() in the tile and call this!.
     */
    default void clientOnLoad() {
        TileEntity tile = (TileEntity) this;
        if (tile.getWorld().isRemote) {
            Galacticraft.packetPipeline.sendToServer(new PacketRequestData(tile.getWorld(), PacketRequestData.Type.MACHINE_DATA,
                    tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ()));
        }
    }

    /**
     * Do not override unless you want to use a custom data packet with more
     * than 4 ints of data. (If overriding this you must override all other
     * methods in ITileClientUpdates as well ... in which case, why are you
     * using it?)
     *
     * @param player the player
     */
    default void sendUpdateToClient(EntityPlayerMP player) {
        int[] data = new int[4];
        this.buildDataPacket(data);
        Galacticraft.packetPipeline.sendTo(new PacketMachineData(player.world, ((TileEntity) this).getPos(), data), player);
    }

    /**
     * Used to push updates out to clients.
     */
    default void updateAllInDimension() {
        int[] data = new int[4];
        this.buildDataPacket(data);
        int dimID = GCDimensionUtil.getDimensionID(((TileEntity) this).getWorld());
        Galacticraft.packetPipeline.sendToDimension(new PacketMachineData(dimID, ((TileEntity) this).getPos(), data), dimID);
    }
}
