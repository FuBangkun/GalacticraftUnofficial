/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.entities;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.moon.MoonItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import java.util.List;

public class EntityTier1Rocket extends EntityTieredRocket {
    public EntityTier1Rocket(World par1World) {
        super(par1World);
        this.setSize(1.2F, 3.5F);
    }

    public EntityTier1Rocket(World par1World, double par2, double par4, double par6, EnumRocketType rocketType) {
        super(par1World, par2, par4, par6);
        this.rocketType = rocketType;
        this.stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
        this.setSize(1.2F, 3.5F);
    }

    @Override
    public double getMountedYOffset() {
        return 0.3D;
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(MoonItems.rocketTier1, 1, this.rocketType.getIndex());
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

        if (this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal() && this.hasValidFuel()) {
            if (this.launchPhase == EnumLaunchPhase.LAUNCHED.ordinal()) {
                double speedProgress = this.timeSinceLaunch / 150.0D;

                if (this.world.provider instanceof IGalacticraftWorldProvider gcProvider && gcProvider.hasNoAtmosphere()) {
                    speedProgress = Math.min(speedProgress * 1.2D, 1.6D);
                } else {
                    speedProgress = Math.min(speedProgress, 1.0D);
                }

                if (speedProgress != 0.0D) {
                    this.motionY = -speedProgress * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);
                }
            } else {
                this.motionY -= 0.008D;
            }

            double multiplier = 1.0D;
            if (this.world.provider instanceof IGalacticraftWorldProvider gcProvider) {
                multiplier = gcProvider.getFuelUsageMultiplier();
                if (multiplier <= 0) {
                    multiplier = 1.0D;
                }
            }

            int fuelInterval = Math.max(1, MathHelper.floor(3.0D / multiplier));
            if (this.timeSinceLaunch % fuelInterval == 0) {
                this.removeFuel(1);
                if (!this.hasValidFuel()) {
                    this.stopRocketSound();
                }
            }
        } else if (!this.hasValidFuel() && this.getLaunched() && !this.world.isRemote) {
            double dropFactor = Math.abs(Math.sin(this.timeSinceLaunch / 1000.0D)) / 10.0D;
            if (dropFactor != 0.0D) {
                this.motionY -= dropFactor / 2.0D;
            }
        }
    }

    @Override
    public void onTeleport(EntityPlayerMP player) {
        var playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerBase != null) {
            var stats = GCPlayerStats.get(player);
            if (stats != null) {
                if (this.stacks == null || this.stacks.isEmpty()) {
                    stats.setRocketStacks(NonNullList.withSize(2, ItemStack.EMPTY));
                } else {
                    stats.setRocketStacks(this.stacks);
                }

                stats.setRocketType(this.rocketType.getIndex());
                stats.setRocketItem(MoonItems.rocketTier1);
                stats.setFuelLevel(this.fuelTank.getFluidAmount());
            }
        }
    }

    protected void spawnParticles(boolean launched) {
        if (this.isDead) {
            return;
        }

        double sinPitch = Math.sin(this.rotationPitch / Constants.RADIANS_TO_DEGREES_D);
        double x1 = 2.0D * Math.cos(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double z1 = 2.0D * Math.sin(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double y1 = 2.0D * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);

        if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null) {
            // 使用 Java 21+ Math.clamp 标准 API
            double modifier = Math.clamp(this.posY - this.targetVec.getY(), 120.0D, 300.0D);
            x1 *= modifier / 100.0D;
            y1 *= modifier / 100.0D;
            z1 *= modifier / 100.0D;
        }

        double y = this.prevPosY + (this.posY - this.prevPosY) + y1 - this.motionY + 1.2D;
        double x2 = this.posX + x1 - this.motionX;
        double z2 = this.posZ + z1 - this.motionZ;

        EntityLivingBase riddenByEntity = (!this.getPassengers().isEmpty() && this.getPassengers().getFirst() instanceof EntityLivingBase living) ? living : null;

        if (this.getLaunched()) {
            var motionVec = new Vector3(x1, y1, z1);
            Object[] rider = { riddenByEntity };
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4 - this.rand.nextDouble() / 10D, y, z2 + 0.4 - this.rand.nextDouble() / 10D), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4 + this.rand.nextDouble() / 10D, y, z2 + 0.4 - this.rand.nextDouble() / 10D), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4 + this.rand.nextDouble() / 10D, y, z2 - 0.4 - this.rand.nextDouble() / 10D), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4 - this.rand.nextDouble() / 10D, y, z2 - 0.4 + this.rand.nextDouble() / 10D), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y, z2), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4, y, z2), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4, y, z2), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y, z2 + 0.4D), motionVec, rider);
            Galacticraft.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y, z2 - 0.4D), motionVec, rider);
        } else if (this.ticksExisted % 2 == 0) {
            Object[] rider = { riddenByEntity };
            y += 0.6D;
            Galacticraft.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 + 0.4 - this.rand.nextDouble() / 10D, y, z2 + 0.4 - this.rand.nextDouble() / 10D),
                    new Vector3(this.rand.nextDouble() / 2.0 - 0.25, 0.0, this.rand.nextDouble() / 2.0 - 0.25), rider);
            Galacticraft.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 - 0.4 + this.rand.nextDouble() / 10D, y, z2 + 0.4 - this.rand.nextDouble() / 10D),
                    new Vector3(this.rand.nextDouble() / 2.0 - 0.25, 0.0, this.rand.nextDouble() / 2.0 - 0.25), rider);
            Galacticraft.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 - 0.4 + this.rand.nextDouble() / 10D, y, z2 - 0.4 + this.rand.nextDouble() / 10D),
                    new Vector3(this.rand.nextDouble() / 2.0 - 0.25, 0.0, this.rand.nextDouble() / 2.0 - 0.25), rider);
            Galacticraft.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 + 0.4 - this.rand.nextDouble() / 10D, y, z2 - 0.4 + this.rand.nextDouble() / 10D),
                    new Vector3(this.rand.nextDouble() / 2.0 - 0.25, 0.0, this.rand.nextDouble() / 2.0 - 0.25), rider);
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
    public int getPreLaunchWait() {
        return 400;
    }

    @Override
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItems) {
        super.getItemsDropped(droppedItems);
        var rocket = new ItemStack(MoonItems.rocketTier1, 1, this.rocketType.getIndex());
        var nbt = new NBTTagCompound();
        nbt.setInteger("RocketFuel", this.fuelTank.getFluidAmount());
        rocket.setTagCompound(nbt);
        droppedItems.add(rocket);
        return droppedItems;
    }

    @Override
    public int getRocketTier() {
        return 1;
    }

    @Override
    public int getFuelTankCapacity() {
        return 1000;
    }

    @Override
    public float getCameraZoom() {
        return 15.0F;
    }

    @Override
    public boolean defaultThirdPerson() {
        return true;
    }
}