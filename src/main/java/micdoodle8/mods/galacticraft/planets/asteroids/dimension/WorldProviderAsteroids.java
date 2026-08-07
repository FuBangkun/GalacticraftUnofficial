/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.dimension;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderConfig;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.ISolarLevel;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.mixin.WorldProviderAccessor;
import micdoodle8.mods.galacticraft.planets.PlanetsDimensions;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.world.gen.ChunkProviderAsteroids;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TreeMap;

public class WorldProviderAsteroids extends WorldProviderSpace implements ISolarLevel {

    // Used to list asteroid centers to external code that needs to know them
    private final HashSet<AsteroidData> asteroids = new HashSet<>();
    private boolean dataNotLoaded = true;
    private AsteroidSaveData datafile;
    private double solarMultiplier = -1D;

    public WorldProviderAsteroids() {
        super(new WorldProviderConfig(
            new Vector3(0, 0, 0),     // fogColor
            new Vector3(0, 0, 0),     // skyColor
            false,                     // hasSunset
            0L,                        // dayLength (always "night")
            0.072F,                    // gravity
            0.9D,                      // fuelUsageMultiplier
            -1D,                       // solarEnergyMultiplier (computed)
            3,                         // tierRequirement
            0.1F,                      // fallDamageModifier
            0.002F,                    // arrowGravity
            44.0D,                     // horizon
            96,                        // averageGroundLevel
            false,                     // skyColored
            0.75F                      // starBrightnessMul
        ));
    }

    @Override
    public CelestialNode getCelestialNode() {
        return AsteroidsModule.nodeAsteroids;
    }

    @Override
    public boolean isDaytime() {
        return true;
    }

    @Override
    public Class<? extends IChunkGenerator> getChunkProviderClass() {
        return ChunkProviderAsteroids.class;
    }

