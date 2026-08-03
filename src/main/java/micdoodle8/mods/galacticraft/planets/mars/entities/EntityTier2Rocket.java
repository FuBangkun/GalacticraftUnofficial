/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityTier2Rocket extends EntityTieredRocket {

    public EntityTier2Rocket(World par1World) {
        super(par1World);
        this.setSize(1.2F, 4.5F);
    }

    public EntityTier2Rocket(World par1World, double par2, double par4, double par6, EnumRocketType rocketType) {
        super(par1World, par2, par4, par6);
        this.rocketType = rocketType;
        this.stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
        this.setSize(1.2F, 4.5F);
    }

    public EntityTier2Rocket(World par1World, double par2, double par4, double par6, boolean reversed, EnumRocketType rocketType, NonNullList<ItemStack> inv) {
        this(par1World, par2, par4, par6, rocketType);
        this.stacks = inv;
    }

    @Override
    public double getYOffset() {
        return 1.5F;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(MarsItems.rocketMars, 1, this.rocketType.getIndex());
    }

    @Override
    public double getMountedYOffset() {
        return 1.6D;
    }

    @Override
    public float getRotateOffset() {
        return 1.25F;
    }

    @Override
    public double getOnPadYOffset() {
        return -0.2D;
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
        return new RocketPropulsion(1.2D, 1.8D, 2.0D, 2);
    }

    @Override
    public Item getRocketItem() {
        return MarsItems.rocketMars;
    }

    @Override
    protected void spawnParticles(boolean launched) {
        if (this.isDead) {
            return;
        }

        double yOffset = !this.getLaunched() ? 2.5D : 1.0D;

        if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null) {
            double modifier = Math.clamp(this.posY - this.targetVec.getY(), 80.0D, 200.0D);
            double adjustedScalar = 2.9D * modifier / 100.0D;
            this.spawnBaseFlames(adjustedScalar, yOffset, launched);
        } else {
            this.spawnBaseFlames(2.9D, yOffset, launched);
        }

        if (this.ticksExisted % 2 == 0 && !this.getLaunched()) {
            return;
        }

        // T2-specific: large flame ball tail (16 additional particles)
        this.spawnFlameBallTail(yOffset, launched);
    }

    /**
     * T2-unique large flame ball tail — 16 additional flame particles forming a larger plume.
     * Uses spawnFlameFast (0 GC) and loops for the offset patterns.
     */
    private void spawnFlameBallTail(double yOffset, boolean launched) {
        double sinPitch = Math.sin(this.rotationPitch / Constants.RADIANS_TO_DEGREES_D);
        double x1 = 2.9D * Math.cos(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double z1 = 2.9D * Math.sin(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double y1 = 2.9D * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);

        double y = this.prevPosY + (this.posY - this.prevPosY) + y1 - this.motionY + yOffset;
        double x2 = this.posX + x1 - this.motionX;
        double z2 = this.posZ + z1 - this.motionZ;
        double x3 = x2 + x1 / 2.0D;
        double y3 = y + y1 / 2.0D;
        double z3 = z2 + z1 / 2.0D;

        String flame = launched ? "launchFlameLaunched" : "launchFlameIdle";
        double my = y1; // motionVec.y

        double a = 4.0D;
        double bx = x1 + 0.5D / a;
        double bz = z1 + 0.5D / a;

        // Inner ring: 4 corners at y3 ± 0.4, with 0.2 offset and 1/6 random jitter
        for (double oy : new double[]{0.4, -0.4}) {
            for (double ox : new double[]{0.2, -0.2}) {
                for (double oz : new double[]{0.2, -0.2}) {
                    this.spawnFlameFast(flame,
                            x3 + ox + this.rand.nextDouble() / 6D * (ox > 0 ? -1 : 1),
                            y3 + oy,
                            z3 + oz + this.rand.nextDouble() / 6D * (oz > 0 ? -1 : 1),
                            bx - this.rand.nextDouble() / a, my, bz - this.rand.nextDouble() / a,
                            EMPTY_RIDER);
                }
            }
        }

        // Outer ring: 4 edges at y3, with 0.7 offset and 1/8 random jitter
        for (double ox : new double[]{0.7, -0.7}) {
            for (double oz : new double[]{0.7, -0.7}) {
                this.spawnFlameFast(flame,
                        x3 + ox + this.rand.nextDouble() / 8D * (ox > 0 ? -1 : 1),
                        y3,
                        z3 + oz + this.rand.nextDouble() / 8D * (oz > 0 ? -1 : 1),
                        bx - this.rand.nextDouble() / a, my, bz - this.rand.nextDouble() / a,
                        EMPTY_RIDER);
            }
        }

        // 4 axial particles (along x and z axes at 0.7)
        this.spawnFlameFast(flame, x3 + 0.7 - this.rand.nextDouble() / 8D, y3, z3 - this.rand.nextDouble() / 8D,
                bx - this.rand.nextDouble() / a, my, bz - this.rand.nextDouble() / a, EMPTY_RIDER);
        this.spawnFlameFast(flame, x3 - 0.7 + this.rand.nextDouble() / 8D, y3, z3 - this.rand.nextDouble() / 8D,
                bx - this.rand.nextDouble() / a, my, bz - this.rand.nextDouble() / a, EMPTY_RIDER);
        this.spawnFlameFast(flame, x3 + this.rand.nextDouble() / 8D, y3, z3 + 0.7 + this.rand.nextDouble() / 8D,
                bx - this.rand.nextDouble() / a, my, bz - this.rand.nextDouble() / a, EMPTY_RIDER);
        this.spawnFlameFast(flame, x3 - this.rand.nextDouble() / 8D, y3, z3 - 0.7 + this.rand.nextDouble() / 8D,
                bx - this.rand.nextDouble() / a, my, bz - this.rand.nextDouble() / a, EMPTY_RIDER);

        // Blue flame auxiliary particles (4 cardinal directions at 0.8)
        for (double d : new double[]{-0.8, 0.8}) {
            this.spawnFlameFast("blueflame", x2 + d, y, z2, x1, y1, z1, EMPTY_RIDER);
            this.spawnFlameFast("blueflame", x2, y, z2 + d, x1, y1, z1, EMPTY_RIDER);
        }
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
        return 2;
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
        return -0.1F;
    }
}