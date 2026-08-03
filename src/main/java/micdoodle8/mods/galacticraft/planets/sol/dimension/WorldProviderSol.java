package micdoodle8.mods.galacticraft.planets.sol.dimension;

import com.google.common.collect.Lists;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.api.util.GalacticraftDimensionUtil;
import micdoodle8.mods.galacticraft.planets.sol.SolBlocks;
import micdoodle8.mods.galacticraft.planets.sol.SolModule;
import micdoodle8.mods.galacticraft.planets.sol.helper.SolHelper;
import micdoodle8.mods.galacticraft.planets.sol.world.gen.ChunkProviderSol;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.gen.IChunkGenerator;

import java.util.List;
import java.util.Objects;

public class WorldProviderSol extends WorldProviderSpace {
    private static final float GRAVITY = (float) SolHelper.realGravityToGCGravity(28.0);

    @Nonnull
    @Override
    public DimensionType getDimensionType() {
        return Objects.requireNonNull(GalacticraftDimensionUtil.getDimensionTypeById(this.getDimension()), "Star dimension type is not registered for dimension " + this.getDimension());
    }

    @Override
    public Vector3 getFogColor() {
        return new Vector3(1.0f, 0.647f, 0.0f);
    }

    @Override
    public Vector3 getSkyColor() {
        return new Vector3(0.0f, 0.0f, 0.0f);
    }

    @Override
    public boolean hasSunset() {
        return false;
    }

    @Override
    public long getDayLength() {
        return 588000L;
    }

    @Override
    public Class<? extends IChunkGenerator> getChunkProviderClass() {
        return ChunkProviderSol.class;
    }

    @Override
    public float getGravity() {
        return GRAVITY;
    }

    @Override
    public double getFuelUsageMultiplier() {
        return 0;
    }

    @Override
    public boolean canSpaceshipTierPass(int tier) {
        return tier > 2;
    }

    @Override
    public float getFallDamageModifier() {
        return 0;
    }

    @Override
    public CelestialNode getCelestialBody() {
        return SolModule.nodeSun;
    }

    @Override
    public CelestialNode getCelestialNode() {
        return SolModule.nodeSun;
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