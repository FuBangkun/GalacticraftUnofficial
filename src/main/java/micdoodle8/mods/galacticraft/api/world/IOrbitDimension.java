/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.world;

public interface IOrbitDimension extends IGalacticraftWorldProvider {
    /**
     * @return the y-coordinate that entities will fall back into the world we
     * are orbiting
     */
    int getYCoordToTeleportToPlanet();

    default int getPlanetIdToOrbit() {
        return Integer.MIN_VALUE;
    }
}