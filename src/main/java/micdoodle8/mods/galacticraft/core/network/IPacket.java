/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public interface IPacket {
    void encodeInto(ByteBuf buffer);

    void decodeInto(ByteBuf buffer);

    void handleClientSide(EntityPlayer player);

    void handleServerSide(EntityPlayer player);

    int getDimensionID();

    /**
     * Marker for packets that only travel server → client.
     * <p>
     * Packets implementing this interface inherit a default no-op
     * {@link #handleServerSide}, so they only need to override
     * {@link #handleClientSide}.
     */
    interface Clientbound extends IPacket {
        @Override
        default void handleServerSide(EntityPlayer player) {
        }
    }

    /**
     * Marker for packets that only travel client → server.
     * <p>
     * Packets implementing this interface inherit a default no-op
     * {@link #handleClientSide}, so they only need to override
     * {@link #handleServerSide}.
     */
    interface Serverbound extends IPacket {
        @Override
        default void handleClientSide(EntityPlayer player) {
        }
    }
}
