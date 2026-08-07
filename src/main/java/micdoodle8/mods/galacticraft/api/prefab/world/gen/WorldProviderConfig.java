/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.world.gen;

import micdoodle8.mods.galacticraft.api.vector.Vector3;

/**
 * Immutable configuration for a space dimension (Java 25 record).
 * Eliminates the duplicated override bodies in WorldProvider subclasses.
 *
 * @param fogColor              the fog color (RGB 0-1)
 * @param skyColor              the sky color (RGB 0-1)
 * @param hasSunset             whether this dimension renders sunset
 * @param dayLength             the length of a day in ticks
 * @param gravity               the gravity multiplier (0.062 = Moon, 0.058 = Mars)
 * @param fuelUsageMultiplier   the fuel usage multiplier for rockets
 * @param solarEnergyMultiplier the solar energy panel multiplier
 * @param tierRequirement       the minimum rocket tier to reach this dimension
 * @param fallDamageModifier    the fall damage multiplier (0.18 = Moon, 0.38 = Mars)
 * @param arrowGravity          the arrow/tracer gravity
 * @param horizon               the horizon Y level
 * @param averageGroundLevel    the average ground level
 * @param skyColored            whether the sky is colored (false = black space)
 * @param starBrightnessMul     the star brightness multiplier in getStarBrightness
 */
public record WorldProviderConfig(
    Vector3 fogColor,
    Vector3 skyColor,
    boolean hasSunset,
    long dayLength,
    float gravity,
    double fuelUsageMultiplier,
    double solarEnergyMultiplier,
    int tierRequirement,
    float fallDamageModifier,
    float arrowGravity,
    double horizon,
    int averageGroundLevel,
    boolean skyColored,
    float starBrightnessMul
) {
    /**
     * Standard config for airless rocky moons/planets with black sky.
     */
    public static WorldProviderConfig airless(
        Vector3 fogColor, Vector3 skyColor, long dayLength,
        float gravity, float fallDamageModifier, int tierRequirement) {
        return new WorldProviderConfig(
            fogColor, skyColor, false, dayLength, gravity,
            1.0, 1.0, tierRequirement, fallDamageModifier,
            0.005F, 44.0, 68, false, 0.75F
        );
    }
}
