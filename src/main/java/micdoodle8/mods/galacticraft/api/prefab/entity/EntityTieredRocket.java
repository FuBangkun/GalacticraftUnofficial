/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.entity;

import io.netty.buffer.ByteBuf;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.entity.IDockable;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.api.entity.IWorldTransferCallback;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.IExitHeight;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.api.util.GalacticraftDimensionUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.EntityTransfer;
import micdoodle8.mods.galacticraft.core.util.CelestialSelectionUtil;
import micdoodle8.mods.galacticraft.mixin.early.WorldProviderAccessor;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Do not include this prefab class in your released mod download.
 */
public abstract class EntityTieredRocket extends EntityAutoRocket implements IRocketType, IDockable, IWorldTransferCallback, ICameraZoomEntity {

    /**
     * Physical propulsion parameters for a rocket tier.
     *
     * @param maxSpeed     maximum climb speed in normal atmosphere
     * @param vacuumSpeed  maximum climb speed in vacuum (no atmosphere)
     * @param cosMultiplier multiplier applied to the pitch-based thrust scalar
     * @param fuelDivisor  divisor used to compute fuel consumption interval
     */
    public record RocketPropulsion(double maxSpeed, double vacuumSpeed, double cosMultiplier, int fuelDivisor) {}

    /**
     * Shared, reusable rider array containing a single null element.
     * EffectHandler.spawnParticle accesses otherInfo[0] directly, so the array must have length >= 1.
     * Using a static constant avoids allocating a new Object[] every tick (GC pressure elimination).
     */
    protected static final Object[] EMPTY_RIDER = new Object[1];

    // --- ThreadLocal Vector3 pools: 0 GC allocation for particle positions/motions ---
    // Client rendering is single-threaded per rocket, so ThreadLocal avoids cross-thread contamination
    // while eliminating dozens of `new Vector3()` allocations per tick per rocket.

    /** Reusable position vector for spawnParticle calls. */
    protected static final ThreadLocal<Vector3> SHARED_POS = ThreadLocal.withInitial(Vector3::new);

    /** Reusable motion vector for spawnParticle calls. */
    protected static final ThreadLocal<Vector3> SHARED_MOTION = ThreadLocal.withInitial(Vector3::new);

    static boolean preGenInProgress = false;

    private final List<BlockVec3> preGenList = new ArrayList<>();
    public EnumRocketType rocketType;
    public float rumble;
    public int launchCooldown;
    private Iterator<BlockVec3> preGenIterator = null;

    public EntityTieredRocket(World par1World) {
        super(par1World);
        this.setSize(0.98F, 4F);
    }

    public EntityTieredRocket(World world, double posX, double posY, double posZ) {
        super(world, posX, posY, posZ);
    }

    public void igniteCheckingCooldown() {
        if (!this.world.isRemote && this.launchCooldown <= 0) {
            this.initiatePlanetsPreGen(this.chunkCoordX, this.chunkCoordZ);
            this.ignite();
        }
    }

    private void initiatePlanetsPreGen(int cx, int cz) {
        this.preGenList.clear();

        if (this.destinationFrequency == -1 && !preGenInProgress) {
            var toPreGen = new ArrayList<Integer>();
            for (CelestialNode planet : GalaxyRegistry.getPlanets()) {
                if (planet.getDimensionID() == this.dimension) {
                    continue;
                }
                var land = planet.getTrait(LandableTrait.class);
                int tierRequired = land != null ? land.getTierRequired() : 0;
                if (planet.isReachable() && tierRequired <= this.getRocketTier() && !"planet.asteroids".equals(planet.getTranslationKey())) {
                    toPreGen.add(planet.getDimensionID());
                }
            }

            if (!toPreGen.isEmpty()) {
                for (var dimID : toPreGen) {
                    this.preGenList.add(new BlockVec3(cx, dimID, cz));
                    if (ConfigManagerCore.general.enableDebug) {
                        Galacticraft.LOGGER.info("Starting terrain pregen for dimension {} at {}, {}", dimID, cx * 16 + 8, cz * 16 + 8);
                    }
                }

                for (int r = 1; r < 12; r++) {
                    int xmin = cx - r;
                    int xmax = cx + r;
                    int zmin = cz - r;
                    int zmax = cz + r;
                    for (int i = -r; i < r; i++) {
                        for (var dimID : toPreGen) {
                            this.preGenList.add(new BlockVec3(xmin, dimID, cz + i));
                            this.preGenList.add(new BlockVec3(xmax, dimID, cz - i));
                            this.preGenList.add(new BlockVec3(cx - i, dimID, zmin));
                            this.preGenList.add(new BlockVec3(cx + i, dimID, zmax));
                        }
                    }
                }
                this.preGenIterator = this.preGenList.iterator();
                preGenInProgress = true;
            }
        } else {
            this.preGenIterator = null;
        }
    }

