/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen;

import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenCaveBase;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import net.minecraft.block.Block;

public class MapGenCaveVenus extends MapGenCaveBase {

    public MapGenCaveVenus() {
        super(25); // 1-in-25 break-through chance
    }

    @Override
    protected Block getCaveTargetBlock() {
        return VenusBlocks.venusBlock;
    }

    @Override
    protected boolean isSoftMetadata(int meta) {
        // Venus: meta 0-3 are rock variants (ROCK_SOFT, ROCK_HARD, ROCK_MAGMA, ROCK_VOLCANIC_DEPOSIT)
        // meta 10 is LEAD_BLOCK, meta 11 is ORE_SOLAR_DUST
        return switch (meta) {
            case 0, 1, 2, 3, 10, 11 -> true;
            default -> false;
        };
    }
}
