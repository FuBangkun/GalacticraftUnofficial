/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.annotations.NetworkedField;
import micdoodle8.mods.galacticraft.api.entity.ILaserTrackableFast;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineTiered;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.tile.IMachineSidesProperties;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityMeteor;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockLaserTurret;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.*;

public class TileEntityLaserTurret extends TileBaseElectricBlockWithInventory implements IMultiBlock, ISidedInventory, IMachineSides {
    private static final float RANGE = 28.0F;
    private static final float METEOR_RANGE = 90.0F;
    private static final int MAX_CHARGE = 10;
    private static final int ENERGY_PER_SHOT = 1500;

    private final List<Entity> tracked = new ArrayList<>();

    @Getter
    private final List<String> players = new ArrayList<>();
    @Getter
    private final List<ResourceLocation> entities = new ArrayList<>();

    @NetworkedField(targetSide = Side.CLIENT)
    public boolean active = false;
    @NetworkedField(targetSide = Side.CLIENT)
    public int targettedEntity = -1;
    @NetworkedField(targetSide = Side.CLIENT)
    public int chargeLevel = 0;
    @NetworkedField(targetSide = Side.CLIENT)
    public boolean blacklistMode = false;
    @NetworkedField(targetSide = Side.CLIENT)
    public boolean targetMeteors = true;
    @NetworkedField(targetSide = Side.CLIENT)
    public boolean alwaysIgnoreSpaceRace = true;
    @NetworkedField(targetSide = Side.CLIENT)
    public int priorityClosest = 1;
    @NetworkedField(targetSide = Side.CLIENT)
    public int priorityLowestHealth = 2;
    @NetworkedField(targetSide = Side.CLIENT)
    public int priorityHighestHealth = 3;

    @SideOnly(Side.CLIENT)
    public float pitch;
    @SideOnly(Side.CLIENT)
    public float yaw;
    @SideOnly(Side.CLIENT)
    public float targetPitch;
    @SideOnly(Side.CLIENT)
    public float targetYaw;
    public int timeSinceShot = -1;

    private boolean initialisedMulti = false;
    private AxisAlignedBB renderAABB;

    @Getter
    private UUID ownerUUID = null;
    private String ownerName = null;
    @Setter
    private SpaceRace ownerSpaceRace = null;

    private MachineSidePack[] machineSides;

    /**
     * Compact record replaces static helper inner class with Lombok annotations
     */
    private record EntityEntrySortable(EntityLivingBase entity, double distance) {}

