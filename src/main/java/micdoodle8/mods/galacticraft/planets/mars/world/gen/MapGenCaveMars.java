/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenCaveBase;
import micdoodle8.mods.galacticraft.planets.mars.MarsBlocks;
import net.minecraft.block.Block;

public class MapGenCaveMars extends MapGenCaveBase {

    public MapGenCaveMars() {
        super(25); // 1-in-25 break-through chance
    }

    @Override
    protected Block getCaveTargetBlock() {
        return MarsBlocks.marsBlock;
    }

    @Override
    protected boolean isSoftMetadata(int meta) {
        // meta 6 = MIDDLE, meta 8 = MARS_STONE
        return switch (meta) {
            case 6, 8 -> true;
            default -> false;
        };
    }

    @Override
    protected boolean isBreakThroughMetadata(int meta) {
        // meta 5 = SURFACE (sometimes carves through)
        return meta == 5;
    }
}
