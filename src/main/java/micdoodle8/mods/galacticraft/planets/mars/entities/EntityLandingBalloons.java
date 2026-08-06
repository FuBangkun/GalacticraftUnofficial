/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.util.GCOpenContainer;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

public class EntityLandingBalloons extends EntityLanderBase implements IIgnoreShift, ICameraZoomEntity {
    private static final int MAX_GROUND_HITS = 8;
    private static final double INITIAL_BOUNCE_ENERGY = 2.2D;
    private static final double RESTITUTION_COEFF = 0.62D;
    private static final double HORIZONTAL_RATIO = 0.45D;
    private static final double MIN_BOUNCE_THRESHOLD = 0.15D;

    private static final float BALLOON_SIZE = 2.0F;
    private static final Vector3 ZERO_VECTOR = new Vector3(0, 0, 0);

    private int groundHitCount;
    private float rotationPitchSpeed;
    private float rotationYawSpeed;

    public float rollPitch;
    public float rollYaw;
    public float prevRollPitch;
    public float prevRollYaw;

    public EntityLandingBalloons(World world) {
        super(world);
        this.setSize(BALLOON_SIZE, BALLOON_SIZE);
    }

    public EntityLandingBalloons(EntityPlayerMP player) {
        super(player, 0F);
        this.setSize(BALLOON_SIZE, BALLOON_SIZE);
    }

    @Override
    public double getMountedYOffset() {
        return super.getMountedYOffset() - 0.9;
    }

    @Override
    public float getRotateOffset() {
        return -20.0F;
    }

    @Override
    public void onUpdate() {
        this.clearPassengersOnGroundFlag();

        this.prevRollPitch = this.rollPitch;
        this.prevRollYaw = this.rollYaw;

        super.onUpdate();
        this.clearPassengersOnGroundFlag();

        var speedSq = this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ;
        var currentSpeed = Math.sqrt(speedSq);

        if (this.groundHitCount == 0) {
            var aerodynamicWobble = (float) Math.sin(this.ticks * 0.1D) * 1.5F;
            this.rollPitch = aerodynamicWobble;
            this.rollYaw = aerodynamicWobble * 0.5F;
        } else if (!this.onGround) {
            this.rollPitch += this.rotationPitchSpeed;
            this.rollYaw += this.rotationYawSpeed;

            this.rotationPitchSpeed *= 0.98F;
            this.rotationYawSpeed *= 0.98F;
        } else if (this.shouldMove() && currentSpeed > 0.01D) {
            var groundRollDegrees = (float) (currentSpeed * (180.0D / Math.PI));
            this.rollPitch += groundRollDegrees * 1.2F;
            this.rollYaw += groundRollDegrees * 0.3F;
        }
    }

