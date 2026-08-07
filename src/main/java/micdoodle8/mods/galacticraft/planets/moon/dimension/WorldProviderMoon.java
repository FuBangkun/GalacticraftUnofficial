/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.dimension;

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
import micdoodle8.mods.galacticraft.planets.moon.MoonBlocks;
import micdoodle8.mods.galacticraft.planets.moon.MoonModule;
import micdoodle8.mods.galacticraft.planets.moon.world.gen.ChunkProviderMoon;
import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DimensionType;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.LinkedList;
import java.util.List;

public class WorldProviderMoon extends WorldProviderSpace implements IGalacticraftWorldProvider, ISolarLevel {

    public WorldProviderMoon() {
        super(new WorldProviderConfig(
            new Vector3(0, 0, 0),     // fogColor
            new Vector3(0, 0, 0),     // skyColor
            false,                     // hasSunset
            192000L,                   // dayLength
            0.062F,                    // gravity
            0.7D,                      // fuelUsageMultiplier
            1.4D,                      // solarEnergyMultiplier
            1,                         // tierRequirement
            0.18F,                     // fallDamageModifier
            0.005F,                    // arrowGravity
            44.0D,                     // horizon
            68,                        // averageGroundLevel
            false,                     // skyColored
            0.5F                       // starBrightnessMul
        ));
    }

    @Override
    @Nonnull
    public DimensionType getDimensionType() {
        return PlanetsDimensions.MOON;
    }

    @Override
    public Class<? extends IChunkGenerator> getChunkProviderClass() {
        return ChunkProviderMoon.class;
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarBrightness(float par1) {
        final float var2 = ((WorldProviderAccessor) this).getWorld().getCelestialAngle(par1);
        float var3 = 1.0F - (MathHelper.cos(var2 * Constants.twoPI) * 2.0F + 0.25F);

        var3 = Math.clamp(var3, 0.0F, 1.0F);
        return var3 * var3 * 0.5F + 0.3F;
    }

    @Override
    public boolean canCoordinateBeSpawn(int var1, int var2) {
        return true;
    }

    // Overriding so that beds do not explode on Moon
    @Override
    public boolean canRespawnHere() {
        if (EventHandlerGC.bedActivated) {
            EventHandlerGC.bedActivated = false;
            return true;
        }
        return false;
    }

    @Override
    public CelestialNode getCelestialNode() {
        return MoonModule.nodeMoon;
    }

    @Override
    public List<Block> getSurfaceBlocks() {
        List<Block> list = new LinkedList<>();
        list.add(MoonBlocks.blockMoon);
        return list;
    }
}
