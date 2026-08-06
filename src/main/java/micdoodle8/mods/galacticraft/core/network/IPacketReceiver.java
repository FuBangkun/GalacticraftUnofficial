/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import io.netty.buffer.ByteBuf;

public interface IPacketReceiver {
    /**
     * Write networked data directly to the target ByteBuf.
     * <p>
     * HOT PATH: This method is called every frame for frequently updating
     * entities. Do NOT allocate any intermediate objects (no ArrayList, no
     * boxing, no temporary buffers). Write directly to {@code target}.
     * <p>
     * Note: This method may be called on the Netty thread. Do NOT access
     * Minecraft world state here.
     *
     * @param target the buffer to write to
     */
    void encodeTo(ByteBuf target);

    /**
     * Read networked data directly from the source ByteBuf.
     * <p>
     * Note: This method may be called on the Netty thread. Do NOT modify
     * world state directly; use markDirty() or schedule for main thread.
     *
     * @param source the buffer to read from
     */
    void decodeFrom(ByteBuf source);
}
