/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import java.util.List;

public class EntityTier2Rocket extends EntityTieredRocket {
    private static final Object[] EMPTY_RIDER = new Object[0];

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

        if (this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal() && this.hasValidFuel()) {
            if (this.launchPhase == EnumLaunchPhase.LAUNCHED.ordinal()) {
                double speedProgress = this.timeSinceLaunch / 150.0D;

                if (this.world.provider instanceof IGalacticraftWorldProvider gcProvider && gcProvider.hasNoAtmosphere()) {
                    speedProgress = Math.min(speedProgress * 1.2D, 1.8D);
                } else {
                    speedProgress = Math.min(speedProgress, 1.2D);
                }

                if (speedProgress != 0.0D) {
                    this.motionY = -speedProgress * 2.0D * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);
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

            int fuelInterval = Math.max(1, MathHelper.floor(2.0D / multiplier));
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
            var stats = GCPlayerStats.get(playerBase);
            if (stats != null) {
                if (this.stacks == null || this.stacks.isEmpty()) {
                    stats.setRocketStacks(NonNullList.withSize(2, ItemStack.EMPTY));
                } else {
                    stats.setRocketStacks(this.stacks);
                }

                stats.setRocketType(this.rocketType.getIndex());
                stats.setRocketItem(MarsItems.rocketMars);
                stats.setFuelLevel(this.fuelTank.getFluidAmount());
            }
        }
    }

    protected void spawnParticles(boolean launched) {
        if (this.isDead) {
            return;
        }

        double sinPitch = Math.sin(this.rotationPitch / Constants.RADIANS_TO_DEGREES_D);
        double x1 = 2.9D * Math.cos(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double z1 = 2.9D * Math.sin(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double y1 = 2.9D * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);

        if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null) {
            double modifier = Math.clamp(this.posY - this.targetVec.getY(), 80.0D, 200.0D);
            x1 *= modifier / 100.0D;
            y1 *= modifier / 100.0D;
            z1 *= modifier / 100.0D;
        }

        double y = this.prevPosY + (this.posY - this.prevPosY) + y1 - this.motionY + (!this.getLaunched() ? 2.5D : 1.0D);
        double x2 = this.posX + x1 - this.motionX;
        double z2 = this.posZ + z1 - this.motionZ;
        double x3 = x2 + x1 / 2.0D;
        double y3 = y + y1 / 2.0D;
        double z3 = z2 + z1 / 2.0D;

        var motionVec = new Vector3(x1, y1, z1);

        if (this.ticksExisted % 2 == 0 && !this.getLaunched()) {
            return;
        }

        String flame = this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle";

        EntityLivingBase riddenByEntity = (!this.getPassengers().isEmpty() && this.getPassengers().getFirst() instanceof EntityLivingBase living) ? living : null;
        Object[] rider = { riddenByEntity };
        var random = this.rand;

        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2 + 0.4 - random.nextDouble() / 10D, y, z2 + 0.4 - random.nextDouble() / 10D), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2 - 0.4 + random.nextDouble() / 10D, y, z2 + 0.4 - random.nextDouble() / 10D), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2 - 0.4 + random.nextDouble() / 10D, y, z2 - 0.4 + random.nextDouble() / 10D), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2 + 0.4 - random.nextDouble() / 10D, y, z2 - 0.4 + random.nextDouble() / 10D), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2, y, z2), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2 + 0.4, y, z2), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2 - 0.4, y, z2), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2, y, z2 + 0.4D), motionVec, rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x2, y, z2 - 0.4D), motionVec, rider);

        double a = 4.0D;
        double bx = motionVec.x + 0.5D / a;
        double bz = motionVec.z + 0.5D / a;

        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + 0.2 - random.nextDouble() / 6D, y3 + 0.4, z3 + 0.2 - random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - 0.2 + random.nextDouble() / 6D, y3 + 0.4, z3 + 0.2 - random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - 0.2 + random.nextDouble() / 6D, y3 + 0.4, z3 - 0.2 + random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + 0.2 - random.nextDouble() / 6D, y3 + 0.4, z3 - 0.2 + random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + 0.2 - random.nextDouble() / 6D, y3 - 0.4, z3 + 0.2 - random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - 0.2 + random.nextDouble() / 6D, y3 - 0.4, z3 + 0.2 - random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - 0.2 + random.nextDouble() / 6D, y3 - 0.4, z3 - 0.2 + random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + 0.2 - random.nextDouble() / 6D, y3 - 0.4, z3 - 0.2 + random.nextDouble() / 6D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + 0.7 - random.nextDouble() / 8D, y3, z3 + 0.7 - random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - 0.7 + random.nextDouble() / 8D, y3, z3 + 0.7 - random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - 0.7 + random.nextDouble() / 8D, y3, z3 - 0.7 + random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + 0.7 - random.nextDouble() / 8D, y3, z3 - 0.7 + random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + 0.7 - random.nextDouble() / 8D, y3, z3 - random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - 0.7 + random.nextDouble() / 8D, y3, z3 - random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 + random.nextDouble() / 8D, y3, z3 + 0.7 + random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);
        Galacticraft.proxy.spawnParticle(flame, new Vector3(x3 - random.nextDouble() / 8D, y3, z3 - 0.7 + random.nextDouble() / 8D),
                new Vector3(bx - random.nextDouble() / a, motionVec.y, bz - random.nextDouble() / a), rider);

        // 蓝色火焰辅助粒子（使用可复用的静态空数组）
        Galacticraft.proxy.spawnParticle("blueflame", new Vector3(x2 - 0.8, y, z2), motionVec, EMPTY_RIDER);
        Galacticraft.proxy.spawnParticle("blueflame", new Vector3(x2 + 0.8, y, z2), motionVec, EMPTY_RIDER);
        Galacticraft.proxy.spawnParticle("blueflame", new Vector3(x2, y, z2 - 0.8), motionVec, EMPTY_RIDER);
        Galacticraft.proxy.spawnParticle("blueflame", new Vector3(x2, y, z2 + 0.8), motionVec, EMPTY_RIDER);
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
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItems) {
        super.getItemsDropped(droppedItems);
        var rocket = new ItemStack(MarsItems.rocketMars, 1, this.rocketType.getIndex());
        var nbt = new NBTTagCompound();
        nbt.setInteger("RocketFuel", this.fuelTank.getFluidAmount());
        rocket.setTagCompound(nbt);
        droppedItems.add(rocket);
        return droppedItems;
    }

    @Override
    public float getRenderOffsetY() {
        return -0.1F;
    }
}