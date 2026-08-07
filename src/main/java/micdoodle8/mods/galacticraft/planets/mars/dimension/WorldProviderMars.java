/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.dimension;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderConfig;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.ISolarLevel;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.mixin.WorldProviderAccessor;
import micdoodle8.mods.galacticraft.planets.PlanetsDimensions;
import micdoodle8.mods.galacticraft.planets.mars.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.MarsModule;
import micdoodle8.mods.galacticraft.planets.mars.world.gen.ChunkProviderMars;
import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DimensionType;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.LinkedList;
import java.util.List;

public class WorldProviderMars extends WorldProviderSpace implements IGalacticraftWorldProvider, ISolarLevel {
    private double solarMultiplier = -1D;

    public WorldProviderMars() {
        super(new WorldProviderConfig(
            new Vector3(210F / 255F, 120F / 255F, 59F / 255F),   // fogColor
            new Vector3(154 / 255.0F, 114 / 255.0F, 66 / 255.0F), // skyColor
            false,                                                  // hasSunset
            24660L,                                                 // dayLength
            0.058F,                                                 // gravity
            0.9D,                                                   // fuelUsageMultiplier
            -1D,                                                    // solarEnergyMultiplier (computed)
            2,                                                      // tierRequirement
            0.38F,                                                  // fallDamageModifier
            0.015F,                                                 // arrowGravity
            44.0D,                                                  // horizon
            76,                                                     // averageGroundLevel
            false,                                                  // skyColored
            0.75F                                                   // starBrightnessMul
        ));
    }

    @Override
    public Vector3 getFogColor() {
        float f = 1.0F - this.getStarBrightness(1.0F);
        return new Vector3(210F / 255F * f, 120F / 255F * f, 59F / 255F * f);
    }

    @Override
    public Vector3 getSkyColor() {
        float f = 1.0F - this.getStarBrightness(1.0F);
        return new Vector3(154 / 255.0F * f, 114 / 255.0F * f, 66 / 255.0F * f);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarBrightness(float par1) {
        float f1 = ((WorldProviderAccessor) this).getWorld().getCelestialAngle(par1);
        float f2 = 1.0F - (MathHelper.cos(f1 * Constants.twoPI) * 2.0F + 0.25F);

        f2 = Math.clamp(f2, 0.0F, 1.0F);
        return f2 * f2 * 0.75F;
    }

    @Override
    public boolean canCoordinateBeSpawn(int var1, int var2) {
        return true;
    }

    // Overriding so that beds do not explode on Mars
    @Override
    public boolean canRespawnHere() {
        if (EventHandlerGC.bedActivated) {
            EventHandlerGC.bedActivated = false;
            return true;
        }
        return false;
    }

    @Override
    public double getSolarEnergyMultiplier() {
        if (this.solarMultiplier < 0D) {
            double s = this.getSolarSize();
            this.solarMultiplier = s * s * s;
        }
        return this.solarMultiplier;
    }

    @Override
    @Nonnull
    public DimensionType getDimensionType() {
        return PlanetsDimensions.MARS;
    }

    @Override
    public Class<? extends IChunkGenerator> getChunkProviderClass() {
        return ChunkProviderMars.class;
    }

    @Override
    public CelestialNode getCelestialNode() {
        return MarsModule.nodeMars;
    }

    @Override
    public List<Block> getSurfaceBlocks() {
        List<Block> list = new LinkedList<>();
        list.add(MarsBlocks.marsBlock);
        return list;
    }
}
