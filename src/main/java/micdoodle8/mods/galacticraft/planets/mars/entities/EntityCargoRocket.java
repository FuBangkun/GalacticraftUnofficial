/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.api.entity.IWorldTransferCallback;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.api.util.GalacticraftDimensionUtil;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import micdoodle8.mods.galacticraft.core.util.EntityTransfer;
import micdoodle8.mods.galacticraft.mixin.early.WorldProviderAccessor;
import micdoodle8.mods.galacticraft.planets.mars.MarsItems;
import micdoodle8.mods.galacticraft.planets.mars.util.MarsUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.List;

public class EntityCargoRocket extends EntityAutoRocket implements IRocketType, IInventory, IWorldTransferCallback {
    public EnumRocketType rocketType;
    public float rumble;

    public EntityCargoRocket(World par1World) {
        super(par1World);
        this.setSize(0.98F, 2F);
    }

    public EntityCargoRocket(World par1World, double par2, double par4, double par6, EnumRocketType rocketType) {
        super(par1World, par2, par4, par6);
        this.rocketType = rocketType;
        this.stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
        this.setSize(0.98F, 2F);
    }

    @Override
    public int getFuelTankCapacity() {
        return 2000;
    }

    public float getCargoFilledAmount() {
        float weight = 1.0F;

        if (this.stacks != null) {
            for (var stack : this.stacks) {
                if (!stack.isEmpty()) {
                    weight += 0.1F;
                }
            }
        }

        return weight;
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(MarsItems.rocketMars, 1, this.rocketType.getIndex() + 10);
    }

    @Override
    protected void applyThrust() {
        if (this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal() || !this.hasValidFuel()) {
            return;
        }

        double motionScalar = Math.min(this.timeSinceLaunch / 250.0D, 1.0D);
        double modifier = this.getCargoFilledAmount();
        motionScalar *= 5.0D / modifier;

        if (this.launchPhase != EnumLaunchPhase.LANDING.ordinal() && motionScalar != 0.0D) {
            this.motionY = -motionScalar * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);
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
    }

    @Override
    public void onUpdate() {
        this.applyThrust();

        if (!this.hasValidFuel() && this.getLaunched()) {
            double dropFactor = Math.abs(Math.sin(this.timeSinceLaunch / 1000.0D)) / 10.0D;
            if (dropFactor != 0.0D) {
                this.motionY -= dropFactor / 2.0D;
            }
        }

        super.onUpdate();

        if (this.rumble > 0) {
            this.rumble--;
        } else if (this.rumble < 0) {
            this.rumble++;
        }

        if (this.launchPhase >= EnumLaunchPhase.IGNITED.ordinal()) {
            this.performHurtAnimation();
            this.rumble = (float) this.rand.nextInt(3) - 3;
        }

        int particleChance = (this.timeUntilLaunch >= 100) ? Math.abs(this.timeUntilLaunch / 100) : 1;

        if ((this.getLaunched() || (this.launchPhase == EnumLaunchPhase.IGNITED.ordinal() && this.rand.nextInt(particleChance) == 0))
                && !ConfigManagerCore.client.disableSpaceshipParticles && this.hasValidFuel()) {
            if (this.world.isRemote) {
                this.spawnParticles(this.getLaunched());
            }
        }
    }

    @Override
    protected boolean shouldMoveClientSide() {
        return true;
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
            double modifier = Math.max(this.posY - this.targetVec.getY(), 1.0D);
            x1 *= modifier / 60.0D;
            y1 *= modifier / 60.0D;
            z1 *= modifier / 60.0D;
        }

        double y = this.prevPosY + (this.posY - this.prevPosY) - 0.4D;
        String particleName = launched ? "launchFlameLaunched" : "launchFlameIdle";

