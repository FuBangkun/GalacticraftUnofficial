/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.entities;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityTier3Rocket extends EntityTieredRocket {
    public EntityTier3Rocket(World par1World) {
        super(par1World);
        this.setSize(1.8F, 6F);
    }

    public EntityTier3Rocket(World par1World, double par2, double par4, double par6, EnumRocketType rocketType) {
        super(par1World, par2, par4, par6);
        this.rocketType = rocketType;
        this.stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
    }

    public EntityTier3Rocket(World par1World, double par2, double par4, double par6, boolean reversed, EnumRocketType rocketType, NonNullList<ItemStack> inv) {
        this(par1World, par2, par4, par6, rocketType);
        this.stacks = inv;
    }

    @Override
    public double getYOffset() {
        return 1.5F;
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(AsteroidsItems.tier3Rocket, 1, this.rocketType.getIndex());
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    @Override
    public double getMountedYOffset() {
        return 1.75D;
    }

    @Override
    public float getRotateOffset() {
        return 1.5F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        int particleChance = (this.timeUntilLaunch >= 100) ? Math.abs(this.timeUntilLaunch / 100) : 1;

        if ((this.getLaunched() || (this.launchPhase == EnumLaunchPhase.IGNITED.ordinal() && this.rand.nextInt(particleChance) == 0))
                && !ConfigManagerCore.client.disableSpaceshipParticles && this.hasValidFuel()) {
            if (this.world.isRemote) {
                this.spawnParticles(this.getLaunched());
            }
        }

        this.applyThrust();

        if (!this.hasValidFuel() && this.getLaunched() && !this.world.isRemote) {
            double dropFactor = Math.abs(Math.sin(this.timeSinceLaunch / 1000.0D)) / 10.0D;
            if (dropFactor != 0.0D) {
                this.motionY -= dropFactor / 2.0D;
            }
        }
    }

    @Override
    public RocketPropulsion getPropulsion() {
        return new RocketPropulsion(1.4D, 2.0D, 2.5D, 2);
    }

    @Override
    public Item getRocketItem() {
        return AsteroidsItems.tier3Rocket;
    }

    @Override
    protected void spawnParticles(boolean launched) {
        if (this.isDead) {
            return;
        }

        double sinPitch = Math.sin(this.rotationPitch / Constants.RADIANS_TO_DEGREES_D);
        double x1 = 3.2D * Math.cos(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double z1 = 3.2D * Math.sin(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double y1 = 3.2D * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);

        if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null) {
            double modifier = Math.max(this.posY - this.targetVec.getY(), 180.0D);
            x1 *= modifier / 200.0D;
            y1 *= Math.min(modifier / 200.0D, 2.5D);
            z1 *= modifier / 200.0D;
        }

        double y2 = this.prevPosY + (this.posY - this.prevPosY) + y1 - 0.75D * this.motionY + 0.9D;
        double x2 = this.posX + x1 + this.motionX;
        double z2 = this.posZ + z1 + this.motionZ;

        double mvx = x1 + this.motionX;
        double mvy = y1 + this.motionY;
        double mvz = z1 + this.motionZ;

        // 4 rotated directions (T3 chevron pattern) — compute offsets directly
        double rot = 315 - this.rotationYaw;
        double c = Math.cos(rot * Constants.RADIANS_TO_DEGREES_D);
        double s = Math.sin(rot * Constants.RADIANS_TO_DEGREES_D);

        // d1 = (y1*0.1, -x1*0.1, z1*0.1) rotated
        double d1x = (y1 * 0.1D) * c - (-x1 * 0.1D) * s;
        double d1y = (-x1 * 0.1D) * c + (y1 * 0.1D) * s;
        double d1z = z1 * 0.1D;

        // d2 = (x1*0.1, -z1*0.1, y1*0.1) rotated
        double d2x = (x1 * 0.1D) * c - (-z1 * 0.1D) * s;
        double d2y = (-z1 * 0.1D) * c + (x1 * 0.1D) * s;
        double d2z = y1 * 0.1D;

        // d3 = (-y1*0.1, x1*0.1, z1*0.1) rotated
        double d3x = (-y1 * 0.1D) * c - (x1 * 0.1D) * s;
        double d3y = (x1 * 0.1D) * c + (-y1 * 0.1D) * s;
        double d3z = z1 * 0.1D;

        // d4 = (x1*0.1, z1*0.1, -y1*0.1) rotated
        double d4x = (x1 * 0.1D) * c - (z1 * 0.1D) * s;
        double d4y = (z1 * 0.1D) * c + (x1 * 0.1D) * s;
        double d4z = -y1 * 0.1D;

        this.makeFlame(x2 + d1x, y2 + d1y, z2 + d1z, mvx, mvy, mvz, launched);
        this.makeFlame(x2 + d2x, y2 + d2y, z2 + d2z, mvx, mvy, mvz, launched);
        this.makeFlame(x2 + d3x, y2 + d3y, z2 + d3z, mvx, mvy, mvz, launched);
        this.makeFlame(x2 + d4x, y2 + d4y, z2 + d4z, mvx, mvy, mvz, launched);
    }

    /**
     * Spawns the 9-particle flame pattern at a rotated nozzle position.
     * Uses spawnFlameFast (0 GC) and loops for the offset patterns.
     *
     * @param x2        base X position (already rotated)
     * @param y2        base Y position
     * @param z2        base Z position
     * @param mvx       motion X
     * @param mvy       motion Y
     * @param mvz       motion Z
     * @param isLaunched true if launched phase
     */
    private void makeFlame(double x2, double y2, double z2, double mvx, double mvy, double mvz, boolean isLaunched) {
        if (isLaunched) {
            String flame = "launchFlameLaunched";
            // 4 corners with random jitter
            for (double ox : new double[]{0.4, -0.4}) {
                for (double oz : new double[]{0.4, -0.4}) {
                    this.spawnFlameFast(flame,
                            x2 + ox + this.rand.nextDouble() / 10D * (ox > 0 ? -1 : 1),
                            y2,
                            z2 + oz + this.rand.nextDouble() / 10D * (oz > 0 ? -1 : 1),
                            mvx, mvy, mvz, EMPTY_RIDER);
                }
            }
            // center + 4 cardinal
            this.spawnFlameFast(flame, x2, y2, z2, mvx, mvy, mvz, EMPTY_RIDER);
            this.spawnFlameFast(flame, x2 + 0.4, y2, z2, mvx, mvy, mvz, EMPTY_RIDER);
            this.spawnFlameFast(flame, x2 - 0.4, y2, z2, mvx, mvy, mvz, EMPTY_RIDER);
            this.spawnFlameFast(flame, x2, y2, z2 + 0.4, mvx, mvy, mvz, EMPTY_RIDER);
            this.spawnFlameFast(flame, x2, y2, z2 - 0.4, mvx, mvy, mvz, EMPTY_RIDER);
            return;
        }

        if (this.ticksExisted % 2 == 0) {
            return;
        }

        // Idle: 4 corners with directional motion offset
        y2 += 1.6D;
        String flame = "launchFlameIdle";
        for (double ox : new double[]{0.4, -0.4}) {
            for (double oz : new double[]{0.4, -0.4}) {
                this.spawnFlameFast(flame,
                        x2 + ox + this.rand.nextDouble() / 10D * (ox > 0 ? -1 : 1),
                        y2,
                        z2 + oz + this.rand.nextDouble() / 10D * (oz > 0 ? -1 : 1),
                        mvx + 0.1D * Math.signum(ox) + this.rand.nextDouble() / 10D * (ox > 0 ? 1 : -1),
                        mvy - 0.3D,
                        mvz + 0.1D * Math.signum(oz) + this.rand.nextDouble() / 10D * (oz > 0 ? 1 : -1),
                        EMPTY_RIDER);
            }
        }
        // 4 cardinal with 0.3 motion offset
        this.spawnFlameFast(flame, x2 + 0.4, y2, z2, mvx + 0.3D, mvy - 0.3D, mvz, EMPTY_RIDER);
        this.spawnFlameFast(flame, x2 - 0.4, y2, z2, mvx - 0.3D, mvy - 0.3D, mvz, EMPTY_RIDER);
        this.spawnFlameFast(flame, x2, y2, z2 + 0.4, mvx, mvy - 0.3D, mvz + 0.3D, EMPTY_RIDER);
        this.spawnFlameFast(flame, x2, y2, z2 - 0.4, mvx, mvy - 0.3D, mvz - 0.3D, EMPTY_RIDER);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound par1NBTTagCompound) {
        super.writeEntityToNBT(par1NBTTagCompound);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound par1NBTTagCompound) {
        super.readEntityFromNBT(par1NBTTagCompound);
    }

    @Override
    public int getRocketTier() {
        return 3;
    }

    @Override
    public int getFuelTankCapacity() {
        return 1500;
    }

    @Override
    public int getPreLaunchWait() {
        return 400;
    }

    @Override
    public float getCameraZoom() {
        return 15.0F;
    }

    @Override
    public boolean defaultThirdPerson() {
        return true;
    }

    @Override
    public float getRenderOffsetY() {
        return -1F;
    }
}