    @Override
    public void onUpdate() {
        if (this.getWaitForPlayer()) {
            if (!this.getPassengers().isEmpty()) {
                var passenger = this.getPassengers().getFirst();
                if (this.ticks >= 40) {
                    if (!this.world.isRemote) {
                        this.removePassengers();
                        passenger.startRiding(this, true);
                        Galacticraft.LOGGER.debug("Remounting player in rocket.");
                    }

                    this.setWaitForPlayer(false);
                    this.motionY = -0.5D;
                } else {
                    this.motionX = this.motionY = this.motionZ = 0.0D;
                    passenger.motionX = passenger.motionY = passenger.motionZ = 0;
                }
            } else {
                this.motionX = this.motionY = this.motionZ = 0.0D;
            }
        }

        super.onUpdate();

        if (!this.world.isRemote) {
            if (this.launchCooldown > 0) {
                this.launchCooldown--;
            }

            if (this.preGenIterator != null) {
                if (this.preGenIterator.hasNext()) {
                    if (this.world instanceof WorldServer worldServer) {
                        var mcserver = worldServer.getMinecraftServer();
                        var coords = this.preGenIterator.next();
                        var targetWorld = mcserver.getWorld(coords.y);
                        if (targetWorld != null) {
                            targetWorld.getChunk(coords.x, coords.z);

                            if (this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal() && this.preGenIterator.hasNext()) {
                                coords = this.preGenIterator.next();
                                var nextWorld = mcserver.getWorld(coords.y);
                                if (nextWorld != null) {
                                    nextWorld.getChunk(coords.x, coords.z);
                                }
                            }
                        }
                    }
                } else {
                    this.preGenIterator = null;
                    preGenInProgress = false;
                }
            }
        }

        if (this.rumble > 0) {
            this.rumble--;
        } else if (this.rumble < 0) {
            this.rumble++;
        }

        double rumbleAmount = this.rumble / (double) (37 - 5 * Math.max(this.getRocketTier(), 5));
        for (var passenger : this.getPassengers()) {
            passenger.posX += rumbleAmount;
            passenger.posZ += rumbleAmount;
        }

        if (this.launchPhase >= EnumLaunchPhase.IGNITED.ordinal()) {
            this.performHurtAnimation();
            this.rumble = (float) this.rand.nextInt(3) - 3;
        }

        if (!this.world.isRemote) {
            this.lastLastMotionY = this.lastMotionY;
            this.lastMotionY = this.motionY;
        }
    }

    @Override
    public void decodePacketdata(ByteBuf buffer) {
        this.rocketType = EnumRocketType.values()[buffer.readInt()];
        super.decodePacketdata(buffer);

        if (buffer.readBoolean()) {
            this.posX = buffer.readDouble() / 8000.0D;
            this.posY = buffer.readDouble() / 8000.0D;
            this.posZ = buffer.readDouble() / 8000.0D;
        }
    }

    @Override
    public void getNetworkedData(ArrayList<Object> list) {
        if (this.world.isRemote) {
            return;
        }
        list.add(this.rocketType != null ? this.rocketType.getIndex() : 0);
        super.getNetworkedData(list);

        boolean sendPosUpdates = this.ticks < 25 || this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal();
        list.add(sendPosUpdates);

        if (sendPosUpdates) {
            list.add(this.posX * 8000.0D);
            list.add(this.posY * 8000.0D);
            list.add(this.posZ * 8000.0D);
        }
    }

