/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.world.gen;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.traits.AtmosphereTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.JavaUtil;
import micdoodle8.mods.galacticraft.mixin.VillageCollectionAccessor;
import micdoodle8.mods.galacticraft.mixin.WorldProviderAccessor;
import net.minecraft.command.CommandTime;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillageCollection;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Constructor;
import java.util.Arrays;

public abstract class WorldProviderSpace extends WorldProvider implements IGalacticraftWorldProvider {
    private final WorldProviderConfig config;

    public long preTickTime = Long.MIN_VALUE;
    private long timeCurrentOffset = 0L;
    private long saveTCO = 0L;

    /**
     * Construct with the dimension configuration record.
     */
    protected WorldProviderSpace(WorldProviderConfig config) {
        this.config = config;
    }

    /**
     * @return The fog color in this dimension
     */
    public Vector3 getFogColor() {
        return config.fogColor();
    }

    /**
     * @return The sky color in this dimension
     */
    public Vector3 getSkyColor() {
        return config.skyColor();
    }

    /**
     * @return The CelestialNode for this dimension. Internal native API
     * replacing the legacy getCelestialNode() - avoids going through
     * Legacy* wrapper objects and the stale AtmosphereInfo cache.
     */
    public abstract CelestialNode getCelestialNode();

    @Override
    public CelestialNode getCelestialBody() {
        return getCelestialNode();
    }

    private AtmosphereTrait getAtmosphereTraitSafe() {
        CelestialNode node = getCelestialNode();
        return node == null ? null : node.getTrait(AtmosphereTrait.class);
    }

    /**
     * Whether to render vanilla sunset (can be overridden with custom
     * sky provider)
     */
    public boolean hasSunset() {
        return config.hasSunset();
    }

    /**
     * The length of day in this dimension <p> Default: 24000
     */
    public long getDayLength() {
        return config.dayLength();
    }

    public abstract Class<? extends IChunkGenerator> getChunkProviderClass();

    /**
     * If possible you should not override this so that BiomeProviderDefault is
     * used (see Moon, Mars and Asteroids for examples)
     * <p>
     * But this can be used for planets where you have multiple biomes
     * (see Venus for example).
     */
    public Class<? extends BiomeProvider> getBiomeProviderClass() {
        return null;
    }

    @Override
    public void setDimension(int var1) {
        super.setDimension(var1);
    }

    @Override
    public void updateWeather() {
        World world1 = ((WorldProviderAccessor) this).getWorld();
        if (!world1.isRemote) {
            long newTime = world1.getWorldInfo().getWorldTime();
            if (this.preTickTime == Long.MIN_VALUE) {
                // First tick: get the timeCurrentOffset from saved ticks in
                // villages.dat :)
                int savedTick = ((VillageCollectionAccessor) world1.villageCollection).getTickCounter();
                if (savedTick < 0) {
                    savedTick = 0;
                }
                this.timeCurrentOffset = savedTick - newTime;
            } else {
                // Detect jumps in world time (e.g. because of bed use on
                // Overworld) and reverse them for this world
                long diff = (newTime - this.preTickTime);
                if (diff > 1L) {
                    this.timeCurrentOffset -= diff - 1L;
                    this.saveTime();
                }
            }
            this.preTickTime = newTime;
            this.saveTCO = 0L;
        }

        if (this.shouldDisablePrecipitation()) {
            world1.getWorldInfo().setRainTime(0);
            world1.getWorldInfo().setRaining(false);
            world1.getWorldInfo().setThunderTime(0);
            world1.getWorldInfo().setThundering(false);
            world1.rainingStrength = 0.0F;
            world1.thunderingStrength = 0.0F;
        } else {
            this.updateWeatherOverride();
        }
    }

    /*
     * Override this to circumvent vanilla updateWeather()
     */
    protected void updateWeatherOverride() {
        super.updateWeather();
    }

