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
import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.api.entity.IEntityNoisy;
import micdoodle8.mods.galacticraft.api.entity.ILandable;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.api.tile.ILandingPadAttachable;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.IOrbitDimension;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.BlockLandingPadFull;
import micdoodle8.mods.galacticraft.core.client.sounds.SoundUpdaterRocket;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.event.EventLandingPadRemoval;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.tile.TileEntityLandingPad;
import micdoodle8.mods.galacticraft.core.util.*;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.block.Block;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Do not include this prefab class in your released mod download.
 */
public abstract class EntityAutoRocket extends EntitySpaceshipBase implements ILandable, IInventory, IEntityNoisy {
    private static final Class<?> CONTROLLER_CLASS = TileEntityLaunchController.class;
    private static final Method VALID_FREQUENCY_METHOD;
    private static final Field DEST_FREQUENCY_FIELD;
    private static final Field FREQUENCY_FIELD;
    private static final Field CONTROL_ENABLED_FIELD;
    private static final Field LAUNCH_DROPDOWN_SELECTION_FIELD;

    static {
        Method validFreq = null;
        Field destFreq = null;
        Field freq = null;
        Field controlEnabled = null;
        Field launchDropdown = null;
        try {
            validFreq = CONTROLLER_CLASS.getMethod("validFrequency");
            destFreq = CONTROLLER_CLASS.getField("destFrequency");
            freq = CONTROLLER_CLASS.getField("frequency");
            controlEnabled = CONTROLLER_CLASS.getField("controlEnabled");
            launchDropdown = CONTROLLER_CLASS.getField("launchDropdownSelection");
        } catch (Exception e) {
            Galacticraft.LOGGER.error("Failed to cache TileEntityLaunchController reflection fields", e);
        }
        VALID_FREQUENCY_METHOD = validFreq;
        DEST_FREQUENCY_FIELD = destFreq;
        FREQUENCY_FIELD = freq;
        CONTROL_ENABLED_FIELD = controlEnabled;
        LAUNCH_DROPDOWN_SELECTION_FIELD = launchDropdown;
    }

    public int destinationFrequency = -1;
    public BlockPos targetVec;
    public int targetDimension;
    public EnumAutoLaunch autoLaunchSetting;
    public int autoLaunchCountdown;
    public String statusMessage;
    public String statusColour;
    public int statusMessageCooldown;
    public int lastStatusMessageCooldown;
    public boolean statusValid;
    protected NonNullList<ItemStack> stacks;
    protected double lastMotionY;
    protected double lastLastMotionY;
    protected ITickable rocketSoundUpdater;
    private IFuelDock landingPad;
    private BlockVec3 activeLaunchController;
    @Setter
    private boolean waitForPlayer;
    private boolean rocketSoundToStop = false;

    public EntityAutoRocket(World world) {
        super(world);
        if (world != null && world.isRemote) {
            Galacticraft.packetPipeline.sendToServer(new PacketDynamic(this));
        }
    }

    public EntityAutoRocket(World world, double posX, double posY, double posZ) {
        this(world);
        this.setSize(0.98F, 2F);
        this.setPosition(posX, posY, posZ);
        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;
        this.prevPosX = posX;
        this.prevPosY = posY;
        this.prevPosZ = posZ;
    }

    public boolean checkLaunchValidity() {
        this.statusMessageCooldown = 40;

        if (this.hasValidFuel()) {
            if (this.launchPhase == EnumLaunchPhase.UNIGNITED.ordinal() && !this.world.isRemote) {
                if (!this.setFrequency()) {
                    this.destinationFrequency = -1;
                    this.statusMessage = "%s#%s".formatted(I18n.format("gui.message.frequency.name"), I18n.format("gui.message.not_set.name"));
                    this.statusColour = "§c";
                    return false;
                } else {
                    this.statusMessage = I18n.format("gui.message.success.name");
                    this.statusColour = "§a";
                    return true;
                }
            }
        } else {
            this.destinationFrequency = -1;
            this.statusMessage = "%s#%s".formatted(I18n.format("gui.message.not_enough.name"), I18n.format("gui.message.fuel.name"));
            this.statusColour = "§c";
            return false;
        }

        this.destinationFrequency = -1;
        return false;
    }

