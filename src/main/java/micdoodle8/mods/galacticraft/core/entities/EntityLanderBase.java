/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.inventory.IInventorySettable;
import micdoodle8.mods.galacticraft.core.network.packet.PacketDynamic;
import micdoodle8.mods.galacticraft.core.network.packet.PacketDynamicInventory;
import micdoodle8.mods.galacticraft.core.util.EntityTransfer;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class EntityLanderBase extends EntityAdvancedMotion implements IInventorySettable, IScaleableFuelLevel {
    private static final int FUEL_TANK_CAPACITY = 5000;

    public final FluidTank fuelTank = new FluidTank(FUEL_TANK_CAPACITY);
    protected boolean hasReceivedPacket;
    private boolean lastShouldMove;
    private UUID persistantRiderUUID;
    private Boolean shouldMoveClient;
    private Boolean shouldMoveServer;
    private List<Object> prevData;
    private boolean networkDataChanged;
    private boolean syncAdjustFlag = true;

    public EntityLanderBase(World world) {
        super(world);
        this.setSize(3.0F, 3.0F);
    }

    public EntityLanderBase(World world, double x, double y, double z, float yOffset) {
        this(world);
        this.setPosition(x, y, z);
    }

    public EntityLanderBase(EntityPlayerMP player, float yOffset) {
        this(player.world, player.posX, player.posY, player.posZ, yOffset);

        var stats = GCPlayerStats.get(player);
        var rocketStacks = stats.getRocketStacks();

        this.stacks = NonNullList.withSize(rocketStacks.size() + 1, ItemStack.EMPTY);
        this.fuelTank.setFluid(new FluidStack(GCFluids.fluidFuel, stats.getFuelLevel()));

        for (int i = 0; i < rocketStacks.size(); i++) {
            var stack = rocketStacks.get(i);
            if (!stack.isEmpty()) {
                this.stacks.set(i, stack.copy());
            } else {
                this.stacks.get(i).setCount(0);
            }
        }

        this.setPositionAndRotation(player.posX, player.posY, player.posZ, 0, 0);
        player.startRiding(this, true);
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (this.isPassenger(passenger)) {
            passenger.setPosition(this.posX, this.posY + this.getMountedYOffset() + passenger.getYOffset(), this.posZ);
        }
    }

    @Override
    public boolean shouldSendAdvancedMotionPacket() {
        return this.shouldMoveClient != null && this.shouldMoveServer != null;
    }

    @Override
    public boolean canSetPositionClient() {
        return this.shouldSendAdvancedMotionPacket();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean b) {
        super.setPositionAndRotationDirect(x, y, z, yaw, pitch, posRotationIncrements, b);

        if (this.syncAdjustFlag && this.world.isBlockLoaded(new BlockPos(x, 255.0D, z))) {
            var player = FMLClientHandler.instance().getClientPlayerEntity();
            double dx = x - player.posX;
            double dz = z - player.posZ;

            if (dx * dx + dz * dz < 1024.0D) {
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

                this.syncAdjustFlag = false;
            }
        }
    }

    @Override
    public int getScaledFuelLevel(int scale) {
        var fluid = this.fuelTank.getFluid();
        int fuelAmount = (fluid == null) ? 0 : fluid.amount;

        return (int) ((double) fuelAmount * scale / FUEL_TANK_CAPACITY);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (this.ticks < 40 && this.posY > 150.0D && this.getPassengers().isEmpty()) {
            var player = this.world.getClosestPlayerToEntity(this, 5.0D);
            if (player != null && player.getRidingEntity() == null) {
                player.startRiding(this);
            }
        }

        if (!this.world.isRemote) {
            this.checkFluidTankTransfer(this.stacks.size() - 1, this.fuelTank);
        }

        var boundingBox = this.getEntityBoundingBox().grow(0.2D, 0.4D, 0.2D);
        var entitiesToPush = this.world.getEntitiesWithinAABBExcludingEntity(this, boundingBox);

        if (entitiesToPush != null && !entitiesToPush.isEmpty()) {
            for (var entity : entitiesToPush) {
                if (!this.getPassengers().contains(entity)) {
                    this.pushEntityAway(entity);
                }
            }
        }
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank) {
        FluidUtil.tryFillContainerFuel(tank, this.stacks, slot);
    }

    private void pushEntityAway(Entity entityToPush) {
        if (this.getPassengers().contains(entityToPush) || this.getRidingEntity() == entityToPush) {
            return;
        }

        double d0 = this.posX - entityToPush.posX;
        double d1 = this.posZ - entityToPush.posZ;
        double maxDiff = MathHelper.absMax(d0, d1);

        if (maxDiff >= 0.01D) {
            double distance = MathHelper.sqrt(maxDiff);
            d0 /= distance;
            d1 /= distance;

            double factor = Math.min(1.0D, 1.0D / distance) * 0.05D;
            d0 *= factor * (1.0F - entityToPush.entityCollisionReduction);
            d1 *= factor * (1.0F - entityToPush.entityCollisionReduction);

            entityToPush.addVelocity(-d0, 0.0D, -d1);
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        int invSize = Math.max(3, nbt.getInteger("rocketStacksLength"));
        this.stacks = NonNullList.withSize(invSize, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(nbt, this.stacks);

        if (nbt.hasKey("fuelTank")) {
            this.fuelTank.readFromNBT(nbt.getCompoundTag("fuelTank"));
        }

        if (nbt.hasKey("RiderUUID_LSB")) {
            this.persistantRiderUUID = new UUID(nbt.getLong("RiderUUID_MSB"), nbt.getLong("RiderUUID_LSB"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        if (this.world.isRemote) {
            return;
        }

        nbt.setInteger("rocketStacksLength", this.stacks.size());
        ItemStackHelper.saveAllItems(nbt, this.stacks);

        if (this.fuelTank.getFluid() != null) {
            nbt.setTag("fuelTank", this.fuelTank.writeToNBT(new NBTTagCompound()));
        }

        var id = this.getOwnerUUID();
        if (id != null) {
            nbt.setLong("RiderUUID_LSB", id.getLeastSignificantBits());
            nbt.setLong("RiderUUID_MSB", id.getMostSignificantBits());
        }
    }

    @Override
    public boolean shouldMove() {
        if (this.shouldMoveClient == null || this.shouldMoveServer == null || this.ticks < 40) {
            return false;
        }
        return !this.onGround;
    }

    public abstract double getInitialMotionY();

    @Override
    public void tickInAir() {
        if (this.world.isRemote) {
            boolean shouldMove = this.shouldMove();
            if (!shouldMove) {
                this.motionX = 0.0D;
                this.motionY = 0.0D;
                this.motionZ = 0.0D;
            } else if (!this.lastShouldMove) {
                this.motionY = this.getInitialMotionY();
            }

            this.lastShouldMove = shouldMove;
        }
    }

    @Override
    public ArrayList<Object> getNetworkedData() {
        var objList = new ArrayList<>();

        if (!this.world.isRemote) {
            int cargoLength = this.stacks != null ? this.stacks.size() : 0;
            var fluid = this.fuelTank.getFluid();

            objList.add(cargoLength);
            objList.add(fluid == null ? 0 : fluid.amount);

            this.shouldMoveServer = this.shouldMove();
            objList.add(this.shouldMoveServer);
            objList.add(this.getPassengers().isEmpty() ? -1 : this.getPassengers().getFirst().getEntityId());
        } else {
            this.shouldMoveClient = this.shouldMove();
            objList.add(this.shouldMoveClient);
        }

        this.networkDataChanged = !objList.equals(this.prevData);
        this.prevData = objList;
        return objList;
    }

    @Override
    public boolean networkedDataChanged() {
        return this.networkDataChanged || this.shouldMoveClient == null || this.shouldMoveServer == null;
    }

    @Override
    public boolean canRiderInteract() {
        return true;
    }

    @Override
    public int getPacketTickSpacing() {
        return 2;
    }

    @Override
    public double getPacketSendDistance() {
        return 250.0D;
    }

    @Override
    public void readNetworkedData(ByteBuf buffer) {
        try {
            if (this.world.isRemote) {
                if (!this.hasReceivedPacket) {
                    Galacticraft.packetPipeline.sendToServer(new PacketDynamic(this));
                    this.hasReceivedPacket = true;
                }

                int cargoLength = buffer.readInt();
                if (this.stacks == null || this.stacks.isEmpty()) {
                    this.stacks = NonNullList.withSize(cargoLength, ItemStack.EMPTY);
                    Galacticraft.packetPipeline.sendToServer(new PacketDynamicInventory(this));
                }

                this.fuelTank.setFluid(new FluidStack(GCFluids.fluidFuel, buffer.readInt()));
                this.shouldMoveServer = buffer.readBoolean();

                int shouldBeMountedId = buffer.readInt();
                this.handleClientRiderSync(shouldBeMountedId);
            } else {
                this.shouldMoveClient = buffer.readBoolean();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleClientRiderSync(int shouldBeMountedId) {
        if (this.getPassengers().isEmpty()) {
            if (shouldBeMountedId > -1) {
                mountClientEntity(shouldBeMountedId, false);
            }
        } else if (this.getPassengers().getFirst().getEntityId() != shouldBeMountedId) {
            if (shouldBeMountedId == -1) {
                this.removePassengers();
            } else {
                mountClientEntity(shouldBeMountedId, true);
            }
        }
    }

    private void mountClientEntity(int entityId, boolean forceMode) {
        var clientWorld = FMLClientHandler.instance().getWorldClient();
        Entity entity = clientWorld.getEntityByID(entityId);

        if (entity != null) {
            if (entity.dimension != this.dimension) {
                if (entity instanceof EntityPlayerMP playerMP) {
                    var gameType = playerMP.interactionManager.getGameType().getID();
                    var terrainName = playerMP.world.getWorldInfo().getTerrainType().getName();
                    var difficultyId = playerMP.world.getDifficulty().getId();

                    entity = EntityTransfer.forceRespawnClient(this.dimension, difficultyId, terrainName, gameType);
                    entity.startRiding(this, forceMode);
                    this.syncAdjustFlag = true;
                }
            } else {
                entity.startRiding(this, forceMode);
                this.syncAdjustFlag = true;
            }
        }
    }

    @Override
    public boolean notAllowDamageSource(DamageSource damageSource) {
        return damageSource.isExplosion();
    }

    @Override
    public List<ItemStack> getItemsDropped() {
        return this.stacks;
    }

    @Override
    public int getSizeInventory() {
        return this.stacks.size();
    }

    @Override
    public void setSizeInventory(int size) {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public double getPacketRange() {
        return 50.0D;
    }

    @Override
    public UUID getOwnerUUID() {
        var passengers = this.getPassengers();
        if (!passengers.isEmpty()) {
            var firstPassenger = passengers.getFirst();
            if (firstPassenger instanceof EntityPlayer) {
                this.persistantRiderUUID = firstPassenger.getPersistentID();
                return this.persistantRiderUUID;
            }
            return null;
        }
        return this.persistantRiderUUID;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender() {
        double height = Math.min(255.0D, this.posY + (double) this.getEyeHeight());
        var blockpos = new BlockPos(this.posX, height, this.posZ);
        return this.world.isBlockLoaded(blockpos) ? this.world.getCombinedLight(blockpos, 0) : 0;
    }
}