/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

public class PlanetsGuiIds {
    // Planets GUI IDs are offset to start after core's max ID (8) to avoid
    // collisions now that planets is merged into the core mod.
    private static final int OFFSET = 9;

    // MARS
    public static final int NASA_WORKBENCH_CARGO_ROCKET = OFFSET;
    public static final int NASA_WORKBENCH_TIER_2_ROCKET = 1 + OFFSET;
    public static final int MACHINE_MARS = 2 + OFFSET;

    // ASTEROIDS
    public static final int MACHINE_ASTEROIDS = 3 + OFFSET;
    public static final int NASA_WORKBENCH_TIER_3_ROCKET = 4 + OFFSET;
    public static final int NASA_WORKBENCH_ASTRO_MINER = 5 + OFFSET;

    // VENUS
    public static final int MACHINE_VENUS = 6 + OFFSET;
}