    public boolean setFrequency() {
        if (this.activeLaunchController != null) {
            TileEntity launchController = this.activeLaunchController.getTileEntity(this.world);
            if (CONTROLLER_CLASS.isInstance(launchController) && VALID_FREQUENCY_METHOD != null && DEST_FREQUENCY_FIELD != null) {
                try {
                    Boolean valid = (Boolean) VALID_FREQUENCY_METHOD.invoke(launchController);
                    if (Boolean.TRUE.equals(valid)) {
                        int controllerFrequency = DEST_FREQUENCY_FIELD.getInt(launchController);
                        boolean foundPad = this.setTarget(false, controllerFrequency);

                        if (foundPad) {
                            this.destinationFrequency = controllerFrequency;
                            Galacticraft.LOGGER.debug("Rocket under launch control: going to target frequency {}", controllerFrequency);
                            return true;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        this.destinationFrequency = -1;
        return false;
    }

    protected boolean setTarget(boolean doSet, int destFreq) {
        WorldServer[] servers = GCCoreUtil.getWorldServerList(this.world);
        for (var serverWorld : servers) {
            try {
                // 优化：避免并发拷贝 List，直接索引访问减少 GC 开销
                List<TileEntity> tileEntities = serverWorld.loadedTileEntityList;
                for (int i = 0; i < tileEntities.size(); i++) {
                    TileEntity tile = tileEntities.get(i);
                    if (!CONTROLLER_CLASS.isInstance(tile)) {
                        continue;
                    }

                    tile = serverWorld.getTileEntity(tile.getPos());
                    if (!CONTROLLER_CLASS.isInstance(tile) || FREQUENCY_FIELD == null) {
                        continue;
                    }

                    int controllerFrequency = FREQUENCY_FIELD.getInt(tile);

                    if (destFreq == controllerFrequency) {
                        boolean targetSet = false;

                        blockLoop:
                        for (int x = -2; x <= 2; x++) {
                            for (int z = -2; z <= 2; z++) {
                                BlockPos pos = tile.getPos().add(x, 0, z);
                                Block block = serverWorld.getBlockState(pos).getBlock();

                                if (block instanceof BlockLandingPadFull) {
                                    if (doSet) {
                                        this.targetVec = pos;
                                    }
                                    targetSet = true;
                                    break blockLoop;
                                }
                            }
                        }

                        if (doSet) {
                            this.targetDimension = tile.getWorld().provider.getDimension();
                        }

                        if (!targetSet) {
                            if (doSet) {
                                this.targetVec = null;
                            }
                            return false;
                        } else {
                            return true;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return false;
    }

    @Override
    public int getScaledFuelLevel(int scale) {
        if (this.getFuelTankCapacity() <= 0) {
            return 0;
        }
        return this.fuelTank.getFluidAmount() * scale / this.getFuelTankCapacity() / ConfigManagerCore.compatibility.rocketFuelFactor;
    }

    @Override
    public void onUpdate() {
        if (this.world.isRemote && this.addedToChunk && !CompatibilityManager.isCubicChunksLoaded) {
            var chunk = this.world.getChunk(this.chunkCoordX, this.chunkCoordZ);
            int cx = MathHelper.floor(this.posX) >> 4;
            int cz = MathHelper.floor(this.posZ) >> 4;
            if (chunk.isLoaded() && this.chunkCoordX == cx && this.chunkCoordZ == cz) {
                boolean found = false;
                var mapEntities = chunk.getEntityLists()[this.chunkCoordY];
                for (var ent : mapEntities) {
                    if (ent == this) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    chunk.addEntity(this);
                }
            }
        }

        if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.hasValidFuel()) {
            if (this.targetVec != null) {
                double yDiff = this.posY - this.getOnPadYOffset() - this.targetVec.getY();
                this.motionY = Math.max(-2.0, (yDiff - 0.04) / -55.0);

                double diffX = this.posX - this.targetVec.getX() - 0.5D;
                double diffZ = this.posZ - this.targetVec.getZ() - 0.5D;

                double motX = (diffX > 0D) ? Math.max(-0.1, diffX / -100.0D) : ((diffX < 0D) ? Math.min(0.1, diffX / -100.0D) : 0D);
                double motZ = (diffZ > 0D) ? Math.max(-0.1, diffZ / -100.0D) : ((diffZ < 0D) ? Math.min(0.1, diffZ / -100.0D) : 0D);

                if (motZ != 0D || motX != 0D) {
                    double angleYaw = Math.atan(motZ / motX);
                    double signed = motX < 0 ? 50D : -50D;
                    double anglePitch = Math.atan(Math.sqrt(motZ * motZ + motX * motX) / signed) * 100D;
                    this.rotationYaw = (float) angleYaw * Constants.RADIANS_TO_DEGREES;
                    this.rotationPitch = (float) anglePitch * Constants.RADIANS_TO_DEGREES;
                } else {
                    this.rotationPitch = 0F;
                }

                if (yDiff > 1D && yDiff < 4D) {
                    var nearbyRockets = this.world.getEntitiesInAABBexcluding(this, this.getEntityBoundingBox().offset(0D, -3D, 0D), (Predicate<? super Entity>) EntitySpaceshipBase.rocketSelector);
                    for (var entity : nearbyRockets) {
                        if (entity instanceof EntitySpaceshipBase rocket) {
                            rocket.dropShipAsItem();
                            rocket.setDead();
                        }
                    }
                }

                if (yDiff < 0.4) {
                    int yMin = MathHelper.floor(this.getEntityBoundingBox().minY - this.getOnPadYOffset() - 0.45D) - 2;
                    int yMax = MathHelper.floor(this.getEntityBoundingBox().maxY) + 1;
                    int zMin = MathHelper.floor(this.posZ) - 1;
                    int zMax = MathHelper.floor(this.posZ) + 1;

                    for (int x = MathHelper.floor(this.posX) - 1; x <= MathHelper.floor(this.posX) + 1; x++) {
                        for (int z = zMin; z <= zMax; z++) {
                            for (int y = yMin; y <= yMax; y++) {
                                if (this.world.getTileEntity(new BlockPos(x, y, z)) instanceof IFuelDock) {
                                    this.rotationPitch = 0F;
                                    this.failRocket();
                                }
                            }
                        }
                    }
                }
            }
        }

        super.onUpdate();

        if (!this.world.isRemote) {
            if (this.statusMessageCooldown > 0) {
                this.statusMessageCooldown--;
            }

            if (this.statusMessageCooldown == 0 && this.lastStatusMessageCooldown > 0 && this.statusValid) {
                this.autoLaunch();
            }

            if (this.autoLaunchCountdown > 0 && (!(this instanceof EntityTieredRocket) || !this.getPassengers().isEmpty())) {
                if (--this.autoLaunchCountdown <= 0) {
                    this.autoLaunch();
                }
            }

            if (this.autoLaunchSetting == EnumAutoLaunch.ROCKET_IS_FUELED && this.fuelTank.getFluidAmount() == this.fuelTank.getCapacity() && (!(this instanceof EntityTieredRocket) || !this.getPassengers().isEmpty())) {
                this.autoLaunch();
            }

            if (this.autoLaunchSetting == EnumAutoLaunch.INSTANT) {
                if (this.autoLaunchCountdown == 0 && (!(this instanceof EntityTieredRocket) || !this.getPassengers().isEmpty())) {
                    this.autoLaunch();
                }
            }

            if (this.autoLaunchSetting == EnumAutoLaunch.REDSTONE_SIGNAL && this.ticks % 11 == 0 && this.activeLaunchController != null) {
                if (RedstoneUtil.isBlockReceivingRedstone(this.world, this.activeLaunchController.toBlockPos())) {
                    this.autoLaunch();
                }
            }

            if (this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal()) {
                this.setPad(null);
            } else if (this.launchPhase == EnumLaunchPhase.UNIGNITED.ordinal() && this.landingPad != null && this.ticks % 17 == 0) {
                this.updateControllerSettings(this.landingPad);
            }

            this.lastStatusMessageCooldown = this.statusMessageCooldown;
        }

        if (this.launchPhase >= EnumLaunchPhase.IGNITED.ordinal()) {
            if (this.rocketSoundUpdater != null) {
                this.rocketSoundUpdater.update();
                this.rocketSoundToStop = true;
            }
        } else if (this.rocketSoundToStop) {
            this.stopRocketSound();
            if (this.rocketSoundUpdater != null) {
                FMLClientHandler.instance().getClient().getSoundHandler().stopSound((ISound) rocketSoundUpdater);
            }
            this.rocketSoundUpdater = null;
        }
    }

    @Override
    protected boolean shouldMoveClientSide() {
        return false;
    }

    private void autoLaunch() {
        if (this.autoLaunchSetting != null) {
            if (this.activeLaunchController != null) {
                TileEntity tile = this.activeLaunchController.getTileEntity(this.world);

                if (CONTROLLER_CLASS.isInstance(tile) && CONTROL_ENABLED_FIELD != null) {
                    Boolean autoLaunchEnabled = null;
                    try {
                        autoLaunchEnabled = CONTROL_ENABLED_FIELD.getBoolean(tile);
                    } catch (Exception ignored) {
                    }

                    if (Boolean.TRUE.equals(autoLaunchEnabled)) {
                        if (this.fuelTank.getFluidAmount() > this.fuelTank.getCapacity() * 2 / 5) {
                            this.ignite();
                        } else {
                            this.failMessageInsufficientFuel();
                        }
                    } else {
                        this.failMessageLaunchController();
                    }
                }
            }
            this.autoLaunchSetting = null;
        } else {
            this.ignite();
        }
    }

    public boolean igniteWithResult() {
        if (this.setFrequency() || this.isPlayerRocket()) {
            super.ignite();
            this.activeLaunchController = null;
            return true;
        }
        this.activeLaunchController = null;
        return false;
    }

    @Override
    public void ignite() {
        this.igniteWithResult();
    }

    public abstract boolean isPlayerRocket();

    @Override
    public void landEntity(BlockPos pos) {
        if (this.world.getTileEntity(pos) instanceof IFuelDock dock && this.isDockValid(dock)) {
            if (!this.world.isRemote) {
                if (dock.getDockedEntity() instanceof EntitySpaceshipBase spaceship && spaceship != this) {
                    spaceship.dropShipAsItem();
                    spaceship.setDead();
                }
                this.setPad(dock);
            }
            this.onRocketLand(pos);
        }
    }

    public void updateControllerSettings(IFuelDock dock) {
        HashSet<ILandingPadAttachable> connectedTiles = dock.getConnectedTiles();

        try {
            for (ILandingPadAttachable updatedTile : connectedTiles) {
                if (CONTROLLER_CLASS.isInstance(updatedTile) && CONTROL_ENABLED_FIELD != null && LAUNCH_DROPDOWN_SELECTION_FIELD != null) {
                    boolean autoLaunchEnabled = CONTROL_ENABLED_FIELD.getBoolean(updatedTile);
                    this.activeLaunchController = new BlockVec3((TileEntity) updatedTile);

                    if (autoLaunchEnabled) {
                        this.autoLaunchSetting = EnumAutoLaunch.values()[LAUNCH_DROPDOWN_SELECTION_FIELD.getInt(updatedTile)];

                        // Java 14+ 现代 Switch 表达式重构
                        switch (this.autoLaunchSetting) {
                            case INSTANT -> {
                                if (this.autoLaunchCountdown <= 0 || this.autoLaunchCountdown > 12) {
                                    this.autoLaunchCountdown = 12;
                                }
                            }
                            case TIME_10_SECONDS -> {
                                if (this.autoLaunchCountdown <= 0 || this.autoLaunchCountdown > 200) {
                                    this.autoLaunchCountdown = 200;
                                }
                            }
                            case TIME_30_SECONDS -> {
                                if (this.autoLaunchCountdown <= 0 || this.autoLaunchCountdown > 600) {
                                    this.autoLaunchCountdown = 600;
                                }
                            }
                            case TIME_1_MINUTE -> {
                                if (this.autoLaunchCountdown <= 0 || this.autoLaunchCountdown > 1200) {
                                    this.autoLaunchCountdown = 1200;
                                }
                            }
                            default -> {}
                        }
                    } else {
                        this.autoLaunchSetting = null;
                        this.autoLaunchCountdown = 0;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void onRocketLand(BlockPos pos) {
        this.setPositionAndRotation(pos.getX() + 0.5, pos.getY() + 0.4D + this.getOnPadYOffset(), pos.getZ() + 0.5, this.rotationYaw, 0.0F);
        this.stopRocketSound();
        if (this.rocketSoundUpdater != null) {
            FMLClientHandler.instance().getClient().getSoundHandler().stopSound((ISound) rocketSoundUpdater);
        }
        this.rocketSoundUpdater = null;
    }

    public void stopRocketSound() {
        if (this.rocketSoundUpdater instanceof SoundUpdaterRocket soundUpdater) {
            soundUpdater.stopRocketSound();
        }
        this.rocketSoundToStop = false;
    }

    @Override
    public void setDead() {
        super.setDead();
        if (this.rocketSoundUpdater != null) {
            this.rocketSoundUpdater.update();
        }
    }

    @Override
    public void decodePacketdata(ByteBuf buffer) {
        if (!this.world.isRemote) {
            double clientPosY = buffer.readDouble();
            if (!Double.isNaN(clientPosY) && this.hasValidFuel()) {
                if (this.launchPhase == EnumLaunchPhase.LAUNCHED.ordinal() && clientPosY > this.posY) {
                    this.motionY += (clientPosY - this.posY) / 40D;
                } else if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && clientPosY < this.posY) {
                    this.motionY += (clientPosY - this.posY) / 40D;
                }
            }
            return;
        }

        int launchPhaseLast = this.launchPhase;
        super.decodePacketdata(buffer);
        this.fuelTank.setFluid(new FluidStack(GCFluids.fluidFuel, buffer.readInt()));
        boolean landingNew = buffer.readBoolean();

        if (landingNew && launchPhaseLast != EnumLaunchPhase.LANDING.ordinal()) {
            if (this.rocketSoundUpdater != null) {
                FMLClientHandler.instance().getClient().getSoundHandler().stopSound((ISound) rocketSoundUpdater);
            }
            this.rocketSoundUpdater = null;
        }

        this.destinationFrequency = buffer.readInt();

        if (buffer.readBoolean()) {
            this.targetVec = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
        }

        double motX = buffer.readDouble() / 8000.0D;
        double motY = buffer.readDouble() / 8000.0D;
        double motZ = buffer.readDouble() / 8000.0D;
        double lastMotY = buffer.readDouble() / 8000.0D;
        double lastLastMotY = buffer.readDouble() / 8000.0D;

        if (!this.hasValidFuel()) {
            this.motionX = motX;
            this.motionY = motY;
            this.motionZ = motZ;
            this.lastMotionY = lastMotY;
            this.lastLastMotionY = lastLastMotY;
        }

        if (this.stacks == null) {
            this.stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
        }

        this.setWaitForPlayer(buffer.readBoolean());

        this.statusMessage = ByteBufUtils.readUTF8String(buffer);
        if (this.statusMessage.isEmpty()) {
            this.statusMessage = null;
        }
        this.statusMessageCooldown = buffer.readInt();
        this.lastStatusMessageCooldown = buffer.readInt();
        this.statusValid = buffer.readBoolean();

        if (this.world.isRemote) {
            int shouldBeMountedId = buffer.readInt();
            if (this.getPassengers().isEmpty()) {
                if (shouldBeMountedId > -1) {
                    var entity = FMLClientHandler.instance().getWorldClient().getEntityByID(shouldBeMountedId);
                    if (entity != null) {
                        if (entity.dimension != this.dimension && entity instanceof EntityPlayerMP playerMP) {
                            entity = WorldUtil.forceRespawnClient(this.dimension, entity.world.getDifficulty().getId(), entity.world.getWorldInfo().getTerrainType().getName(), playerMP.interactionManager.getGameType().getID());
                        }
                        entity.startRiding(this);
                    }
                }
            } else if (this.getPassengers().getFirst().getEntityId() != shouldBeMountedId) {
                if (shouldBeMountedId == -1) {
                    this.removePassengers();
                } else {
                    var entity = FMLClientHandler.instance().getWorldClient().getEntityByID(shouldBeMountedId);
                    if (entity != null) {
                        if (entity.dimension != this.dimension && entity instanceof EntityPlayerMP playerMP) {
                            entity = WorldUtil.forceRespawnClient(this.dimension, entity.world.getDifficulty().getId(), entity.world.getWorldInfo().getTerrainType().getName(), playerMP.interactionManager.getGameType().getID());
                        }
                        entity.startRiding(this);
                    }
                }
            }
        }

        this.statusColour = ByteBufUtils.readUTF8String(buffer);
        if (this.statusColour.isEmpty()) {
            this.statusColour = null;
        }
    }

    @Override
    public void getNetworkedData(ArrayList<Object> list) {
        if (this.world.isRemote) {
            if (this.getPassengers().contains(FMLClientHandler.instance().getClientPlayerEntity()) && this.hasValidFuel()) {
                list.add(this.posY);
            } else {
                list.add(Double.NaN);
            }
        }
        super.getNetworkedData(list);

        list.add(this.fuelTank.getFluidAmount());
        list.add(this.launchPhase == EnumLaunchPhase.LANDING.ordinal());
        list.add(this.destinationFrequency);
        list.add(this.targetVec != null);

        if (this.targetVec != null) {
            list.add(this.targetVec.getX());
            list.add(this.targetVec.getY());
            list.add(this.targetVec.getZ());
        }

        list.add(this.motionX * 8000.0D);
        list.add(this.motionY * 8000.0D);
        list.add(this.motionZ * 8000.0D);
        list.add(this.lastMotionY * 8000.0D);
        list.add(this.lastLastMotionY * 8000.0D);

        list.add(this.getWaitForPlayer());

        list.add(this.statusMessage != null ? this.statusMessage : "");
        list.add(this.statusMessageCooldown);
        list.add(this.lastStatusMessageCooldown);
        list.add(this.statusValid);

        if (!this.world.isRemote) {
            list.add(this.getPassengers().isEmpty() ? -1 : this.getPassengers().getFirst().getEntityId());
        }
        list.add(this.statusColour != null ? this.statusColour : "");
    }

    @Override
    protected void failRocket() {
        this.stopRocketSound();

        if (this.shouldCancelExplosion()) {
            for (int i = -3; i <= 3; i++) {
                BlockPos pos = new BlockPos((int) Math.floor(this.posX), (int) Math.floor(this.posY + i), (int) Math.floor(this.posZ));
                if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null && this.world.getTileEntity(pos) instanceof IFuelDock && this.posY - this.targetVec.getY() < 5) {
                    for (int x = MathHelper.floor(this.posX) - 1; x <= MathHelper.floor(this.posX) + 1; x++) {
                        for (int y = MathHelper.floor(this.posY - 3.0D); y <= MathHelper.floor(this.posY) + 1; y++) {
                            for (int z = MathHelper.floor(this.posZ) - 1; z <= MathHelper.floor(this.posZ) + 1; z++) {
                                BlockPos pos1 = new BlockPos(x, y, z);
                                if (this.world.getTileEntity(pos1) instanceof IFuelDock) {
                                    this.landEntity(pos1);
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal()) {
            super.failRocket();
        }
    }

    protected boolean shouldCancelExplosion() {
        return this.hasValidFuel();
    }

    @Override
    public boolean hasValidFuel() {
        return this.fuelTank.getFluidAmount() > 0;
    }

    public void cancelLaunch() {
        this.setLaunchPhase(EnumLaunchPhase.UNIGNITED);
        this.timeUntilLaunch = 0;
        if (!this.world.isRemote && !this.getPassengers().isEmpty() && this.getPassengers().getFirst() instanceof EntityPlayerMP playerMP) {
            playerMP.sendMessage(new TextComponentString(GCCoreUtil.translate("gui.rocket.warning.nogyroscope")));
        }
    }

    public void failMessageLaunchController() {
        if (!this.world.isRemote && !this.getPassengers().isEmpty() && this.getPassengers().getFirst() instanceof EntityPlayerMP playerMP) {
            playerMP.sendMessage(new TextComponentString(GCCoreUtil.translate("gui.rocket.warning.launchcontroller")));
        }
    }

    public void failMessageInsufficientFuel() {
        if (!this.world.isRemote && !this.getPassengers().isEmpty() && this.getPassengers().getFirst() instanceof EntityPlayerMP playerMP) {
            playerMP.sendMessage(new TextComponentString(GCCoreUtil.translate("gui.rocket.warning.fuelinsufficient")));
        }
    }

    @Override
    public void onLaunch() {
        if ((this.world.provider.getDimension() != Galacticraft.nodeEarth.getDimensionID()) && !(this.world.provider instanceof IGalacticraftWorldProvider)) {
            if (ConfigManagerCore.disableRocketLaunchAllNonGC) {
                this.cancelLaunch();
                return;
            }

            for (int disabledDim : ConfigManagerCore.disableRocketLaunchDimensions) {
                if (disabledDim == this.world.provider.getDimension()) {
                    this.cancelLaunch();
                    return;
                }
            }
        }

        super.onLaunch();

        if (!this.world.isRemote) {
            GCPlayerStats stats = null;

            if (!this.getPassengers().isEmpty()) {
                for (var passenger : this.getPassengers()) {
                    if (passenger instanceof EntityPlayerMP playerMP) {
                        stats = GCPlayerStats.get(playerMP);
                        stats.setLaunchpadStack(null);

                        if (!(this.world.provider instanceof IOrbitDimension)) {
                            stats.setCoordsTeleportedFromX(playerMP.posX);
                            stats.setCoordsTeleportedFromZ(playerMP.posZ);
                        }
                    }
                }

                if (this.getPassengers().getFirst() instanceof EntityPlayerMP mainPlayer) {
                    stats = GCPlayerStats.get(mainPlayer);
                }
            }

            int amountRemoved = 0;

            PADSEARCH:
            for (int x = MathHelper.floor(this.posX) - 1; x <= MathHelper.floor(this.posX) + 1; x++) {
                for (int y = MathHelper.floor(this.posY) - 3; y <= MathHelper.floor(this.posY) + 1; y++) {
                    for (int z = MathHelper.floor(this.posZ) - 1; z <= MathHelper.floor(this.posZ) + 1; z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (this.world.getBlockState(pos).getBlock() instanceof BlockLandingPadFull) {
                            var event = new EventLandingPadRemoval(this.world, pos);
                            MinecraftForge.EVENT_BUS.post(event);

                            if (event.allow) {
                                this.world.setBlockToAir(pos);
                                amountRemoved = 9;
                            }
                            break PADSEARCH;
                        }
                    }
                }
            }

            if (stats != null && amountRemoved == 9) {
                stats.setLaunchpadStack(new ItemStack(GCBlocks.landingPad, 9, 0));
            }

            this.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);

        if (this.fuelTank.getFluid() != null) {
            nbt.setTag("fuelTank", this.fuelTank.writeToNBT(new NBTTagCompound()));
        }

        if (this.getSizeInventory() > 0) {
            ItemStackHelper.saveAllItems(nbt, this.stacks);
        }

        nbt.setBoolean("TargetValid", this.targetVec != null);

        if (this.targetVec != null) {
            nbt.setDouble("targetTileX", this.targetVec.getX());
            nbt.setDouble("targetTileY", this.targetVec.getY());
            nbt.setDouble("targetTileZ", this.targetVec.getZ());
        }

        nbt.setBoolean("WaitingForPlayer", this.getWaitForPlayer());
        nbt.setBoolean("Landing", this.launchPhase == EnumLaunchPhase.LANDING.ordinal());
        nbt.setInteger("AutoLaunchSetting", this.autoLaunchSetting != null ? this.autoLaunchSetting.getIndex() : -1);
        nbt.setInteger("TimeUntilAutoLaunch", this.autoLaunchCountdown);
        nbt.setInteger("DestinationFrequency", this.destinationFrequency);
        if (this.activeLaunchController != null) {
            this.activeLaunchController.writeToNBT(nbt, "ALCat");
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);

        if (nbt.hasKey("fuelTank")) {
            this.fuelTank.readFromNBT(nbt.getCompoundTag("fuelTank"));
        }

        if (this.getSizeInventory() > 0) {
            this.stacks = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
            ItemStackHelper.loadAllItems(nbt, this.stacks);
        }

        if (nbt.getBoolean("TargetValid") && nbt.hasKey("targetTileX")) {
            this.targetVec = new BlockPos(MathHelper.floor(nbt.getDouble("targetTileX")), MathHelper.floor(nbt.getDouble("targetTileY")), MathHelper.floor(nbt.getDouble("targetTileZ")));
        }

        this.setWaitForPlayer(nbt.getBoolean("WaitingForPlayer"));
        int autoLaunchValue = nbt.getInteger("AutoLaunchSetting");
        this.autoLaunchSetting = autoLaunchValue == -1 ? null : EnumAutoLaunch.values()[autoLaunchValue];
        this.autoLaunchCountdown = nbt.getInteger("TimeUntilAutoLaunch");
        this.destinationFrequency = nbt.getInteger("DestinationFrequency");
        this.activeLaunchController = BlockVec3.readFromNBT(nbt, "ALCat");
    }

    @Override
    public int addFuel(FluidStack liquid, boolean doFill) {
        return FluidUtil.fillWithGCFuel(this.fuelTank, liquid, doFill);
    }

    @Override
    public FluidStack removeFuel(int amount) {
        return this.fuelTank.drain(amount * ConfigManagerCore.compatibility.rocketFuelFactor, true);
    }

    @Override
    public void setPad(IFuelDock pad) {
        this.landingPad = pad;
        if (pad != null) {
            pad.dockEntity(this);
            if (this.launchPhase != EnumLaunchPhase.IGNITED.ordinal()) {
                this.setLaunchPhase(EnumLaunchPhase.UNIGNITED);
                this.targetVec = null;
                this.updateControllerSettings(pad);
            }
        }
    }

    @Override
    public IFuelDock getLandingPad() {
        return this.landingPad;
    }

    @Override
    public int getMaxFuel() {
        return this.fuelTank.getCapacity();
    }

    @Override
    public boolean isDockValid(IFuelDock dock) {
        return dock instanceof TileEntityLandingPad;
    }

    @Override
    public EnumCargoLoadingState addCargo(ItemStack stack, boolean doAdd) {
        if (this.getSizeInventory() <= 3) {
            if (this.autoLaunchSetting == EnumAutoLaunch.CARGO_IS_FULL) {
                this.autoLaunch();
            }
            return EnumCargoLoadingState.NOINVENTORY;
        }

        for (int count = 0; count < this.stacks.size() - 2; count++) {
            ItemStack stackAt = this.stacks.get(count);

            if (!stackAt.isEmpty() && stackAt.getItem() == stack.getItem() && stackAt.getItemDamage() == stack.getItemDamage() && stackAt.getCount() < stackAt.getMaxStackSize()) {
                if (stackAt.getCount() + stack.getCount() <= stackAt.getMaxStackSize()) {
                    if (doAdd) {
                        stackAt.grow(stack.getCount());
                        this.markDirty();
                    }
                    return EnumCargoLoadingState.SUCCESS;
                } else {
                    int origSize = stackAt.getCount();
                    int surplus = origSize + stack.getCount() - stackAt.getMaxStackSize();

                    if (doAdd) {
                        stackAt.setCount(stackAt.getMaxStackSize());
                        this.markDirty();
                    }

                    stack.setCount(surplus);
                    if (this.addCargo(stack, doAdd) == EnumCargoLoadingState.SUCCESS) {
                        return EnumCargoLoadingState.SUCCESS;
                    }

                    stackAt.setCount(origSize);
                    if (this.autoLaunchSetting == EnumAutoLaunch.CARGO_IS_FULL) {
                        this.autoLaunch();
                    }
                    return EnumCargoLoadingState.FULL;
                }
            }
        }

        for (int count = 0; count < this.stacks.size() - 2; count++) {
            ItemStack stackAt = this.stacks.get(count);
            if (stackAt.isEmpty()) {
                if (doAdd) {
                    this.stacks.set(count, stack);
                    this.markDirty();
                }
                return EnumCargoLoadingState.SUCCESS;
            }
        }

        if (this.autoLaunchSetting == EnumAutoLaunch.CARGO_IS_FULL) {
            this.autoLaunch();
        }

        return EnumCargoLoadingState.FULL;
    }

    @Override
    public RemovalResult removeCargo(boolean doRemove) {
        for (int i = 0; i < this.stacks.size() - 2; i++) {
            ItemStack stackAt = this.stacks.get(i);

            if (!stackAt.isEmpty()) {
                ItemStack resultStack = stackAt.copy();
                resultStack.setCount(1);

                if (doRemove) {
                    stackAt.shrink(1);
                    this.markDirty();
                }
                return new RemovalResult(EnumCargoLoadingState.SUCCESS, resultStack);
            }
        }

        if (this.autoLaunchSetting == EnumAutoLaunch.CARGO_IS_UNLOADED) {
            this.autoLaunch();
        }

        return new RemovalResult(EnumCargoLoadingState.EMPTY, ItemStack.EMPTY);
    }

    @Override
    @Nonnull
    public ItemStack getStackInSlot(int index) {
        return (this.stacks == null) ? ItemStack.EMPTY : this.stacks.get(index);
    }

    @Override
    @Nonnull
    public ItemStack decrStackSize(int index, int count) {
        ItemStack itemstack = ItemStackHelper.getAndSplit(this.stacks, index, count);
        if (!itemstack.isEmpty()) {
            this.markDirty();
        }
        return itemstack;
    }

    @Override
    @Nonnull
    public ItemStack removeStackFromSlot(int index) {
        return ItemStackHelper.getAndRemove(this.stacks, index);
    }

    @Override
    public void setInventorySlotContents(int index, @Nonnull ItemStack stack) {
        this.stacks.set(index, stack);
        if (stack.getCount() > this.getInventoryStackLimit()) {
            stack.setCount(this.getInventoryStackLimit());
        }
        this.markDirty();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer entityplayer) {
        return !this.isDead && entityplayer.getDistanceSq(this) <= 64.0D;
    }

    @Override
    public boolean isItemValidForSlot(int i, ItemStack itemstack) {
        return false;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isEmpty() {
        if (this.stacks == null) {
            return true;
        }
        for (var itemstack : this.stacks) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void openInventory(@Nonnull EntityPlayer player) {}

    @Override
    public void closeInventory(@Nonnull EntityPlayer player) {}

    @Override
    public int getField(int id) { return 0; }

    @Override
    public void setField(int id, int value) {}

    @Override
    public int getFieldCount() { return 0; }

    @Override
    public void clear() {}

    @Override
    public void onPadDestroyed() {
        if (!this.isDead && this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal()) {
            this.dropShipAsItem();
            this.setDead();
        }
    }

    @Override
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItemList) {
        if (this.stacks != null) {
            for (var item : this.stacks) {
                if (item != null && !item.isEmpty()) {
                    droppedItemList.add(item);
                }
            }
        }
        return droppedItemList;
    }

    public boolean getWaitForPlayer() {
        return this.waitForPlayer;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ITickable getSoundUpdater() {
        return this.rocketSoundUpdater;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ISound setSoundUpdater(EntityPlayerSP player) {
        this.rocketSoundUpdater = new SoundUpdaterRocket(player, this);
        return (ISound) this.rocketSoundUpdater;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRender3d(double x, double y, double z) {
        double d0 = this.posX - x;
        double d1 = this.posY - y;
        double d2 = this.posZ - z;
        return (d0 * d0 + d1 * d1 + d2 * d2) < Constants.RENDERDISTANCE_LONG;
    }

    @Override
    public boolean inFlight() {
        return this.getLaunched();
    }

    public enum EnumAutoLaunch {
        CARGO_IS_UNLOADED(0, "cargo_unloaded"),
        CARGO_IS_FULL(1, "cargo_full"),
        ROCKET_IS_FUELED(2, "fully_fueled"),
        INSTANT(3, "instant"),
        TIME_10_SECONDS(4, "ten_sec"),
        TIME_30_SECONDS(5, "thirty_sec"),
        TIME_1_MINUTE(6, "one_min"),
        REDSTONE_SIGNAL(7, "redstone_sig");

        @Getter
        private final int index;
        private final String title;

        EnumAutoLaunch(int index, String title) {
            this.index = index;
            this.title = title;
        }

        public String getTitle() {
            return GCCoreUtil.translate("gui.message.%s.name".formatted(this.title));
        }
    }
}