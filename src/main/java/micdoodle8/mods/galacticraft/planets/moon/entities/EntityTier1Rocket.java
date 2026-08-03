/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.entities;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.planets.moon.MoonItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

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
        return new RocketPropulsion(1.0D, 1.6D, 1.0D, 3);
    }

    @Override
    public Item getRocketItem() {
        return MoonItems.rocketTier1;
    }

    @Override
    protected void spawnParticles(boolean launched) {
        if (this.isDead) {
            return;
        }

        if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null) {
            // LANDING modifier requires custom handling — apply scalar adjustment before base flames
            double modifier = Math.clamp(this.posY - this.targetVec.getY(), 120.0D, 300.0D);
            double adjustedScalar = 2.0D * modifier / 100.0D;
            this.spawnBaseFlames(adjustedScalar, 1.2D, launched);
        } else {
            this.spawnBaseFlames(2.0D, 1.2D, launched);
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