    @Override
    public String getSaveFolder() {
        CelestialNode node = getCelestialNode();
        if (node != null) {
            LandableTrait land = node.getTrait(LandableTrait.class);
            if (land != null) {
                return "DIM" + land.getDimensionId();
            }
        }
        return "DIM" + this.getCelestialNode().getDimensionID();
    }

    @Override
    public boolean isGasPresent(EnumAtmosphericGas gas) {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        return trait != null && trait.isGasPresent(gas);
    }

    @Override
    public boolean hasNoAtmosphere() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        return trait == null || trait.hasNoGases();
    }

    @Override
    public boolean hasBreathableAtmosphere() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        return trait != null && trait.isBreathable();
    }

    @Override
    public boolean shouldDisablePrecipitation() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        return trait == null || !trait.hasPrecipitation();
    }

    @Override
    public float getSoundVolReductionAmount() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        float d = trait == null ? 0.0F : trait.getDensity();
        if (d <= 0.0F) {
            return 20.0F;
        }
        if (d > 5.0F) {
            return 0.2F;
        }
        return 1.0F / d;
    }

    @Override
    public double getMeteorFrequency() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        float d = trait == null ? 0.0F : trait.getDensity();
        if (d <= 0.0F) {
            return 5.0D;
        }
        return d * 100D;
    }

    @Override
    public float getThermalLevelModifier() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        return trait == null ? 0.0F : trait.getThermalLevel();
    }

    @Override
    public float getWindLevel() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        return trait == null ? 0.0F : trait.getWindLevel();
    }

    @Override
    public boolean shouldCorrodeArmor() {
        AtmosphereTrait trait = getAtmosphereTraitSafe();
        return trait != null && trait.isCorrosive();
    }

    @Override
    public boolean canBlockFreeze(@Nonnull BlockPos pos, boolean byWater) {
        // TODO: if block is water and world temperature is low, freeze
        return super.canBlockFreeze(pos, byWater);
    }

    @Override
    public boolean canDoLightning(@Nonnull Chunk chunk) {
        return !this.shouldDisablePrecipitation();
    }

    @Override
    public boolean canDoRainSnowIce(Chunk chunk) {
        return !this.shouldDisablePrecipitation();
    }

    @Override
    public float getSolarSize() {
        return 1.0F / this.getCelestialNode().getRelativeDistanceFromCenter().unScaledDistance();
    }

    @Override
    public float[] calcSunriseSunsetColors(float var1, float var2) {
        return this.hasSunset() ? super.calcSunriseSunsetColors(var1, var2) : null;
    }

    @Override
    public float calculateCelestialAngle(long par1, float par3) {
        par1 = this.getWorldTime();
        int j = (int) (par1 % this.getDayLength());
        float f1 = (j + par3) / this.getDayLength() - 0.25F;

        if (f1 < 0.0F) {
            ++f1;
        }

        if (f1 > 1.0F) {
            --f1;
        }

        float f2 = f1;
        f1 = 0.5F - MathHelper.cos(f1 * 3.1415927F) / 2.0F;
        return f2 + (f1 - f2) / 3.0F;
    }

    @SideOnly(Side.CLIENT)
    @Override
    @Nonnull
    public Vec3d getFogColor(float var1, float var2) {
        Vector3 fogColor = this.getFogColor();
        return new Vec3d(fogColor.floatX(), fogColor.floatY(), fogColor.floatZ());
    }

    @Override
    @Nonnull
    public Vec3d getSkyColor(@Nonnull Entity cameraEntity, float partialTicks) {
        Vector3 skyColor = this.getSkyColor();
        return new Vec3d(skyColor.floatX(), skyColor.floatY(), skyColor.floatZ());
    }

    /**
     * Do not override this.
     * <p>
     * Returns true on clients (to allow rendering of sky etc., maybe even
     * clouds). Returns false on servers (to disable Nether Portal mob spawning
     * and sleeping in beds).
     */
    @Override
    public boolean isSurfaceWorld() {
        World world1 = ((WorldProviderAccessor) this).getWorld();
        return world1 != null && world1.isRemote;
    }

    /**
     * This must normally return false, so that if the dimension is set for
     * 'static' loading it will not keep chunks around the dimension spawn
     * position permanently loaded. It is also needed to be false so that the
     * 'Force Overworld Respawn' setting in core.conf will work correctly - see
     * also WorldProviderS[ace.getRespawnDimension().
     * <p>
     * But: returning 'false' will cause beds to explode in this dimension. If
     * you want beds NOT to explode, you can override this, like in
     * WorldProviderMoon.
     */
    @Override
    public boolean canRespawnHere() {
        return false;
    }

    /**
     * Do NOT override this in your add-ons.
     * <p>
     * This controls whether the player will respawn in the space dimension or
     * the Overworld in accordance with the 'Force Overworld Respawn' setting on
     * core.conf.
     */
    @Override
    public int getRespawnDimension(@Nonnull EntityPlayerMP player) {
        return this.shouldForceRespawn() ? this.getDimension() : 0;
    }

    /**
     * If true, the player should respawn in this dimension upon death.
     * <p>
     * Obeying the 'Force Overworld Respawn' setting from core.conf is an
     * important protection for players are endlessly dying in a space
     * dimension: for example respawning in an airless environment with no
     * oxygen tanks and no oxygen machinery.
     */
    public boolean shouldForceRespawn() {
        return !ConfigManagerCore.general.forceEarthRespawn;
    }

    /**
     * If false (the default) then Nether Portals will have no function on this
     * world. Nether Portals can still be constructed, if the player can make
     * fire, they just won't do anything.
     *
     * @return True if Nether Portals should work like on the Overworld.
     */
    @Override
    public boolean netherPortalsOperational() {
        return false;
    }

    @Override
    public float getArrowGravity() {
        return config.arrowGravity();
    }

    // =========================================================================
    // Config-based virtual hooks — subclasses may override
    // =========================================================================

    /** @return the gravity multiplier. Default: from config. */
    @Override
    public float getGravity() {
        return config.gravity();
    }

    /** @return the fuel usage multiplier. Default: from config. */
    @Override
    public double getFuelUsageMultiplier() {
        return config.fuelUsageMultiplier();
    }

    /** @return the solar energy multiplier. Default: from config. */
    public double getSolarEnergyMultiplier() {
        return config.solarEnergyMultiplier();
    }

    /** @return the minimum rocket tier to reach this dimension. Default: from config. */
    @Override
    public boolean canSpaceshipTierPass(int tier) {
        return tier >= config.tierRequirement();
    }

    /** @return the fall damage modifier. Default: from config. */
    @Override
    public float getFallDamageModifier() {
        return config.fallDamageModifier();
    }

    /** @return the horizon Y level. Default: from config. */
    @Override
    public double getHorizon() {
        return config.horizon();
    }

    /** @return the average ground level. Default: from config. */
    @Override
    public int getAverageGroundLevel() {
        return config.averageGroundLevel();
    }

    /** @return whether the sky is colored. Default: from config. */
    @Override
    public boolean isSkyColored() {
        return config.skyColored();
    }

    @Override
    @Nonnull
    public IChunkGenerator createChunkGenerator() {
        try {
            Class<? extends IChunkGenerator> chunkProviderClass = this.getChunkProviderClass();

            Constructor<?>[] constructors = chunkProviderClass.getConstructors();
            World world1 = ((WorldProviderAccessor) this).getWorld();
            for (Constructor<?> constr : constructors) {
                if (Arrays.equals(constr.getParameterTypes(), new Object[]{World.class, long.class, boolean.class})) {
                    return (IChunkGenerator) constr.newInstance(world1, world1.getSeed(), world1.getWorldInfo().isMapFeaturesEnabled());
                }
                if (Arrays.equals(constr.getParameterTypes(), new Object[]{World.class, long.class})) {
                    return (IChunkGenerator) constr.newInstance(world1, world1.getSeed());
                } else if (constr.getParameterTypes().length == 0) {
                    return (IChunkGenerator) constr.newInstance();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    protected void init() {
        this.hasSkyLight = true;

        if (this.getBiomeProviderClass() != null) {
            try {
                Class<? extends BiomeProvider> biomeProviderClass = this.getBiomeProviderClass();

                Constructor<?>[] constructors = biomeProviderClass.getConstructors();
                World world1 = ((WorldProviderAccessor) this).getWorld();
                for (Constructor<?> constr : constructors) {
                    Class<?>[] params = constr.getParameterTypes();
                    if (params.length == 1 && params[0] == World.class) {
                        this.biomeProvider = (BiomeProvider) constr.newInstance(world1);
                        break;
                    } else if (params.length == 1 && params[0] == CelestialNode.class) {
                        this.biomeProvider = (BiomeProvider) constr.newInstance(this.getCelestialNode());
                        break;
                    } else if (params.length == 0) {
                        this.biomeProvider = (BiomeProvider) constr.newInstance();
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (this.biomeProvider == null) {
            this.biomeProvider = new BiomeProviderDefault(this.getCelestialNode());
        }
    }

    @Override
    @Nonnull
    public BiomeProvider getBiomeProvider() {
        return biomeProvider;
    }

    @Override
    public boolean shouldMapSpin(@Nonnull String entity, double x, double y, double z) {
        return false;
    }

    @Override
    public long getWorldTime() {
        if (JavaUtil.instance.isCalledBy(CommandTime.class)) {
            this.saveTCO = this.timeCurrentOffset;
        }
        return ((WorldProviderAccessor) this).getWorld().getWorldInfo().getWorldTime() + this.timeCurrentOffset;
    }

    // Work around vanilla feature: worlds which are not the Overworld cannot
    // change the time, as the worldInfo is a DerivedWorldInfo
    // Therefore each Galacticraft dimension maintains its own timeCurrentOffset
    @Override
    public void setWorldTime(long time) {
        World world1 = ((WorldProviderAccessor) this).getWorld();
        world1.getWorldInfo().setWorldTime(time);
        if (!world1.isRemote) {
            if (JavaUtil.instance.isCalledBy(CommandTime.class)) {
                this.timeCurrentOffset = this.saveTCO;
                this.saveTime();
                this.preTickTime = time;
            } else {
                long newTCO = time - world1.getWorldInfo().getWorldTime();
                long diff = newTCO - this.timeCurrentOffset;
                if (diff > 1L || diff < -1L) {
                    this.timeCurrentOffset = newTCO;
                    this.saveTime();
                    this.preTickTime = time;
                }
            }
            this.saveTCO = 0;
        }
    }

    /**
     * Adjust time offset on Galacticraft worlds when the Overworld time jumps,
     * and you don't want the time on all the other Galacticraft worlds to jump
     * also - see WorldUtilMisc.setNextMorning() for example
     */
    public void adjustTimeOffset(long diff) {
        if (diff != 0L) {
            this.timeCurrentOffset -= diff;
            this.preTickTime += diff;
            this.saveTime();
        }
    }

    public void adjustTime(long newTime) {
        long diff = newTime - this.preTickTime;
        if (diff != 0L) {
            this.timeCurrentOffset -= diff;
            this.preTickTime = newTime;
            this.saveTime();
        }
    }

    /**
     * Save this world's custom time (from timeCurrentOffset) into this world's
     * villages.dat :)
     */
    private void saveTime() {
        VillageCollection vc = ((WorldProviderAccessor) this).getWorld().villageCollection;
        ((VillageCollectionAccessor) vc).setTickCounter((int) (this.getWorldTime()));
        vc.markDirty();
    }
}