        // 4 corners with random jitter (offset 0.2)
        for (double ox : new double[]{0.2, -0.2}) {
            for (double oz : new double[]{0.2, -0.2}) {
                this.spawnFlameFast(particleName,
                        this.posX + x1 + ox + this.rand.nextDouble() / 10D * (ox > 0 ? -1 : 1),
                        y,
                        this.posZ + z1 + oz + this.rand.nextDouble() / 10D * (oz > 0 ? -1 : 1),
                        x1, y1, z1, EMPTY_RIDER);
            }
        }
        // center + 4 cardinal (offset 0.2)
        this.spawnFlameFast(particleName, this.posX + x1, y, this.posZ + z1, x1, y1, z1, EMPTY_RIDER);
        this.spawnFlameFast(particleName, this.posX + x1 + 0.2, y, this.posZ + z1, x1, y1, z1, EMPTY_RIDER);
        this.spawnFlameFast(particleName, this.posX + x1 - 0.2, y, this.posZ + z1, x1, y1, z1, EMPTY_RIDER);
        this.spawnFlameFast(particleName, this.posX + x1, y, this.posZ + z1 + 0.2, x1, y1, z1, EMPTY_RIDER);
        this.spawnFlameFast(particleName, this.posX + x1, y, this.posZ + z1 - 0.2, x1, y1, z1, EMPTY_RIDER);
    }

    @Override
    public void decodePacketdata(ByteBuf buffer) {
        this.rocketType = EnumRocketType.values()[buffer.readInt()];
        super.decodePacketdata(buffer);
        this.posX = buffer.readDouble() / 8000.0D;
        this.posY = buffer.readDouble() / 8000.0D;
        this.posZ = buffer.readDouble() / 8000.0D;
    }

    @Override
    public void getNetworkedData(ArrayList<Object> list) {
        if (this.world.isRemote) {
            return;
        }
        list.add(this.rocketType != null ? this.rocketType.getIndex() : 0);
        super.getNetworkedData(list);
        list.add(this.posX * 8000.0D);
        list.add(this.posY * 8000.0D);
        list.add(this.posZ * 8000.0D);
    }

    @Override
    public void onReachAtmosphere() {
        if (this.world.isRemote) {
            this.stopRocketSound();
            return;
        }

        Galacticraft.LOGGER.debug("[Serverside] Cargo rocket reached space, heading to {}", this.destinationFrequency);
        this.setTarget(true, this.destinationFrequency);

        if (this.targetVec != null) {
            Galacticraft.LOGGER.debug("Destination location = {}", this.targetVec);
            if (this.targetDimension != GCDimensionUtil.getDimensionID(this.world)) {
                Galacticraft.LOGGER.debug("Destination is in different dimension: {}", this.targetDimension);
                WorldProvider targetDim = GalacticraftDimensionUtil.getProviderForDimensionServer(this.targetDimension);

                if (targetDim != null && ((WorldProviderAccessor) targetDim).getWorld() instanceof WorldServer targetWorld) {
                    Galacticraft.LOGGER.debug("Loaded destination dimension {}", this.targetDimension);
                    this.setPosition(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                    Entity e = EntityTransfer.transferEntityToDimension(this, this.targetDimension, targetWorld, false, null);

                    if (e instanceof EntityCargoRocket cargoRocket) {
                        Galacticraft.LOGGER.debug("Cargo rocket arrived at destination dimension, going into landing mode.");
                        cargoRocket.setPosition(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                        cargoRocket.setLaunchPhase(EnumLaunchPhase.LANDING);
                    } else {
                        Galacticraft.LOGGER.info("Error: failed to recreate the cargo rocket in landing mode on target planet.");
                        if (e != null) {
                            e.setDead();
                        }
                        this.setDead();
                    }
                    return;
                }
                Galacticraft.LOGGER.info("Error: the server failed to load the dimension the cargo rocket is supposed to land in. Destroying rocket!");
                this.setDead();
            } else {
                Galacticraft.LOGGER.debug("Cargo rocket going into landing mode in same destination.");
                this.setPosition(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                this.setLaunchPhase(EnumLaunchPhase.LANDING);
            }
        } else {
            Galacticraft.LOGGER.info("Error: the cargo rocket failed to find a valid landing spot when it reached space.");
            this.setDead();
        }
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (!this.world.isRemote && player instanceof EntityPlayerMP playerMP) {
            MarsUtil.openCargoRocketInventory(playerMP, this);
        }
        return false;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        if (this.world.isRemote) {
            return;
        }
        nbt.setInteger("Type", this.rocketType.getIndex());
        super.writeEntityToNBT(nbt);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        this.rocketType = EnumRocketType.values()[nbt.getInteger("Type")];
        super.readEntityFromNBT(nbt);
    }

    @Override
    public EnumRocketType getType() {
        return this.rocketType;
    }

    @Override
    public int getSizeInventory() {
        return (this.rocketType == null) ? 0 : this.rocketType.getInventorySpace();
    }

    @Override
    public void onWorldTransferred(World world) {
        if (this.targetVec != null) {
            this.setPosition(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
            this.setLaunchPhase(EnumLaunchPhase.LANDING);
        } else {
            this.setDead();
        }
    }

    @Override
    public int getRocketTier() {
        return Integer.MAX_VALUE;
    }

    @Override
    public int getPreLaunchWait() {
        return 20;
    }

    @Override
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItemList) {
        super.getItemsDropped(droppedItemList);
        var rocket = new ItemStack(MarsItems.rocketMars, 1, this.rocketType.getIndex() + 10);
        var nbt = new NBTTagCompound();
        nbt.setInteger("RocketFuel", this.fuelTank.getFluidAmount());
        rocket.setTagCompound(nbt);
        droppedItemList.add(rocket);
        return droppedItemList;
    }

    @Override
    public boolean isPlayerRocket() {
        return false;
    }

    @Override
    public double getOnPadYOffset() {
        return -0.05D;
    }

    @Override
    public float getRenderOffsetY() {
        return -0.1F;
    }
}