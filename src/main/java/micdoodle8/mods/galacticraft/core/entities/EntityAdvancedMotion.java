/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorage;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.packet.PacketEntityUpdate;
import micdoodle8.mods.galacticraft.core.network.packet.PacketEntityUpdate.IEntityFullSync;
import micdoodle8.mods.galacticraft.core.tile.FluidTankGC;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public abstract class EntityAdvancedMotion extends InventoryEntity implements IControllableEntity, IEntityFullSync {
    public float currentDamage;
    public int timeSinceHit;
    public int rockDirection;
    public double advancedPositionX;
    public double advancedPositionY;
    public double advancedPositionZ;
    public double advancedYaw;
    public double advancedPitch;
    public int posRotIncrements;
    protected long ticks;
    protected boolean lastOnGround;

    public EntityAdvancedMotion(World world) {
        super(world);
        this.preventEntitySpawning = true;
        this.ignoreFrustumCheck = true;
        this.isImmuneToFire = true;
    }

    public EntityAdvancedMotion(World world, double x, double y, double z) {
        this(world);
        this.setPosition(x, y, z);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        return this.height - 1.0D;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (this.isPassenger(passenger)) {
            double radians = this.rotationYaw / Constants.RADIANS_TO_DEGREES_D + 114.8D;
            double offsetX = Math.cos(radians) * -0.5D;
            double offsetZ = Math.sin(radians) * -0.5D;
            passenger.setPosition(this.posX + offsetX, this.posY + this.getMountedYOffset() + passenger.getYOffset(), this.posZ + offsetZ);
        }
    }

    @Override
    public void setPositionRotationAndMotion(double x, double y, double z, float yaw, float pitch, double motX, double motY, double motZ, boolean onGround) {
        if (this.world.isRemote) {
            this.advancedPositionX = x;
            this.advancedPositionY = y;
            this.advancedPositionZ = z;
            this.advancedYaw = yaw;
            this.advancedPitch = pitch;
            this.motionX = motX;
            this.motionY = motY;
            this.motionZ = motZ;
            this.posRotIncrements = 5;
        } else {
            this.setPosition(x, y, z);
            this.setRotation(yaw, pitch);
            this.motionX = motX;
            this.motionY = motY;
            this.motionZ = motZ;
            if (onGround || this.forceGroundUpdate()) {
                this.onGround = onGround;
            }
        }
    }

    protected boolean forceGroundUpdate() {
        return true;
    }

    @Override
    public void performHurtAnimation() {
        this.rockDirection = -this.rockDirection;
        this.timeSinceHit = 10;
        this.currentDamage *= 5.0F;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.isDead || source.equals(DamageSource.CACTUS) || this.notAllowDamageSource(source)) {
            return true;
        }

        var attacker = source.getTrueSource();
        if (this.isEntityInvulnerable(source) || this.posY > 300.0D || (attacker instanceof EntityLivingBase && !(attacker instanceof EntityPlayer))) {
            return false;
        }

        this.rockDirection = -this.rockDirection;
        this.timeSinceHit = 10;
        this.currentDamage += amount * 10.0F;
        this.markVelocityChanged();

        if (attacker instanceof EntityPlayer player && player.capabilities.isCreativeMode) {
            this.currentDamage = 100.0F;
        }

        if (this.currentDamage > 70.0F) {
            if (!this.getPassengers().isEmpty()) {
                this.removePassengers();
                return false;
            }

            if (!this.world.isRemote) {
                this.dropItems();
                this.setDead();
            }
        }

        return true;
    }

    public abstract List<ItemStack> getItemsDropped();

    public abstract boolean shouldMove();

    public abstract boolean shouldSpawnParticles();

    /**
     * @return map of the particle vectors. Map key is the position and map
     * value is the motion of the particles. Each entry will be spawned
     * as a separate particle
     */
    public abstract Map<Vector3, Vector3> getParticleMap();

    @SideOnly(Side.CLIENT)
    public abstract Particle getParticle(Random rand, double x, double y, double z, double motX, double motY, double motZ);

    public abstract void tickInAir();

    public abstract void tickOnGround();

    public abstract void onGroundHit();

    public abstract Vector3 getMotionVec();

    /**
     * Can be called in the superclass init method before the subclass fields
     * have been initialized! Therefore, include null checks!!!
     */
    public abstract ArrayList<Object> getNetworkedData();

    /**
     * @return ticks between packets being sent to client
     */
    public abstract int getPacketTickSpacing();

    /**
     * @return players within this distance will receive packets from this entity
     */
    public abstract double getPacketSendDistance();

    public abstract void readNetworkedData(ByteBuf buffer);

    public abstract boolean notAllowDamageSource(DamageSource damageSource);

    public void dropItems() {
        var items = this.getItemsDropped();
        if (items == null) {
            return;
        }

        for (var item : items) {
            if (item != null && !item.isEmpty()) {
                this.entityDropItem(item, 0.0F);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean b) {
        var passengers = this.getPassengers();
        if (!passengers.isEmpty() && !passengers.contains(FMLClientHandler.instance().getClient().player)) {
            this.posRotIncrements = posRotationIncrements + 5;
            this.advancedPositionX = x;
            this.advancedPositionY = y;
            this.advancedPositionZ = z;
            this.advancedYaw = yaw;
            this.advancedPitch = pitch;
        }
    }

    @Override
    public void move(MoverType type, double x, double y, double z) {
        if (this.shouldMove()) {
            super.move(type, x, y, z);
        }
    }

    public abstract boolean canSetPositionClient();

    public abstract boolean shouldSendAdvancedMotionPacket();

    @Override
    public void onUpdate() {
        this.ticks++;
        super.onUpdate();

        var clientPlayer = FMLClientHandler.instance().getClient().player;
        if (this.canSetPositionClient() && this.world.isRemote && (this.getPassengers().isEmpty() || !this.getPassengers().contains(clientPlayer))) {
            if (this.posRotIncrements > 0) {
                double x = this.posX + (this.advancedPositionX - this.posX) / this.posRotIncrements;
                double y = this.posY + (this.advancedPositionY - this.posY) / this.posRotIncrements;
                double z = this.posZ + (this.advancedPositionZ - this.posZ) / this.posRotIncrements;
                double yawDiff = MathHelper.wrapDegrees(this.advancedYaw - this.rotationYaw);

                this.rotationYaw = (float) (this.rotationYaw + yawDiff / this.posRotIncrements);
                this.rotationPitch = (float) (this.rotationPitch + (this.advancedPitch - this.rotationPitch) / this.posRotIncrements);
                --this.posRotIncrements;

                this.setPosition(x, y, z);
                this.setRotation(this.rotationYaw, this.rotationPitch);
            }
        }

        if (this.timeSinceHit > 0) {
            this.timeSinceHit--;
        }

        if (this.currentDamage > 0) {
            this.currentDamage--;
        }

        if (this.shouldSpawnParticles() && this.world.isRemote) {
            this.spawnParticles(this.getParticleMap());
        }

        if (this.onGround) {
            this.tickOnGround();
        } else {
            this.tickInAir();
        }

        if (this.world.isRemote) {
            var mot = this.getMotionVec();
            this.motionX = mot.x;
            this.motionY = mot.y;
            this.motionZ = mot.z;
        }

        // Necessary on both server and client to achieve a correct this.onGround setting
        this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);

        if (this.onGround && !this.lastOnGround) {
            this.onGroundHit();
        }

        if (this.shouldSendAdvancedMotionPacket()) {
            if (this.world.isRemote) {
                Galacticraft.packetPipeline.sendToServer(new PacketEntityUpdate(this));
            } else if (this.ticks % 5 == 0) {
                var targetPoint = new TargetPoint(GCDimensionUtil.getDimensionID(this.world), this.posX, this.posY, this.posZ, 50.0D);
                Galacticraft.packetPipeline.sendToAllAround(new PacketEntityUpdate(this), targetPoint);
            }
        }

        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.lastOnGround = this.onGround;
    }

    @Override
    public void encodeTo(ByteBuf target) {
        var data = this.getNetworkedData();
        if (data != null) {
            for (var obj : data) {
                writeObjectToBuffer(target, obj);
            }
        }
    }

    @Override
    public void decodeFrom(ByteBuf source) {
        this.readNetworkedData(source);
    }

    private void writeObjectToBuffer(ByteBuf buf, Object value) {
        switch (value) {
            case Integer i      -> buf.writeInt(i);
            case Float f        -> buf.writeFloat(f);
            case Double d       -> buf.writeDouble(d);
            case Boolean b      -> buf.writeBoolean(b);
            case String s       -> ByteBufUtils.writeUTF8String(buf, s);
            case EnumDyeColor c -> NetworkUtil.writeDyeColor(buf, c);
            case EnergyStorage e-> NetworkUtil.writeEnergyStorage(buf, e);
            case FluidTankGC t  -> NetworkUtil.writeFluidTankGC(buf, t);
            case FluidTank t    -> NetworkUtil.writeFluidTank(buf, t);
            case Vector3 v      -> NetworkUtil.writeVector3(buf, v);
            case BlockVec3 v    -> NetworkUtil.writeBlockVec3(buf, v);
            case UUID u         -> NetworkUtil.writeUUID(buf, u);
            case BlockPos p     -> NetworkUtil.writeBlockPos(buf, p);
            case NBTTagCompound n-> NetworkUtil.writeNBT(buf, n);
            case null, default  -> Galacticraft.LOGGER.warn("Cannot encode type: {}", value == null ? "null" : value.getClass());
        }
    }

    @SideOnly(Side.CLIENT)
    public void spawnParticles(Map<Vector3, Vector3> points) {
        if (points == null || points.isEmpty()) {
            return;
        }

        points.forEach((posVec, motionVec) -> {
            var particle = this.getParticle(this.rand, posVec.x, posVec.y, posVec.z, motionVec.x, motionVec.y, motionVec.z);
            this.spawnParticle(particle);
        });
    }

    @SideOnly(Side.CLIENT)
    public void spawnParticle(Particle fx) {
        if (fx == null) {
            return;
        }

        var mc = FMLClientHandler.instance().getClient();
        if (mc != null && mc.getRenderViewEntity() != null && mc.effectRenderer != null) {
            mc.effectRenderer.addEffect(fx);
        }
    }
}