/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.dimension;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderConfig;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.ISolarLevel;
import micdoodle8.mods.galacticraft.api.world.IWeatherProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.mixin.WorldProviderAccessor;
import micdoodle8.mods.galacticraft.planets.PlanetsDimensions;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.VenusModule;
import micdoodle8.mods.galacticraft.planets.venus.client.fx.ParticleAcidVapor;
import micdoodle8.mods.galacticraft.planets.venus.world.gen.BiomeProviderVenus;
import micdoodle8.mods.galacticraft.planets.venus.world.gen.ChunkProviderVenus;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class WorldProviderVenus extends WorldProviderSpace implements IGalacticraftWorldProvider, ISolarLevel, IWeatherProvider {
    private double solarMultiplier = -0.36D;
    private boolean raining = false;
    private int rainTime = 100;
    private int rainChange = 100;
    private float targetRain = 0.0F;

    public WorldProviderVenus() {
        super(new WorldProviderConfig(
            new Vector3(203.0F / 255.0F, 147.0F / 255.0F, 0.0F / 255.0F),  // fogColor (day)
            new Vector3(1.0f, 207.0F / 255.0F, 81.0F / 255.0F),            // skyColor (day)
            false,                                                         // hasSunset
            720000L,                                                       // dayLength
            0.0375F,                                                       // gravity
            0.9D,                                                          // fuelUsageMultiplier
            -0.36D,                                                        // solarEnergyMultiplier (computed)
            3,                                                             // tierRequirement
            0.38F,                                                         // fallDamageModifier
            0.0275F,                                                       // arrowGravity
            44.0D,                                                         // horizon
            76,                                                            // averageGroundLevel
            false,                                                         // skyColored
            0.75F                                                          // starBrightnessMul
        ));
    }

    @Override
    public Vector3 getFogColor() {
        float night = this.getStarBrightness(1.0F);
        float day = 1.0F - this.getStarBrightness(1.0F);
        float dayColR = 203.0F / 255.0F;
        float dayColG = 147.0F / 255.0F;
        float dayColB = 0.0F / 255.0F;
        float nightColR = 131.0F / 255.0F;
        float nightColG = 108.0F / 255.0F;
        float nightColB = 46.0F / 255.0F;
        return new Vector3(dayColR * day + nightColR * night, dayColG * day + nightColG * night, dayColB * day + nightColB * night);
    }

    @Override
    public Vector3 getSkyColor() {
        float night = this.getStarBrightness(1.0F);
        float day = 1.0F - this.getStarBrightness(1.0F);
        float dayColR = 1.0f;
        float dayColG = 207.0F / 255.0F;
        float dayColB = 81.0F / 255.0F;
        float nightColR = 118.0F / 255.0F;
        float nightColG = 89.0F / 255.0F;
        float nightColB = 21.0F / 255.0F;
        return new Vector3(dayColR * day + nightColR * night, dayColG * day + nightColG * night, dayColB * day + nightColB * night);
    }

    @Override
    public Class<? extends IChunkGenerator> getChunkProviderClass() {
        return ChunkProviderVenus.class;
    }

    @Override
    public Class<? extends BiomeProvider> getBiomeProviderClass() {
        return BiomeProviderVenus.class;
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
    public boolean shouldDisablePrecipitation() {
        return false;
    }

    @Override
    @Nonnull
    public DimensionType getDimensionType() {
        return PlanetsDimensions.VENUS;
    }

    @Override
    public CelestialNode getCelestialNode() {
        return VenusModule.nodeVenus;
    }

    @Override
    public List<Block> getSurfaceBlocks() {
        List<Block> list = new LinkedList<>();
        list.add(VenusBlocks.venusBlock);
        return list;
    }

    @Override
    public boolean canDoRainSnowIce(Chunk chunk) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Particle getParticle(WorldClient world, double x, double y, double z) {
        return new ParticleAcidVapor(world, x, y, z, 0.0D, 0.0D, 0.0D, 0.95F);
    }

    @Override
    protected void updateWeatherOverride() {
        World world1 = ((WorldProviderAccessor) this).getWorld();
        if (!world1.isRemote) {
            if (--this.rainTime <= 0) {
                this.raining = !this.raining;
                if (this.raining) {
                    this.rainTime = (world1.rand.nextInt(3600) + 1000);
                } else {
                    this.rainTime = (world1.rand.nextInt(2000) + 1000);
                }
            }

            if (--this.rainChange <= 0) {
                this.targetRain = 0.15F + world1.rand.nextFloat() * 0.45F;
                this.rainChange = (world1.rand.nextInt(200) + 100);
            }

            float strength = world1.rainingStrength;
            world1.prevRainingStrength = strength;
            if (this.raining && strength < this.targetRain) {
                strength += 0.004F;
            } else if (!this.raining || strength > this.targetRain) {
                strength -= 0.004F;
            }
            world1.rainingStrength = MathHelper.clamp(strength, 0.0F, 0.6F);
        }
    }

    @Override
    public void weatherSounds(int j, Minecraft mc, World world, BlockPos blockpos, double xx, double yy, double zz, Random random) {
        if ((int) yy >= blockpos.getY() + 1 && world.getPrecipitationHeight(blockpos).getY() > blockpos.getY()) {
            mc.world.playSound(xx, yy, zz, SoundEvents.BLOCK_LAVA_EXTINGUISH, SoundCategory.WEATHER, 0.025F, 0.6F + random.nextFloat() * 0.2F, false);
        } else {
            mc.world.playSound(xx, yy, zz, SoundEvents.BLOCK_LAVA_EXTINGUISH, SoundCategory.WEATHER, 0.04F, 0.8F + random.nextFloat() * 0.06F + random.nextFloat() * 0.06F, false);
        }
    }

    @Override
    public int getSoundInterval(float rainStrength) {
        int result = 80 - (int) (rainStrength * 88F);
        return Math.max(result, 0);
    }
}
