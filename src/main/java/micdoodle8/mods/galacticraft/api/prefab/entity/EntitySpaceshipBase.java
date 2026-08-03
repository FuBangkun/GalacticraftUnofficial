/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.entity;

import com.google.common.base.Predicate;
import io.netty.buffer.ByteBuf;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.api.entity.ITelemetry;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3Dim;
import micdoodle8.mods.galacticraft.api.world.IExitHeight;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenText;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Do not include this prefab class in your released mod download.
 */
public abstract class EntitySpaceshipBase extends Entity implements IPacketReceiver, IIgnoreShift, ITelemetry {
    public static final Predicate<Entity> rocketSelector = e -> e instanceof EntitySpaceshipBase && e.isEntityAlive();

    private final List<BlockVec3Dim> telemetryList = new ArrayList<>();

    public int launchPhase;
    public int timeUntilLaunch;
    public float timeSinceLaunch;
    public float rollAmplitude;
    public float shipDamage;
    public FluidTank fuelTank = new FluidTank(this.getFuelTankCapacity() * ConfigManagerCore.compatibility.rocketFuelFactor);
    protected long ticks = 0;
    private boolean addToTelemetry = false;
    private double syncAdjustX = 0D;
    private double syncAdjustY = 0D;
    private double syncAdjustZ = 0D;
    private boolean syncAdjustFlag = false;

    public EntitySpaceshipBase(World par1World) {
        super(par1World);
        this.launchPhase = EnumLaunchPhase.UNIGNITED.ordinal();
        this.preventEntitySpawning = true;
        this.ignoreFrustumCheck = true;
    }

    @Override
    public boolean isInRangeToRenderDist(double distance) {
        double d0 = this.getEntityBoundingBox().getAverageEdgeLength();
        if (Double.isNaN(d0)) {
            d0 = 1.0D;
        }
        d0 *= 320.0D;
        return distance < d0 * d0;
    }

    public abstract int getFuelTankCapacity();
    public abstract int getMaxFuel();
    public abstract int getScaledFuelLevel(int i);
    public abstract int getPreLaunchWait();

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public AxisAlignedBB getCollisionBox(@Nonnull Entity par1Entity) {
        return null;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }

    @Override
    public boolean attackEntityFrom(@Nonnull DamageSource par1DamageSource, float par2) {
        if (this.world.isRemote || this.isDead) {
            return true;
        }

        var attacker = par1DamageSource.getTrueSource();
        boolean isCreativePlayer = attacker instanceof EntityPlayer player && player.capabilities.isCreativeMode;

        if (this.isEntityInvulnerable(par1DamageSource) || this.posY > 300 || (attacker instanceof EntityLivingBase && !(attacker instanceof EntityPlayer))) {
            return false;
        }

        this.rollAmplitude = 10;
        this.markVelocityChanged();
        this.shipDamage += par2 * 10;

        if (isCreativePlayer) {
            this.shipDamage = 100;
        }

        if (isCreativePlayer || (this.shipDamage > 90 && !this.world.isRemote)) {
            this.removePassengers();
            this.setDead();
            if (!isCreativePlayer) {
                this.dropShipAsItem();
            }
            return true;
        }

        return true;
    }

    public void dropShipAsItem() {
        if (this.world.isRemote) {
            return;
        }

        for (var item : this.getItemsDropped(new ArrayList<>())) {
            EntityItem entityItem = this.entityDropItem(item, 0);
            if (entityItem != null && item.hasTagCompound()) {
                entityItem.getItem().setTagCompound(item.getTagCompound().copy());
            }
        }
    }

    public abstract List<ItemStack> getItemsDropped(List<ItemStack> droppedItemList);