    @Override
    public float calculateCelestialAngle(long par1, float par3) {
        return 0.25F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarBrightness(float par1) {
        return 1.0F;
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
    public double getMeteorFrequency() {
        return 10.0D;
    }

    public void addAsteroid(int x, int y, int z, int size, int core) {
        AsteroidData coords = new AsteroidData(x, y, z, size, core);
        if (!this.asteroids.contains(coords)) {
            if (this.dataNotLoaded) {
                this.loadAsteroidSavedData();
            }
            if (!this.asteroids.contains(coords)) {
                this.addToNBT(this.datafile.datacompound, coords);
                this.asteroids.add(coords);
            }
        }
    }

    public void removeAsteroid(int x, int y, int z) {
        AsteroidData coords = new AsteroidData(x, y, z);
        if (this.asteroids.contains(coords)) {
            this.asteroids.remove(coords);

            if (this.dataNotLoaded) {
                this.loadAsteroidSavedData();
            }
            this.writeToNBT(this.datafile.datacompound);
        }
    }

    private void loadAsteroidSavedData() {
        World world1 = ((WorldProviderAccessor) this).getWorld();
        this.datafile = (AsteroidSaveData) world1.loadData(AsteroidSaveData.class, AsteroidSaveData.saveDataID);

        if (this.datafile == null) {
            this.datafile = new AsteroidSaveData("");
            world1.setData(AsteroidSaveData.saveDataID, this.datafile);
            this.writeToNBT(this.datafile.datacompound);
        } else {
            this.readFromNBT(this.datafile.datacompound);
        }

        this.dataNotLoaded = false;
    }

    private void readFromNBT(NBTTagCompound nbt) {
        NBTTagList coordList = nbt.getTagList("coords", 10);
        if (coordList.tagCount() > 0) {
            for (int j = 0; j < coordList.tagCount(); j++) {
                NBTTagCompound tag1 = coordList.getCompoundTagAt(j);

                if (tag1 != null) {
                    this.asteroids.add(AsteroidData.readFromNBT(tag1));
                }
            }
        }
    }

    private void writeToNBT(NBTTagCompound nbt) {
        NBTTagList coordList = new NBTTagList();
        for (AsteroidData coords : this.asteroids) {
            NBTTagCompound tag = new NBTTagCompound();
            coords.writeToNBT(tag);
            coordList.appendTag(tag);
        }
        nbt.setTag("coords", coordList);
        this.datafile.markDirty();
    }

    private void addToNBT(NBTTagCompound nbt, AsteroidData coords) {
        NBTTagList coordList = nbt.getTagList("coords", 10);
        NBTTagCompound tag = new NBTTagCompound();
        coords.writeToNBT(tag);
        coordList.appendTag(tag);
        nbt.setTag("coords", coordList);
        this.datafile.markDirty();
    }

    public boolean checkHasAsteroids() {
        if (this.dataNotLoaded) {
            this.loadAsteroidSavedData();
        }

        return !this.asteroids.isEmpty();
    }

    public BlockVec3 getClosestAsteroidXZ(int x, int y, int z, boolean mark) {
        if (!this.checkHasAsteroids()) {
            return null;
        }

        BlockVec3 result = null;
        AsteroidData resultRoid = null;
        int lowestDistance = Integer.MAX_VALUE;

        for (AsteroidData test : this.asteroids) {
            if (mark && (test.sizeAndLandedFlag & 128) > 0) {
                continue;
            }

            int dx = x - test.centre.x;
            int dz = z - test.centre.z;
            int a = dx * dx + dz * dz;
            if (a < lowestDistance) {
                lowestDistance = a;
                result = test.centre;
                resultRoid = test;
            }
        }

        if (result == null) {
            return null;
        }

        if (mark) {
            resultRoid.sizeAndLandedFlag |= 128;
            this.writeToNBT(this.datafile.datacompound);
        }
        result = result.clone();
        result.sideDoneBits = resultRoid.sizeAndLandedFlag & 127;
        return result;
    }

    public ArrayList<BlockVec3> getClosestAsteroidsXZ(int x, int y, int z, int facing, int count) {
        if (!this.checkHasAsteroids()) {
            return null;
        }

        TreeMap<Integer, BlockVec3> targets = new TreeMap<>();

        for (AsteroidData roid : this.asteroids) {
            BlockVec3 test = roid.centre;
            switch (facing) {
                case 2 -> {
                    if (z - 16 < test.z) {
                        continue;
                    }
                }
                case 3 -> {
                    if (z + 16 > test.z) {
                        continue;
                    }
                }
                case 4 -> {
                    if (x - 16 < test.x) {
                        continue;
                    }
                }
                case 5 -> {
                    if (x + 16 > test.x) {
                        continue;
                    }
                }
            }
            int dx = x - test.x;
            int dz = z - test.z;
            int a = dx * dx + dz * dz;
            if (a < 262144) {
                targets.put(a, test);
            }
        }

        int max = Math.max(count, targets.size());
        if (max == 0) {
            return null;
        }

        ArrayList<BlockVec3> returnValues = new ArrayList<>();
        int i = 0;
        int offset = EntityAstroMiner.MINE_LENGTH_AST / 2;
        for (BlockVec3 target : targets.values()) {
            BlockVec3 coords = target.clone();
            Galacticraft.LOGGER.debug("Found nearby asteroid at {}", target);
            switch (facing) {
                case 2 -> coords.z += offset;
                case 3 -> coords.z -= offset;
                case 4 -> coords.x += offset;
                case 5 -> coords.x -= offset;
            }
            returnValues.add(coords);
            if (++i >= count) {
                break;
            }
        }

        return returnValues;
    }

    @Override
    public int getActualHeight() {
        return 256;
    }

    @Override
    protected void init() {
        super.init();
        this.nether = true;
    }

    @Override
    public double getSolarEnergyMultiplier() {
        if (this.solarMultiplier < 0D) {
            double s = this.getSolarSize();
            this.solarMultiplier = s * s * s * ConfigManagerCore.difficulty.spaceStationEnergyScalar;
        }
        return this.solarMultiplier;
    }

    @Override
    @Nonnull
    public DimensionType getDimensionType() {
        return PlanetsDimensions.ASTEROIDS;
    }

    @Override
    public boolean hasSkyLight() {
        return false;
    }

    @Override
    public List<Block> getSurfaceBlocks() {
        return null;
    }

    private static class AsteroidData {

        protected BlockVec3 centre;
        protected int sizeAndLandedFlag = 15;
        protected int coreAndSpawnedFlag = -2;

        public AsteroidData(int x, int y, int z) {
            this.centre = new BlockVec3(x, y, z);
        }

        public AsteroidData(int x, int y, int z, int size, int core) {
            this.centre = new BlockVec3(x, y, z);
            this.sizeAndLandedFlag = size;
            this.coreAndSpawnedFlag = core;
        }

        public AsteroidData(BlockVec3 bv) {
            this.centre = bv;
        }

        public static AsteroidData readFromNBT(NBTTagCompound tag) {
            BlockVec3 tempVector = new BlockVec3();
            tempVector.x = tag.getInteger("x");
            tempVector.y = tag.getInteger("y");
            tempVector.z = tag.getInteger("z");

            AsteroidData roid = new AsteroidData(tempVector);
            if (tag.hasKey("coreAndFlag")) {
                roid.coreAndSpawnedFlag = tag.getInteger("coreAndFlag");
            }
            if (tag.hasKey("sizeAndFlag")) {
                roid.sizeAndLandedFlag = tag.getInteger("sizeAndFlag");
            }

            return roid;
        }

        @Override
        public int hashCode() {
            return this.centre != null ? this.centre.hashCode() : 0;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof AsteroidData that) {
                return this.centre.x == that.centre.x && this.centre.y == that.centre.y && this.centre.z == that.centre.z;
            }
            if (o instanceof BlockVec3 vector) {
                return this.centre.x == vector.x && this.centre.y == vector.y && this.centre.z == vector.z;
            }
            return false;
        }

        public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            tag.setInteger("x", this.centre.x);
            tag.setInteger("y", this.centre.y);
            tag.setInteger("z", this.centre.z);
            tag.setInteger("coreAndFlag", this.coreAndSpawnedFlag);
            tag.setInteger("sizeAndFlag", this.sizeAndLandedFlag);
            return tag;
        }
    }
}
