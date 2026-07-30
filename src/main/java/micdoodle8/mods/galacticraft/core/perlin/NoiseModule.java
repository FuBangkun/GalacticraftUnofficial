/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.perlin;

public abstract class NoiseModule implements Evaluator {
    public double freqX = 1.0D;
    public double freqY = 1.0D;
    public double freqZ = 1.0D;
    public double ampl = 1.0D;

    public void setFrequencyAll(double frequency) {
        this.freqX = frequency;
        this.freqY = frequency;
        this.freqZ = frequency;
    }
}