    @Override
    public void onReachAtmosphere() {
        if (this.destinationFrequency != -1) {
            if (this.world.isRemote) {
                this.stopRocketSound();
                return;
            }

            this.setTarget(true, this.destinationFrequency);

            if (this.targetVec != null) {
                if (this.targetDimension != this.world.provider.getDimension()) {
                    WorldProvider targetDim = GalacticraftDimensionUtil.getProviderForDimensionServer(this.targetDimension);
                    if (targetDim != null && ((WorldProviderAccessor) targetDim).getWorld() instanceof WorldServer targetWorldServer) {
                        boolean dimensionAllowed = this.targetDimension == ConfigManagerCore.dimensions.idDimensionEarth;

                        if (targetDim instanceof IGalacticraftWorldProvider provider) {
                            dimensionAllowed = provider.canSpaceshipTierPass(this.getRocketTier());
                        } else if (ConfigManagerMars.general.launchControllerAllDims) {
                            dimensionAllowed = true;
                        }

                        if (dimensionAllowed) {
                            if (!this.getPassengers().isEmpty()) {
                                for (var passenger : this.getPassengers()) {
                                    if (passenger instanceof EntityPlayerMP playerMP) {
                                        EntityTransfer.transferEntityToDimension(playerMP, this.targetDimension, targetWorldServer, false, this);
                                    }
                                }
                            } else {
                                Entity recreatedEntity = EntityTransfer.transferEntityToDimension(this, this.targetDimension, targetWorldServer, false, null);
                                if (recreatedEntity instanceof EntityAutoRocket rocket) {
                                    rocket.setPosition(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5f);
                                    rocket.setLaunchPhase(EnumLaunchPhase.LANDING);
                                    rocket.setWaitForPlayer(false);
                                } else {
                                    Galacticraft.LOGGER.info("Error: failed to recreate the unmanned rocket in landing mode on target planet.");
                                    if (recreatedEntity != null) {
                                        recreatedEntity.setDead();
                                    }
                                    this.setDead();
                                }
                            }
                            return;
                        }
                    }
                } else {
                    this.setPosition(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                    this.motionX = this.motionZ = 0.0D;
                    this.motionY = 0.1D;
                    for (var passenger : this.getPassengers()) {
                        if (passenger instanceof EntityPlayerMP playerMP) {
                            EntityTransfer.forceMoveEntityToPos(playerMP, (WorldServer) this.world, new Vector3(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F), false);
                            this.setWaitForPlayer(true);
                            Galacticraft.LOGGER.debug("Rocket repositioned, waiting for player");
                        }
                    }
                    this.setLaunchPhase(EnumLaunchPhase.LANDING);
                    return;
                }
            } else {
                Galacticraft.LOGGER.info("Error: the launch controlled rocket failed to find a valid landing spot when it reached space.");
                this.fuelTank.drain(Integer.MAX_VALUE, true);
                int exitHeight = (this.world.provider instanceof IExitHeight exit) ? (int) exit.getYCoordinateToTeleport() : 1200;
                this.posY = Math.max(255, exitHeight - 200);
                return;
            }
        }

        if (!this.world.isRemote) {
            for (var passenger : this.getPassengers()) {
                if (passenger instanceof EntityPlayerMP player) {
                    this.onTeleport(player);
                    var stats = GCPlayerStats.get(player);
                    CelestialSelectionUtil.toCelestialSelection(player, stats, this.getRocketTier());
                }
            }
            this.setDead();
        }
    }

    @Override
    protected boolean shouldCancelExplosion() {
        return this.hasValidFuel() && Math.abs(this.lastLastMotionY) < 4;
    }

    @Override
    protected void onRocketLand(BlockPos pos) {
        super.onRocketLand(pos);
        this.launchCooldown = 40;
    }

    @Override
    public void onLaunch() {
        super.onLaunch();
    }

    @Override
    protected boolean shouldMoveClientSide() {
        return true;
    }

    @Override
    public boolean processInitialInteract(@Nonnull EntityPlayer player, @Nonnull EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND || this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal()) {
            return false;
        }

        if (!this.getPassengers().isEmpty() && this.getPassengers().contains(player)) {
            if (!this.world.isRemote) {
                var stats = GCPlayerStats.get(player);
                if (stats != null) {
                    stats.setChatCooldown(0);
                }
                float heightBefore = this.height;
                this.height /= 2.0F;
                this.removePassengers();
                this.height = heightBefore;
            }
            return true;
        } else if (player instanceof EntityPlayerMP playerMP) {
            if (!this.world.isRemote) {
                Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_DISPLAY_ROCKET_CONTROLS, this.world.provider.getDimension(), new Object[]{}), playerMP);
                var stats = GCPlayerStats.get(playerMP);
                if (stats != null) {
                    stats.setChatCooldown(0);
                }
                playerMP.startRiding(this);
            }
            return true;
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
        return (this.rocketType == null) ? 2 : this.rocketType.getInventorySpace();
    }

    @Override
    public void onWorldTransferred(World world) {
        if (this.targetVec != null) {
            this.setPosition(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
            this.setLaunchPhase(EnumLaunchPhase.LANDING);
            this.setWaitForPlayer(true);
            this.motionX = this.motionY = this.motionZ = 0.0D;
        } else {
            this.setDead();
        }
    }

    @Override
    public float getRotateOffset() {
        return -1.5F;
    }

    @Override
    public boolean isPlayerRocket() {
        return true;
    }

    // --- Template Method Pattern: propulsion configuration ---

    /**
     * @return the physical propulsion parameters for this rocket tier.
     */
    public abstract RocketPropulsion getPropulsion();

    /**
     * @return the Item used when this rocket is dropped as an item or saved to player stats.
     */
    public abstract Item getRocketItem();

    /**
     * Spawns particle effects for this rocket. Subclasses implement their specific flame patterns.
     *
     * @param launched true if the rocket is in launched phase, false if idle/ignited
     */
    protected abstract void spawnParticles(boolean launched);

    /**
     * Zero-allocation particle spawn helper.
     * Uses ThreadLocal Vector3 pools instead of `new Vector3()` — eliminates GC pressure from particle rendering.
     *
     * @param particle the particle name (e.g. "launchFlameLaunched", "launchFlameIdle", "blueflame")
     * @param px       position X
     * @param py       position Y
     * @param pz       position Z
     * @param mx       motion X
     * @param my       motion Y
     * @param mz       motion Z
     * @param rider    the rider array (use {@link #EMPTY_RIDER} when no rider)
     */
    @Override
    protected void spawnFlameFast(String particle, double px, double py, double pz, double mx, double my, double mz, Object[] rider) {
        Vector3 pos = SHARED_POS.get();
        pos.x = px;
        pos.y = py;
        pos.z = pz;
        Vector3 motion = SHARED_MOTION.get();
        motion.x = mx;
        motion.y = my;
        motion.z = mz;
        Galacticraft.proxy.spawnParticle(particle, pos, motion, rider);
    }

    /**
     * Spawns the standard 9-nozzle base flame pattern shared by T1/T2/Cargo rockets.
     * Uses {@link #EMPTY_RIDER} to avoid per-tick Object[] allocation.
     *
     * @param scalar   the directional scalar (2.0 for T1/Cargo, 2.9 for T2)
     * @param yOffset  the y offset from the base y position (e.g. 1.2 for T1, 2.5/1.0 for T2)
     * @param launched whether the rocket is in launched phase (vs idle)
     */
    protected void spawnBaseFlames(double scalar, double yOffset, boolean launched) {
        double sinPitch = Math.sin(this.rotationPitch / Constants.RADIANS_TO_DEGREES_D);
        double x1 = scalar * Math.cos(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double z1 = scalar * Math.sin(this.rotationYaw / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double y1 = scalar * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);

        double y = this.prevPosY + (this.posY - this.prevPosY) + y1 - this.motionY + yOffset;
        double x2 = this.posX + x1 - this.motionX;
        double z2 = this.posZ + z1 - this.motionZ;

        if (launched) {
            // 4 corners with random jitter
            for (double ox : new double[]{0.4, -0.4}) {
                for (double oz : new double[]{0.4, -0.4}) {
                    this.spawnFlameFast("launchFlameLaunched",
                            x2 + (ox > 0 ? this.rand.nextDouble() / 10D * -1 : this.rand.nextDouble() / 10D) + ox,
                            y,
                            z2 + (oz > 0 ? this.rand.nextDouble() / 10D * -1 : this.rand.nextDouble() / 10D) + oz,
                            x1, y1, z1, EMPTY_RIDER);
                }
            }
            // center + 4 cardinal offsets
            this.spawnFlameFast("launchFlameLaunched", x2, y, z2, x1, y1, z1, EMPTY_RIDER);
            this.spawnFlameFast("launchFlameLaunched", x2 + 0.4, y, z2, x1, y1, z1, EMPTY_RIDER);
            this.spawnFlameFast("launchFlameLaunched", x2 - 0.4, y, z2, x1, y1, z1, EMPTY_RIDER);
            this.spawnFlameFast("launchFlameLaunched", x2, y, z2 + 0.4, x1, y1, z1, EMPTY_RIDER);
            this.spawnFlameFast("launchFlameLaunched", x2, y, z2 - 0.4, x1, y1, z1, EMPTY_RIDER);
        } else if (this.ticksExisted % 2 == 0) {
            y += 0.6D;
            double randomMotion = this.rand.nextDouble() / 2.0 - 0.25;
            for (double ox : new double[]{0.4, -0.4}) {
                for (double oz : new double[]{0.4, -0.4}) {
                    this.spawnFlameFast("launchFlameIdle",
                            x2 + (ox > 0 ? this.rand.nextDouble() / 10D * -1 : this.rand.nextDouble() / 10D) + ox,
                            y,
                            z2 + (oz > 0 ? this.rand.nextDouble() / 10D * -1 : this.rand.nextDouble() / 10D) + oz,
                            randomMotion, 0.0, randomMotion, EMPTY_RIDER);
                }
            }
        }
    }

    /**
     * Extracts common drop logic: creates an ItemStack of {@link #getRocketItem()} with the rocket's type index,
     * attaches fuel NBT, and adds it to the drop list.
     */
    @Override
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItems) {
        super.getItemsDropped(droppedItems);
        var rocket = new ItemStack(this.getRocketItem(), 1, this.rocketType.getIndex());
        var nbt = new NBTTagCompound();
        nbt.setInteger("RocketFuel", this.fuelTank.getFluidAmount());
        rocket.setTagCompound(nbt);
        droppedItems.add(rocket);
        return droppedItems;
    }

    /**
     * Saves rocket state to player stats before teleportation. Uses {@link #getRocketItem()} for the item.
     */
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
                stats.setRocketItem(this.getRocketItem());
                stats.setFuelLevel(this.fuelTank.getFluidAmount());
            }
        }
    }

    /**
     * Applies thrust and consumes fuel for the current tick.
     * Shared logic extracted from T1/T2/T3 — uses {@link #getPropulsion()} for tier-specific parameters.
     */
    @Override
    protected void applyThrust() {
        if (this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal() || !this.hasValidFuel()) {
            return;
        }

        var propulsion = this.getPropulsion();

        if (this.launchPhase == EnumLaunchPhase.LAUNCHED.ordinal()) {
            double speedProgress = this.timeSinceLaunch / 150.0D;

            if (this.world.provider instanceof IGalacticraftWorldProvider gcProvider && gcProvider.hasNoAtmosphere()) {
                speedProgress = Math.min(speedProgress * 1.2D, propulsion.vacuumSpeed());
            } else {
                speedProgress = Math.min(speedProgress, propulsion.maxSpeed());
            }

            if (speedProgress != 0.0D) {
                this.motionY = -speedProgress * propulsion.cosMultiplier()
                        * Math.cos((this.rotationPitch - 180.0F) / Constants.RADIANS_TO_DEGREES_D);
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

        int fuelInterval = Math.max(1, MathHelper.floor(propulsion.fuelDivisor() / multiplier));
        if (this.timeSinceLaunch % fuelInterval == 0) {
            this.removeFuel(1);
            if (!this.hasValidFuel()) {
                this.stopRocketSound();
            }
        }
    }
}