/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.world;

import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import net.minecraft.block.Block;

import java.util.List;

public interface IGalacticraftWorldProvider {
    /**
     * gets additional gravity to add to players in this dimension. Typical
     * values range from 0.040 to 0.065
     *
     * @return additional gravity for this provider
     */
    float getGravity();

    /**
     * Gets custom arrow gravity, overriding the vanilla gravity for arrows
     *
     * @return added y-motion per tick for arrows
     */
    float getArrowGravity();

    /**
     * Determines the rate to spawn meteors in this planet. Lower means MORE
     * meteors. <p> Typical value would be about 7. Return 0 for no meteors.
     */
    double getMeteorFrequency();

    /**
     * Depending on gravity, different fuel depletion rates will occur in
     * spacecraft (less force required to lift)
     *
     * @return multiplier of fuel usage, relative to the earth. Lower gravity =
     * Lower fuel usage (multiplier less than zero)
     */
    double getFuelUsageMultiplier();

    /**
     * Whether the spaceship tier from {@link IRocketType} can enter this
     * dimension
     *
     * @param tier The tier of the spaceship entering this dimension
     * @return Whether the spaceship with given tier can enter this
     * dimension
     */
    boolean canSpaceshipTierPass(int tier);

    /**
     * Fall damage will be multiplied by this number while on the planet/moon.
     *
     * @return Fall damage multiplier, returning 1 will be equal to earth.
     */
    float getFallDamageModifier();

    /**
     *
     * @return true if this world has no type of atmosphere at all - e.g. the
     * Moon
     */
    boolean hasNoAtmosphere();

    /**
     * Changes volume of sounds on this planet. You should be using higher
     * values for thin atmospheres and high values for dense atmospheres
     *
     * @return Sound reduction divisor. Value of 10 will make sounds ten times
     * more quiet. Value of 0.1 will make sounds 10 times louder. Be
     * careful with the values you choose!
     */
    float getSoundVolReductionAmount();

    /**
     * Whether the atmosphere of this dimension is valid for players to
     * breathe
     *
     * @return True if players can breathe here, False if not.
     */
    boolean hasBreathableAtmosphere();

    /**
     * If false (the default) then Nether Portals will have no function on this
     * world. Nether Portals can still be constructed, if the player can make
     * fire, they just won't do anything.
     *
     * @return True if Nether Portals should work like on the Overworld.
     */
    boolean netherPortalsOperational();

    /**
     * Whether the atmosphere of this dimension contains the specified
     * gas
     *
     * @return True if the gas is present in the atmosphere, False if not.
     */
    boolean isGasPresent(EnumAtmosphericGas gas);

    /**
     * This value will affect player's thermal level, damaging them if it
     * reaches too high or too low.
     *
     * @return Positive integer for hot celestial bodies, negative for cold.
     * Zero for neutral
     */
    float getThermalLevelModifier();

    /**
     * Amount of wind on this world. Used for flag waving. <p> Earth has a
     * value of 1.0F, Luna (Moon) has a value of 0.0F.
     *
     * @return Flag movement magnitude. Relative to earth's value of 1.0F
     */
    float getWindLevel();

    /**
     * Factor by which the sun is to be drawn smaller (<1.0) or larger (>1.0)
     * than the sun on the Overworld
     *
     * @return factor
     */
    float getSolarSize();

    /**
     * The celestial body object for this dimension
     *
     * @return The Moon or Planet object for this dimension
     */
    CelestialNode getCelestialBody();

    /**
     * Whether rain and snow should be disabled on this planet
     *
     * @return true if precipitation should be disabled. False otherwise.
     */
    boolean shouldDisablePrecipitation();

    /**
     * Whether player's armor should be corroded in this world
     *
     * @return true if armor should be corroded, false if not
     */
    boolean shouldCorrodeArmor();

    List<Block> getSurfaceBlocks();
}
