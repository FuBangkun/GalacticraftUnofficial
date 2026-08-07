/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.world.gen;

import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenCaveBase;
import micdoodle8.mods.galacticraft.planets.moon.MoonBlocks;
import net.minecraft.block.Block;

public class MapGenCavesMoon extends MapGenCaveBase {

    public MapGenCavesMoon() {
        super(25); // 1-in-25 break-through chance
    }

    @Override
    protected Block getCaveTargetBlock() {
        return MoonBlocks.blockMoon;
    }

    @Override
    protected boolean isSoftMetadata(int meta) {
        // meta 2 = MOON_DIRT, meta 3 = MOON_STONE, meta 4 = MOON_TURF
        return switch (meta) {
            case 2, 3, 4 -> true;
            default -> false;
        };
    }
}