    private void clearPassengersOnGroundFlag() {
        for (var entity : this.getPassengers()) {
            entity.onGround = false;
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.groundHitCount = nbt.getInteger("GroundHitCount");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("GroundHitCount", this.groundHitCount);
    }

    @Override
    public String getName() {
        return GCText.translate("container.mars_lander.name");
    }

    @Override
    public boolean hasCustomName() {
        return true;
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (this.world.isRemote) {
            if (!this.onGround) {
                return false;
            }
            this.removePassengers();
            return true;
        }

        if (player instanceof EntityPlayerMP playerMP) {
            if (this.getPassengers().isEmpty() && this.groundHitCount >= MAX_GROUND_HITS) {
                GCOpenContainer.openParachestInv(playerMP, this);
                return true;
            }

            if (!this.onGround) {
                return false;
            }
            this.removePassengers();
            return true;
        }

        return true;
    }

    @Override
    public boolean pressKey(int key) {
        return false;
    }

    @Override
    public boolean shouldMove() {
        if (this.ticks < 40 || !this.hasReceivedPacket) {
            return false;
        }
        return (!this.getPassengers().isEmpty() && this.groundHitCount < MAX_GROUND_HITS) || !this.onGround;
    }

    @Override
    public boolean shouldSpawnParticles() {
        return false;
    }

    @Override
    public Map<Vector3, Vector3> getParticleMap() {
        return null;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Particle getParticle(Random rand, double x, double y, double z, double motX, double motY, double motZ) {
        return null;
    }

    @Override
    public void tickInAir() {
        if (!this.world.isRemote) {
            return;
        }

        if (this.groundHitCount == 0) {
            this.motionY = -this.posY / 50.0D;
        } else if (this.groundHitCount < MAX_GROUND_HITS || this.shouldMove()) {
            this.motionY = (this.motionY * 0.95D) - 0.08D;
        } else if (!this.shouldMove()) {
            this.motionY = 0.0D;
            this.motionX = 0.0D;
            this.motionZ = 0.0D;
            this.rotationPitchSpeed = 0.0F;
            this.rotationYawSpeed = 0.0F;
        }
    }

    @Override
    public void tickOnGround() {
        if (this.groundHitCount < MAX_GROUND_HITS) {
            this.groundHitCount++;

            var bounceEnergy = INITIAL_BOUNCE_ENERGY * Math.pow(RESTITUTION_COEFF, this.groundHitCount - 1);

            if (bounceEnergy < MIN_BOUNCE_THRESHOLD) {
                this.groundHitCount = MAX_GROUND_HITS;
            }
        }
    }

    @Override
    public void onGroundHit() {
    }

    @Override
    public Vector3 getMotionVec() {
        if (this.onGround && this.groundHitCount < MAX_GROUND_HITS) {
            var bounceEnergy = INITIAL_BOUNCE_ENERGY * Math.pow(RESTITUTION_COEFF, this.groundHitCount - 1);

            var currentHeading = Math.atan2(this.motionZ, this.motionX);
            var isStatic = (Math.abs(this.motionX) < 0.001D && Math.abs(this.motionZ) < 0.001D);

            var scatterOffset = (this.rand.nextDouble() - 0.5D) * (Math.PI / 2.5D);
            var newHeading = isStatic ? (this.rand.nextDouble() * Math.PI * 2.0D) : (currentHeading + scatterOffset);

            var horizontalSpeed = bounceEnergy * HORIZONTAL_RATIO;
            var mX = Math.cos(newHeading) * horizontalSpeed;
            var mY = bounceEnergy;
            var mZ = Math.sin(newHeading) * horizontalSpeed;

            this.rotationPitchSpeed = (float) (horizontalSpeed * 50.0D + bounceEnergy * 12.0D);
            this.rotationYawSpeed = (float) ((this.rand.nextDouble() - 0.5D) * 25.0D);

            return new Vector3(mX, mY, mZ);
        }

        if (this.ticks >= 40 && this.ticks < 45) {
            this.motionY = this.getInitialMotionY();
        }

        if (!this.shouldMove()) {
            return ZERO_VECTOR;
        }

        return new Vector3(this.motionX, this.ticks < 40 ? 0 : this.motionY, this.motionZ);
    }

    @Override
    public ArrayList<Object> getNetworkedData() {
        var objList = new ArrayList<>(super.getNetworkedData());
        if ((this.world.isRemote && this.hasReceivedPacket && this.groundHitCount <= MAX_GROUND_HITS)
                || (!this.world.isRemote && this.groundHitCount == MAX_GROUND_HITS)) {
            objList.add(this.groundHitCount);
        }
        return objList;
    }

    @Override
    public int getPacketTickSpacing() {
        return 5;
    }

    @Override
    public double getPacketSendDistance() {
        return 50.0D;
    }

    @Override
    public void readNetworkedData(ByteBuf buffer) {
        try {
            super.readNetworkedData(buffer);
            if (buffer.readableBytes() > 0) {
                this.groundHitCount = buffer.readInt();
            }
        } catch (Exception _) {
        }
    }

    @Override
    public boolean notAllowDamageSource(DamageSource damageSource) {
        return this.groundHitCount <= 0 || super.notAllowDamageSource(damageSource);
    }

    @Override
    public double getInitialMotionY() {
        return 0;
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
    public boolean shouldIgnoreShiftExit() {
        return this.groundHitCount < MAX_GROUND_HITS || !this.onGround;
    }
}