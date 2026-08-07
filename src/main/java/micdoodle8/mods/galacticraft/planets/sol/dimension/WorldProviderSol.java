/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.sol.dimension;

import com.google.common.collect.Lists;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderConfig;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.planets.PlanetsDimensions;
import micdoodle8.mods.galacticraft.planets.sol.SolBlocks;
import micdoodle8.mods.galacticraft.planets.sol.SolModule;
import micdoodle8.mods.galacticraft.planets.sol.helper.SolHelper;
import micdoodle8.mods.galacticraft.planets.sol.world.gen.ChunkProviderSol;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.gen.IChunkGenerator;

import java.util.List;

public class WorldProviderSol extends WorldProviderSpace {
    private static final float GRAVITY = (float) SolHelper.realGravityToGCGravity(28.0);

    public WorldProviderSol() {
        super(new WorldProviderConfig(
            new Vector3(1.0f, 0.647f, 0.0f),  // fogColor
            new Vector3(0.0f, 0.0f, 0.0f),     // skyColor
            false,                              // hasSunset
            588000L,                            // dayLength
            GRAVITY,                            // gravity
            0,                                  // fuelUsageMultiplier
            1.0D,                               // solarEnergyMultiplier
            3,                                  // tierRequirement
            0,                                  // fallDamageModifier
            0.005F,                             // arrowGravity
            44.0D,                              // horizon
            68,                                 // averageGroundLevel
            false,                              // skyColored
            0.75F                               // starBrightnessMul
        ));
    }

    @Nonnull
    @Override
    public DimensionType getDimensionType() {
        return PlanetsDimensions.SOL;
    }

    @Override
    public Class<? extends IChunkGenerator> getChunkProviderClass() {
        return ChunkProviderSol.class;
    }

    @Override
    public boolean canCoordinateBeSpawn(int var1, int var2) {
        return var1 == 0 && var2 == 0;
    }

    @Nullable
    @Override
    public BlockPos getSpawnCoordinate() {
        return new BlockPos(0, 66, 0);
    }

    @Override
    public CelestialNode getCelestialNode() {
        return SolModule.nodeSun;
    }

    @Override
    public List<Block> getSurfaceBlocks() {
        return Lists.newArrayList(SolBlocks.blockSolPlasma);
    }

    @Override
    public boolean canRespawnHere() {
        if (EventHandlerGC.bedActivated) {
            EventHandlerGC.bedActivated = false;
            return true;
        }
        return false;
    }

    @Override
    public float getSunBrightness(float partialTicks) {
        return 1.0F;
    }

    @Override
    public float getSunBrightnessFactor(float partialTicks) {
        return 1.0F;
    }

    @Override
    protected void generateLightBrightnessTable() {
        for (int i = 0; i <= 15; ++i) {
            this.lightBrightnessTable[i] = 1.0F;
        }
    }
}