    public TileEntityLaserTurret() {
        super("tile.laser_turret.name");
        this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void validate() {
        super.validate();
        this.setOwnerUUID(this.ownerUUID);
    }

    @Override
    public void writeExtraNetworkedData(ByteBuf target) {
        if (!this.world.isRemote) {
            target.writeInt(players.size());
            for (String player : players) {
                ByteBufUtils.writeUTF8String(target, player);
            }
            target.writeInt(entities.size());
            for (ResourceLocation res : entities) {
                ByteBufUtils.writeUTF8String(target, res.toString());
            }
            target.writeBoolean(ownerUUID != null);
            if (ownerUUID != null) {
                target.writeLong(ownerUUID.getMostSignificantBits());
                target.writeLong(ownerUUID.getLeastSignificantBits());
            }
        }
    }

    @Override
    public void readExtraNetworkedData(ByteBuf dataStream) {
        if (this.world.isRemote) {
            players.clear();
            int playerSize = dataStream.readInt();
            for (int i = 0; i < playerSize; ++i) {
                players.add(ByteBufUtils.readUTF8String(dataStream));
            }
            entities.clear();
            int entitySize = dataStream.readInt();
            for (int i = 0; i < entitySize; ++i) {
                entities.add(new ResourceLocation(ByteBufUtils.readUTF8String(dataStream)));
            }
            if (dataStream.readBoolean()) {
                ownerUUID = new UUID(dataStream.readLong(), dataStream.readLong());
            }
        }
    }

    public void addPlayer(String player) {
        players.add(player);
    }

    public void addEntity(ResourceLocation entity) {
        entities.add(entity);
    }

    public void removePlayer(String player) {
        players.removeIf(p -> p.equals(player));
    }

    public void removeEntity(ResourceLocation entity) {
        entities.removeIf(e -> e.equals(entity));
    }

    @Override
    public double getPacketRange() {
        return 25.0D;
    }

    public void trackEntity(Entity entity) {
        if (!tracked.contains(entity)) {
            tracked.add(entity);
        }
    }

    private Entity updateTarget() {
        List<EntityEntrySortable> list = new ArrayList<>();

        if (storage.getEnergyStoredGC() > 1000 && !this.getDisabled(0) && !RedstoneUtil.isBlockReceivingRedstone(this.world, this.getPos())) {
            tracked.removeIf(e -> e.isDead);

            for (Entity e : tracked) {
                boolean shouldTarget = !this.blacklistMode;

                switch (e) {
                    case EntityPlayer player -> {
                        if (this.alwaysIgnoreSpaceRace && (player.getUniqueID().equals(this.ownerUUID)
                                || (this.ownerSpaceRace != null && this.ownerSpaceRace.getPlayerNames().contains(player.getName())))) {
                            shouldTarget = false;
                        } else {
                            for (String p : players) {
                                if (p.equalsIgnoreCase(player.getName())) {
                                    shouldTarget = !shouldTarget;
                                }
                            }
                        }
                    }
                    case EntityTameable tameable when tameable.getOwnerId() != null -> {
                        if (tameable.getOwnerId().equals(this.ownerUUID)
                                || (this.alwaysIgnoreSpaceRace && this.ownerSpaceRace != null && tameable.getOwner() != null
                                && this.ownerSpaceRace.getPlayerNames().contains(tameable.getOwner().getName()))) {
                            shouldTarget = false;
                        }
                    }
                    default -> {
                        ResourceLocation location = EntityList.getKey(e.getClass());
                        if (location != null && entities.contains(location)) {
                            shouldTarget = !shouldTarget;
                        }
                    }
                }

                if (shouldTarget) {
                    Vector3 vec = new Vector3(e.posX, e.posY + e.getEyeHeight(), e.posZ);
                    vec.translate(new Vector3(-(pos.getX() + 0.5F), -(pos.getY() + 1.78F), -(pos.getZ() + 0.5F)));
                    Vector3 vecNoHeight = vec.clone();
                    vecNoHeight.y = 0;

                    if ((vec.getMagnitudeSquared() < RANGE * RANGE || (targetMeteors && e instanceof EntityMeteor && vecNoHeight.getMagnitudeSquared() < METEOR_RANGE * METEOR_RANGE))
                            && Math.asin(vec.clone().normalize().y) > -Math.PI / 3.0) {
                        if (e instanceof EntityLivingBase living) {
                            list.add(new EntityEntrySortable(living, vec.getMagnitude()));
                        } else if (targetMeteors && e instanceof EntityMeteor) {
                            return e;
                        }
                    }
                }
            }
        }

        Comparator<EntityEntrySortable> comparator;
        if (priorityClosest < priorityHighestHealth && priorityClosest < priorityLowestHealth) {
            comparator = priorityLowestHealth < priorityHighestHealth
                    ? Comparator.comparingDouble(EntityEntrySortable::distance).thenComparingDouble(entry -> entry.entity().getHealth())
                    : Comparator.comparingDouble(EntityEntrySortable::distance).thenComparingDouble(entry -> entry.entity().getHealth()).reversed();
        } else if (priorityHighestHealth < priorityLowestHealth && priorityHighestHealth < priorityClosest) {
            comparator = Comparator.comparingDouble((EntityEntrySortable entry) -> entry.entity().getHealth()).reversed().thenComparingDouble(EntityEntrySortable::distance);
        } else if (priorityLowestHealth < priorityHighestHealth && priorityLowestHealth < priorityClosest) {
            comparator = Comparator.comparingDouble((EntityEntrySortable entry) -> entry.entity().getHealth()).thenComparingDouble(EntityEntrySortable::distance);
        } else {
            comparator = null;
        }

        if (comparator != null) {
            list.sort(comparator);
        }

        Vec3d startBase = new Vec3d(pos.getX() + 0.5F, pos.getY() + 1.78F, pos.getZ() + 0.5F);
        for (EntityEntrySortable entry : list) {
            EntityLivingBase entity = entry.entity();
            Vec3d end = new Vec3d(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
            Vec3d start = startBase.add(end.add(startBase.scale(-1)).normalize());

            RayTraceResult res = this.world.rayTraceBlocks(start, end, false, true, true);
            if (res == null || res.typeOfHit != RayTraceResult.Type.BLOCK) {
                return entity;
            }
        }

        return null;
    }

    @Override
    public void update() {
        super.update();

        if (!this.initialisedMulti) {
            this.initialisedMulti = this.initialiseMultiTiles(this.getPos(), this.world);
        }

        if (!world.isRemote) {
            if (storage.getEnergyStoredGC() >= ENERGY_PER_SHOT && !this.getDisabled(0) && !RedstoneUtil.isBlockReceivingRedstone(this.world, this.getPos())) {
                if (chargeLevel < MAX_CHARGE) {
                    chargeLevel++;
                }
            } else {
                this.chargeLevel = 0;
            }

            if (ticks % 20 == 0) {
                if (storage.getEnergyStoredGC() >= ENERGY_PER_SHOT && !this.getDisabled(0) && !RedstoneUtil.isBlockReceivingRedstone(this.world, this.getPos())) {
                    for (Entity e : world.loadedEntityList) {
                        if (e instanceof EntityLivingBase || e instanceof ILaserTrackableFast) {
                            this.trackEntity(e);
                        }
                    }
                } else {
                    this.tracked.clear();
                }

                Entity toTarget = updateTarget();

                if (toTarget != null && this.chargeLevel > 0) {
                    active = true;
                    targettedEntity = toTarget.getEntityId();
                } else {
                    active = false;
                    targettedEntity = -1;
                }
            }

            if (chargeLevel >= MAX_CHARGE && targettedEntity != -1) {
                Entity toTarget = this.world.getEntityByID(this.targettedEntity);
                if (toTarget != null) {
                    if (toTarget instanceof EntityLivingBase entityLiving) {
                        entityLiving.attackEntityFrom(DamageSourceGC.laserTurret, 6.0F);
                    } else if (toTarget instanceof EntityMeteor) {
                        toTarget.setDead();
                    }

                    this.world.playSound(null, getPos().up(), GCSounds.laserShoot, SoundCategory.BLOCKS, 1.0F, 1.0F);

                    storage.setEnergyStored(storage.getEnergyStored() - ENERGY_PER_SHOT);
                    chargeLevel = 0;
                }
            } else if (chargeLevel == 3) {
                this.world.playSound(null, getPos().up(), GCSounds.laserCharge, SoundCategory.BLOCKS, 0.6F, 1.5F);
            }
        } else {
            if (chargeLevel > 0 && chargeLevel < MAX_CHARGE) {
                chargeLevel++;
            }

            if (chargeLevel < 5) {
                timeSinceShot = 0;
            }

            timeSinceShot++;

            if (active && targettedEntity != -1) {
                Entity entity = world.getEntityByID(targettedEntity);
                if (entity != null && !entity.isDead) {
                    Vector3 vec = new Vector3(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
                    vec.translate(new Vector3(-(pos.getX() + 0.5F), -(pos.getY() + 1.78F), -(pos.getZ() + 0.5F))).normalize();
                    targetPitch = (float) (Math.asin(vec.y) * (180.0F / Math.PI));

                    targetYaw = (float) ((Math.atan2(vec.x, vec.z) * (180.0F / Math.PI)) + 90.0F);
                    targetYaw = (targetYaw % 360.0F + 360.0F) % 360.0F;

                    targetPitch = Math.clamp(targetPitch, -60.0F, 90.0F);
                }
            } else {
                targetPitch = -45.0F;
            }

            float diffY = targetYaw - yaw;
            if (targetYaw > 270.0F && yaw < 90.0F) {
                yaw += (targetYaw - (yaw + 360.0F)) / 3.0F;
            } else if (targetYaw < 90.0F && yaw > 270.0F) {
                yaw += ((targetYaw + 360.0F) - yaw) / 3.0F;
            } else {
                yaw += diffY / 10.0F;
            }

            float diffP = targetPitch - pitch;
            pitch += diffP / 3.0F;

            yaw = (yaw % 360.0F + 360.0F) % 360.0F;
            pitch = Math.clamp(pitch, -60.0F, 90.0F);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.readMachineSidesFromNBT(nbt);

        NBTTagList playersTag = nbt.getTagList("PlayerList", 10);
        for (int i = 0; i < playersTag.tagCount(); i++) {
            this.players.add(playersTag.getCompoundTagAt(i).getString("PlayerName"));
        }

        NBTTagList entitiesTag = nbt.getTagList("EntitiesList", 10);
        for (int i = 0; i < entitiesTag.tagCount(); i++) {
            this.entities.add(new ResourceLocation(entitiesTag.getCompoundTagAt(i).getString("EntityRes")));
        }

        this.active = nbt.getBoolean("active");
        this.targettedEntity = nbt.getInteger("targettedEntity");
        this.chargeLevel = nbt.getInteger("chargeLevel");
        this.blacklistMode = nbt.getBoolean("blacklistMode");
        this.targetMeteors = nbt.getBoolean("targetMeteors");
        this.alwaysIgnoreSpaceRace = nbt.getBoolean("alwaysIgnoreSpaceRace");
        this.priorityClosest = nbt.getInteger("priorityClosest");
        this.priorityLowestHealth = nbt.getInteger("priorityLowestHealth");
        this.priorityHighestHealth = nbt.getInteger("priorityHighestHealth");

        this.ownerName = nbt.hasKey("ownerName") ? nbt.getString("ownerName") : null;
        this.ownerUUID = nbt.getUniqueId("ownerUUID");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        this.addMachineSidesToNBT(nbt);

        NBTTagList playersTag = new NBTTagList();
        for (String player : this.players) {
            NBTTagCompound tagComp = new NBTTagCompound();
            tagComp.setString("PlayerName", player);
            playersTag.appendTag(tagComp);
        }

        nbt.setTag("PlayerList", playersTag);

        NBTTagList entitiesTag = new NBTTagList();
        for (ResourceLocation entity : this.entities) {
            NBTTagCompound tagComp = new NBTTagCompound();
            tagComp.setString("EntityRes", entity.toString());
            entitiesTag.appendTag(tagComp);
        }

        nbt.setTag("EntitiesList", entitiesTag);

        nbt.setBoolean("active", this.active);
        nbt.setInteger("targettedEntity", this.targettedEntity);
        nbt.setInteger("chargeLevel", this.chargeLevel);
        nbt.setBoolean("blacklistMode", this.blacklistMode);
        nbt.setBoolean("targetMeteors", this.targetMeteors);
        nbt.setBoolean("alwaysIgnoreSpaceRace", this.alwaysIgnoreSpaceRace);
        nbt.setInteger("priorityClosest", this.priorityClosest);
        nbt.setInteger("priorityLowestHealth", this.priorityLowestHealth);
        nbt.setInteger("priorityHighestHealth", this.priorityHighestHealth);

        if (this.ownerName != null) {
            nbt.setString("ownerName", this.ownerName);
        }
        nbt.setUniqueId("ownerUUID", this.ownerUUID);

        return nbt;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        if (this.renderAABB == null) {
            this.renderAABB = new AxisAlignedBB(getPos().getX(), getPos().getY(), getPos().getZ(), getPos().getX() + 1, getPos().getY() + 2, getPos().getZ() + 1);
        }
        return this.renderAABB;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return Constants.RENDERDISTANCE_LONG;
    }

    @Override
    public boolean canInsertItem(int slotID, ItemStack par2ItemStack, EnumFacing par3) {
        return this.isItemValidForSlot(slotID, par2ItemStack);
    }

    @Override
    public boolean canExtractItem(int slotID, ItemStack itemstack, EnumFacing side) {
        return slotID == 0;
    }

    @Override
    public boolean isItemValidForSlot(int slotID, ItemStack itemstack) {
        return slotID == 0 && ItemElectricBase.isElectricItem(itemstack.getItem());
    }

    @Override
    public int[] getSlotsForFace(EnumFacing side) {
        return new int[]{0};
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public boolean shouldUseEnergy() {
        return false;
    }

    @Override
    public EnumFacing byIndex() {
        IBlockState state = world.getBlockState(getPos());
        return state.getBlock() instanceof BlockLaserTurret ? state.getValue(BlockLaserTurret.FACING) : EnumFacing.NORTH;
    }

    @Override
    public EnumFacing getElectricInputDirection() {
        return switch (this.getSide(MachineSide.ELECTRIC_IN)) {
            case RIGHT -> byIndex().rotateYCCW();
            case REAR -> byIndex().getOpposite();
            case TOP -> EnumFacing.UP;
            case BOTTOM -> EnumFacing.DOWN;
            default -> byIndex().rotateY();
        };
    }

    public void setOwnerUUID(UUID uniqueID) {
        this.ownerUUID = uniqueID;
        if (uniqueID != null) {
            EntityPlayer player = this.world.getPlayerEntityByUUID(uniqueID);
            if (player != null) {
                this.ownerName = player.getName();
            }
        }
        if (this.ownerName != null) {
            SpaceRaceManager.getSpaceRaces().stream()
                    .filter(race -> race.getPlayerNames().contains(this.ownerName))
                    .findFirst()
                    .ifPresent(this::setOwnerSpaceRace);
        }
    }

    @Override
    public boolean onActivated(EntityPlayer entityPlayer) {
        entityPlayer.openGui(Galacticraft.instance, PlanetsGuiIds.MACHINE_VENUS, world, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    public void onCreate(World world, BlockPos placedPosition) {
        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(placedPosition, positions);
        ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
    }

    @Override
    public void onDestroy(TileEntity callingBlock) {
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(getPos(), positions);

        for (BlockPos pos : positions) {
            IBlockState stateAt = this.world.getBlockState(pos);

            if (stateAt.getBlock() == GCBlocks.fakeBlock && stateAt.getValue(BlockMulti.MULTI_TYPE) == BlockMulti.EnumBlockMultiType.LASER_TURRET) {
                if (this.world.isRemote) {
                    FMLClientHandler.instance().getClient().effectRenderer.addBlockDestroyEffects(pos, VenusBlocks.laserTurret.getDefaultState());
                }
                this.world.setBlockToAir(pos);
            }
        }

        this.world.destroyBlock(getPos(), true);
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions) {
        int buildHeight = this.world.getHeight() - 1;
        int y = placedPosition.getY() + 1;
        if (y <= buildHeight) {
            positions.add(new BlockPos(placedPosition.getX(), y, placedPosition.getZ()));
        }
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType() {
        return BlockMulti.EnumBlockMultiType.LASER_TURRET;
    }

    protected boolean initialiseMultiTiles(BlockPos pos, World world) {
        if (world.isRemote) {
            this.onCreate(world, pos);
        }

        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(pos, positions);
        boolean result = true;
        for (BlockPos vecToAdd : positions) {
            TileEntity tile = world.getTileEntity(vecToAdd);
            if (tile instanceof TileEntityMulti tileMulti) {
                tileMulti.mainBlockPosition = pos;
            } else {
                result = false;
            }
        }
        return result;
    }

    // --------------------------------------------------
    // IMachineSides Implementation
    // --------------------------------------------------
    @Override
    public MachineSide[] listConfigurableSides() {
        return new MachineSide[]{MachineSide.ELECTRIC_IN};
    }

    @Override
    public Face[] listDefaultFaces() {
        return new Face[]{Face.LEFT};
    }

    @Override
    public synchronized MachineSidePack[] getAllMachineSides() {
        if (machineSides == null) {
            this.initialiseSides();
        }
        return machineSides;
    }

    @Override
    public void setupMachineSides(int length) {
        machineSides = new MachineSidePack[length];
    }

    @Override
    public void onLoad() {
        this.clientOnLoad();
    }

    @Override
    public IMachineSidesProperties getConfigurationType() {
        return BlockMachineTiered.MACHINESIDES_RENDERTYPE;
    }
}