    @Override
    public void performHurtAnimation() {
        this.rollAmplitude = 5;
        this.shipDamage += this.shipDamage * 10;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public void onUpdate() {
        this.ticks++;
        super.onUpdate();

        if (this.addToTelemetry) {
            this.addToTelemetry = false;
            this.telemetryList.removeIf(vec -> {
                var tile = vec.getTileEntityNoLoad();
                if (tile instanceof TileEntityTelemetry telemetry && !telemetry.isInvalid()) {
                    if (telemetry.linkedEntity == this) {
                        telemetry.addTrackedEntity(this);
                    }
                    return false;
                }
                return true;
            });
        }

        for (var passenger : this.getPassengers()) {
            passenger.fallDistance = 0.0F;
        }

        int exitHeight = (this.world.provider instanceof IExitHeight exit) ? (int) exit.getYCoordinateToTeleport() : 1200;

        if (this.posY > exitHeight && this.launchPhase != EnumLaunchPhase.LANDING.ordinal()) {
            this.onReachAtmosphere();
        }

        if (this.rollAmplitude > 0) {
            this.rollAmplitude--;
        }
        if (this.shipDamage > 0) {
            this.shipDamage--;
        }

        if (!this.world.isRemote) {
            if (this.posY < 0.0D) {
                this.setDead();
            } else if (this.posY > exitHeight + (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() ? 355 : 100)) {
                for (var passenger : this.getPassengers()) {
                    if (passenger instanceof EntityPlayerMP player) {
                        var stats = GCPlayerStats.get(player);
                        if (stats != null && stats.isUsingPlanetSelectionGui()) {
                            this.setDead();
                        }
                    } else {
                        this.setDead();
                    }
                }
            }

            if (this.timeSinceLaunch > 50 && this.onGround) {
                this.failRocket();
            }
        }

        if (this.launchPhase == EnumLaunchPhase.UNIGNITED.ordinal()) {
            this.timeUntilLaunch = this.getPreLaunchWait();
        }

        if (this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal()) {
            this.timeSinceLaunch++;
        } else {
            this.timeSinceLaunch = 0;
        }

        if (this.timeUntilLaunch > 0 && this.launchPhase == EnumLaunchPhase.IGNITED.ordinal()) {
            this.timeUntilLaunch--;
        }

        AxisAlignedBB box = this.getEntityBoundingBox().grow(0.2D);
        var entities = this.world.getEntitiesWithinAABBExcludingEntity(this, box);

        if (!entities.isEmpty()) {
            for (var entity : entities) {
                if (this.getPassengers().contains(entity)) {
                    entity.applyEntityCollision(this);
                }
            }
        }

        if (this.timeUntilLaunch == 0 && this.launchPhase == EnumLaunchPhase.IGNITED.ordinal()) {
            this.setLaunchPhase(EnumLaunchPhase.LAUNCHED);
            this.onLaunch();
        }

        this.rotationPitch = Math.clamp(this.rotationPitch, -90.0F, 90.0F);

        this.motionX = -(50 * Math.cos(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * Math.sin(this.rotationPitch * 0.01 / Constants.RADIANS_TO_DEGREES_D));
        this.motionZ = -(50 * Math.sin(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * Math.sin(this.rotationPitch * 0.01 / Constants.RADIANS_TO_DEGREES_D));

        if (this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal()) {
            this.motionX = this.motionY = this.motionZ = 0.0F;
        }

        if (this.world.isRemote) {
            this.setPosition(this.posX, this.posY, this.posZ);
            if (this.shouldMoveClientSide()) {
                this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
            }
        } else {
            this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        }

        this.setRotation(this.rotationYaw, this.rotationPitch);

        if (this.world.isRemote) {
            this.setPosition(this.posX, this.posY, this.posZ);
        }

        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        if (!this.world.isRemote && this.ticks % 3 == 0) {
            Galacticraft.packetPipeline.sendToDimension(new PacketDynamic(this), this.world.provider.getDimension());
        }
    }

    protected boolean shouldMoveClientSide() {
        return true;
    }

    public abstract boolean hasValidFuel();

    @Override
    public void decodePacketdata(ByteBuf buffer) {
        if (!this.world.isRemote) {
            new Exception("Server received packetdata!").printStackTrace();
        }
        int newLaunchPhase = buffer.readInt();
        if (this.launchPhase != newLaunchPhase) {
            this.setLaunchPhase(EnumLaunchPhase.values()[newLaunchPhase]);
            if (newLaunchPhase == EnumLaunchPhase.LANDING.ordinal()) {
                this.syncAdjustFlag = true;
            }
        } else if (this.hasValidFuel()) {
            if (Math.abs(this.syncAdjustX - this.posX) > 0.2D) {
                this.motionX += (this.syncAdjustX - this.posX) / 40D;
            }
            if (Math.abs(this.syncAdjustY - this.posY) > 0.2D) {
                this.motionY += (this.syncAdjustY - this.posY) / 40D;
            }
            if (Math.abs(this.syncAdjustZ - this.posZ) > 0.2D) {
                this.motionZ += (this.syncAdjustZ - this.posZ) / 40D;
            }
        }
        this.timeSinceLaunch = buffer.readFloat();
        this.timeUntilLaunch = buffer.readInt();
    }

    @Override
    public void getNetworkedData(ArrayList<Object> list) {
        if (this.world.isRemote) {
            return;
        }
        list.add(this.launchPhase);
        list.add(this.timeSinceLaunch);
        list.add(this.timeUntilLaunch);
    }

    public void turnYaw(float f) {
        this.rotationYaw += f;
    }

    public void turnPitch(float f) {
        this.rotationPitch += f;
    }

    protected void failRocket() {
        for (var passenger : this.getPassengers()) {
            passenger.attackEntityFrom(DamageSourceGC.spaceshipCrash, 81.0F);
        }

        if (!ConfigManagerCore.difficulty.disableSpaceshipGrief) {
            this.world.createExplosion(this, this.posX, this.posY, this.posZ, 5, true);
        }

        this.setDead();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean b) {
        this.setRotation(yaw, pitch);
        if (this.syncAdjustFlag && this.world.isBlockLoaded(new BlockPos(x, 255D, z)) && this.hasValidFuel()) {
            EntityPlayer p = FMLClientHandler.instance().getClientPlayerEntity();
            double dx = x - p.posX;
            double dz = z - p.posZ;
            if (dx * dx + dz * dz < 1024) {
                if (!this.world.loadedEntityList.contains(this)) {
                    try {
                        this.world.loadedEntityList.add(this);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                this.posX = x;
                this.posY = y;
                this.posZ = z;

                int cx = MathHelper.floor(x / 16.0D);
                int cz = MathHelper.floor(z / 16.0D);

                if (!this.addedToChunk || this.chunkCoordX != cx || this.chunkCoordZ != cz) {
                    if (this.addedToChunk && this.world.isBlockLoaded(new BlockPos(this.chunkCoordX << 4, 255, this.chunkCoordZ << 4), true)) {
                        this.world.getChunk(this.chunkCoordX, this.chunkCoordZ).removeEntityAtIndex(this, this.chunkCoordY);
                    }

                    this.addedToChunk = true;
                    this.world.getChunk(cx, cz).addEntity(this);
                }

                this.syncAdjustX = 0D;
                this.syncAdjustY = 0D;
                this.syncAdjustZ = 0D;
                this.syncAdjustFlag = false;
            }
        } else {
            this.syncAdjustX = x;
            this.syncAdjustY = y;
            this.syncAdjustZ = z;
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setInteger("launchPhase", this.launchPhase + 1);
        nbt.setInteger("timeUntilLaunch", this.timeUntilLaunch);
        if (!this.telemetryList.isEmpty()) {
            var teleNBTList = new NBTTagList();
            for (var vec : this.telemetryList) {
                var tag = new NBTTagCompound();
                vec.writeToNBT(tag);
                teleNBTList.appendTag(tag);
            }
            nbt.setTag("telemetryList", teleNBTList);
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        this.timeUntilLaunch = nbt.getInteger("timeUntilLaunch");

        boolean hasOldTags = false;

        if (nbt.hasKey("launched")) {
            hasOldTags = true;
            if (nbt.getBoolean("launched")) {
                this.setLaunchPhase(EnumLaunchPhase.LAUNCHED);
            }
        }

        if (nbt.hasKey("ignite")) {
            hasOldTags = true;
            if (nbt.getInteger("ignite") == 1) {
                this.setLaunchPhase(EnumLaunchPhase.IGNITED);
            }
        }

        if (hasOldTags) {
            if (this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal() && this.launchPhase != EnumLaunchPhase.IGNITED.ordinal()) {
                this.setLaunchPhase(EnumLaunchPhase.UNIGNITED);
            }
        } else {
            this.setLaunchPhase(EnumLaunchPhase.values()[nbt.getInteger("launchPhase") - 1]);
        }

        this.telemetryList.clear();
        if (nbt.hasKey("telemetryList")) {
            var teleNBT = nbt.getTagList("telemetryList", 10);
            for (int j = teleNBT.tagCount() - 1; j >= 0; j--) {
                this.telemetryList.add(BlockVec3Dim.readFromNBT(teleNBT.getCompoundTagAt(j)));
            }
            this.addToTelemetry = true;
        }
    }

    public boolean getLaunched() {
        return this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal();
    }

    public boolean canBeRidden() {
        return false;
    }

    public void ignite() {
        this.setLaunchPhase(EnumLaunchPhase.IGNITED);
    }

    @Override
    public double getMountedYOffset() {
        return -0.9D;
    }

    public double getOnPadYOffset() {
        return 0D;
    }

    public void onLaunch() {
        MinecraftForge.EVENT_BUS.post(new RocketLaunchEvent(this));
    }

    public void onReachAtmosphere() {
    }

    @SideOnly(Side.CLIENT)
    public void spawnParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
    }

    @Override
    public boolean canRiderInteract() {
        return true;
    }

    public ResourceLocation getSpaceshipGui() {
        return GalacticraftRegistry.getResouceLocationForDimension(this.world.provider.getClass());
    }

    public void setLaunchPhase(EnumLaunchPhase phase) {
        this.launchPhase = phase.ordinal();
    }

    @Override
    public boolean shouldIgnoreShiftExit() {
        return this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal();
    }

    public void addTelemetry(TileEntityTelemetry tile) {
        this.telemetryList.add(new BlockVec3Dim(tile));
    }

    public ArrayList<TileEntityTelemetry> getTelemetry() {
        var returnList = new ArrayList<TileEntityTelemetry>();
        this.telemetryList.removeIf(vec -> {
            var tile = vec.getTileEntity();
            if (tile instanceof TileEntityTelemetry telemetry && !telemetry.isInvalid()) {
                if (telemetry.linkedEntity == this) {
                    returnList.add(telemetry);
                }
                return false;
            }
            return true;
        });
        return returnList;
    }

    @Override
    public void transmitData(int[] data) {
        data[0] = this.timeUntilLaunch;
        data[1] = (int) this.posY;
        data[3] = this.getScaledFuelLevel(100);
        data[4] = (int) this.rotationPitch;
    }

    @Override
    public void receiveData(int[] data, String[] str) {
        if (data == null || data.length < 4 || str == null || str.length < 5) {
            return;
        }

        int countdown = data[0];
        str[0] = "";

        if (countdown == 400) {
            str[1] = GCText.translate("gui.rocket.on_launchpad");
        } else if (countdown > 0) {
            str[1] = GCText.translate("gui.rocket.countdown") + ": " + (countdown / 20);
        } else {
            str[1] = GCText.translate("gui.rocket.launched");
        }

        str[2] = GCText.translate("gui.rocket.height") + ": " + data[1];
        str[3] = GameScreenText.makeSpeedString(data[2]);
        str[4] = GCText.translate("gui.message.fuel.name") + ": " + data[3] + "%";
    }

    @Override
    public void adjustDisplay(int[] data) {
        GL11.glRotatef(data[4], -1, 0, 0);
        GL11.glTranslatef(0, this.height / 4, 0);
    }

    public float getRenderOffsetY() {
        return 1.34F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender() {
        double height = Math.min(this.posY + (double) this.getEyeHeight(), 255D);
        var blockpos = new BlockPos(this.posX, height, this.posZ);
        return this.world.isBlockLoaded(blockpos) ? this.world.getCombinedLight(blockpos, 0) : 0;
    }

    public enum EnumLaunchPhase {
        UNIGNITED, IGNITED, LAUNCHED, LANDING
    }

    public static class RocketLaunchEvent extends EntityEvent {
        public final EntitySpaceshipBase rocket;

        public RocketLaunchEvent(EntitySpaceshipBase entity) {
            super(entity);
            this.rocket = entity;
        }
    }
}