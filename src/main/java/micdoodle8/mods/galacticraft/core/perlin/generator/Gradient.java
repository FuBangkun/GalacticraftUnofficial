/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.perlin.generator;

import micdoodle8.mods.galacticraft.core.perlin.FishyNoise;
import micdoodle8.mods.galacticraft.core.perlin.NoiseModule;

import java.util.Random;

public class Gradient extends NoiseModule {
    private final FishyNoise noiseGen;
    private final float offsetX;
    private final float offsetY;
    private final float offsetZ;
    private final int numOctaves;
    private final float persistance;

    public Gradient(long seed, int nOctaves, float p) {
        this.numOctaves = nOctaves;
        this.persistance = p;
        final Random rand = new Random(seed);
        this.offsetX = rand.nextFloat() / 2 + 0.01F;
        this.offsetY = rand.nextFloat() / 2 + 0.01F;
        this.offsetZ = rand.nextFloat() / 2 + 0.01F;
        this.noiseGen = new FishyNoise(seed);
    }

    @Override
    public double evalNoise(double i) {
        i *= this.freqX;
        double val = 0;
        double curAmplitude = this.ampl;
        for (int n = 0; n < this.numOctaves; n++) {
            val += this.noiseGen.eval(i + this.offsetX, this.offsetY) * curAmplitude;
            i *= 2;
            curAmplitude *= this.persistance;
        }
        return val;
    }

    @Override
    public double evalNoise(double i, double j) {
        if (this.numOctaves == 1) {
            return this.noiseGen.eval(i * this.freqX + this.offsetX, j * this.freqY + this.offsetY) * this.ampl;
        }

        i *= this.freqX;
        j *= this.freqY;
        double val = 0;
        double curAmplitude = this.ampl;
        for (int n = 0; n < this.numOctaves; n++) {
            val += this.noiseGen.eval(i + this.offsetX, j + this.offsetY) * curAmplitude;
            i *= 2;
            j *= 2;
            curAmplitude *= this.persistance;
        }
        return val;
    }

    @Override
    public double evalNoise(double i, double j, double k) {
        if (this.numOctaves == 1) {
            return this.noiseGen.eval(i * this.freqX + this.offsetX, j * this.freqY + this.offsetY, k * this.freqZ + this.offsetZ) * this.ampl;
        }

        i *= this.freqX;
        j *= this.freqY;
        k *= this.freqZ;
        double val = 0;
        double curAmplitude = this.ampl;
        for (int n = 0; n < this.numOctaves; n++) {
            val += this.noiseGen.eval(i + this.offsetX, j + this.offsetY, k + this.offsetZ) * curAmplitude;
            i *= 2;
            j *= 2;
            k *= 2;
            curAmplitude *= this.persistance;
        }
        return val;
    }

}
