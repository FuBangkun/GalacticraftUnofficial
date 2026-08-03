package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.entity.IWorldTransferCallback;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.ITeleportType;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderSpaceStation;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.ItemParaChute;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.SPacketEntityEffect;
import net.minecraft.network.play.server.SPacketPlayerAbilities;
import net.minecraft.network.play.server.SPacketRespawn;
import net.minecraft.network.play.server.SPacketSetExperience;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.*;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

/**
 * Entity transfer / teleportation helpers extracted from the monolithic
 * {@code WorldUtil}; see the decoupling plan. This is the most entangled
 * piece: it directly touches player stats, packets, rockets, parachutes and
 * the space-station data.
 */
public class EntityTransfer {

    public static Entity transferEntityToDimension(Entity entity, int dimensionID, WorldServer world) {
        return transferEntityToDimension(entity, dimensionID, world, true, null);
    }

    /**
     * It is not necessary to use entity.setDead() following calling this
     * method. If the entity left the old world it was in, it will now
     * automatically be removed from that old world before the next update tick.
     * (See {@link #removeEntityFromWorld(World, Entity, boolean)})
     */
    public static Entity transferEntityToDimension(Entity entity, int dimensionID, WorldServer world, boolean transferInv, EntityAutoRocket ridingRocket) {
        if (!world.isRemote) {
            MinecraftServer mcServer = world.getMinecraftServer();

            if (mcServer != null) {
                final WorldServer var6 = mcServer.getWorld(dimensionID);

                final ITeleportType type = GalacticraftRegistry.getTeleportTypeForDimension(var6.provider.getClass());

                if (type != null) {
                    return teleportEntity(var6, entity, dimensionID, type, transferInv, ridingRocket);
                }
            }
        }

        return null;
    }

    private static Entity teleportEntity(World worldNew, Entity entity, int dimID, ITeleportType type, boolean transferInv, EntityAutoRocket ridingRocket) {
        Entity otherRiddenEntity = null;
        if (entity.getRidingEntity() != null) {
            if (entity.getRidingEntity() instanceof EntitySpaceshipBase) {
                entity.startRiding(entity.getRidingEntity());
            } else if (entity.getRidingEntity() instanceof EntityCelestialFake) {
                Entity e = entity.getRidingEntity();
                e.removePassengers();
                e.setDead();
            } else {
                otherRiddenEntity = entity.getRidingEntity();
                entity.dismountRidingEntity();
            }
        }

        boolean dimChange = entity.world != worldNew;
        // Make sure the entity is added to the correct chunk in the OLD world
        // so that it will be properly removed later if it needs to be unloaded
        // from that world
        entity.world.updateEntityWithOptionalForce(entity, false);
        EntityPlayerMP player = null;
        Vector3 spawnPos;
        int oldDimID = GCDimensionUtil.getDimensionID(entity.world);

        if (ridingRocket != null) {
            NBTTagCompound nbt = new NBTTagCompound();
            ridingRocket.isDead = false;
            ridingRocket.removePassengers();
            ridingRocket.writeToNBTOptional(nbt);

            ((WorldServer) ridingRocket.world).getEntityTracker().untrack(ridingRocket);
            removeEntityFromWorld(ridingRocket.world, ridingRocket, true);

            ridingRocket = (EntityAutoRocket) EntityList.createEntityFromNBT(nbt, worldNew);

            if (ridingRocket != null) {
                ridingRocket.setWaitForPlayer(true);

                if (ridingRocket instanceof IWorldTransferCallback) {
                    ((IWorldTransferCallback) ridingRocket).onWorldTransferred(worldNew);
                }
            }
        }

        if (dimChange) {
            if (entity instanceof EntityPlayerMP) {
                player = (EntityPlayerMP) entity;
                World worldOld = player.world;

                GCPlayerStats stats = GCPlayerStats.get(player);
                stats.setUsingPlanetSelectionGui(false);

                player.dimension = dimID;
                if (ConfigManagerCore.general.enableDebug) {
                    Galacticraft.LOGGER.info("DEBUG: Sending respawn packet to player for dim {}", dimID);
                }
                player.connection.sendPacket(new SPacketRespawn(dimID, worldNew.getDifficulty(), worldNew.getWorldInfo().getTerrainType(), player.interactionManager.getGameType()));
                player.server.getPlayerList().updatePermissionLevel(player);
                if (worldNew.provider instanceof WorldProviderSpaceStation) {
                    if (DimensionRegistry.getRegisteredSpaceStations().containsKey(dimID))
                    // TODO This has never been effective before due to the
                    // earlier bug - what does it actually do?
                    {
                        NBTTagCompound var2 = new NBTTagCompound();
                        SpaceStationWorldData.getStationData(worldNew, dimID, player).writeToNBT(var2);
                        Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_DATA, GCDimensionUtil.getDimensionID(player.world), new Object[]
                                {dimID, var2}), player);
                    }
                }

                removeEntityFromWorld(worldOld, player, true);

                if (ridingRocket != null) {
                    spawnPos = new Vector3(ridingRocket);
                } else {
                    spawnPos = type.getPlayerSpawnLocation((WorldServer) worldNew, player);
                }
                forceMoveEntityToPos(entity, (WorldServer) worldNew, spawnPos, true);

                Galacticraft.LOGGER.info("Server attempting to transfer player {} to dimension {}", PlayerUtil.getName(player), GCDimensionUtil.getDimensionID(worldNew));
                if (worldNew.provider instanceof WorldProviderSpaceStation) {
                    Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON, GCDimensionUtil.getDimensionID(worldNew), new Object[]
                            {}), player);
                }
                player.capabilities.isFlying = false;

                player.server.getPlayerList().preparePlayer(player, (WorldServer) worldOld);
                player.interactionManager.setWorld((WorldServer) worldNew);
                player.connection.sendPacket(new SPacketPlayerAbilities(player.capabilities));
                player.server.getPlayerList().updateTimeAndWeatherForPlayer(player, (WorldServer) worldNew);
                player.server.getPlayerList().syncPlayerInventory(player);

                for (PotionEffect o : player.getActivePotionEffects()) {
                    player.connection.sendPacket(new SPacketEntityEffect(player.getEntityId(), o));
                }

                player.connection.sendPacket(new SPacketSetExperience(player.experience, player.experienceTotal, player.experienceLevel));
            } else
            // Non-player entity transfer i.e. it's an EntityCargoRocket or an
            // empty rocket
            {
                ArrayList<TileEntityTelemetry> tList = null;
                if (entity instanceof EntitySpaceshipBase) {
                    tList = ((EntitySpaceshipBase) entity).getTelemetry();
                }
                removeEntityFromWorld(entity.world, entity, true);

                NBTTagCompound nbt = new NBTTagCompound();
                entity.isDead = false;
                entity.writeToNBTOptional(nbt);
                entity = EntityList.createEntityFromNBT(nbt, worldNew);

                if (entity == null) {
                    return null;
                }

                if (entity instanceof IWorldTransferCallback) {
                    ((IWorldTransferCallback) entity).onWorldTransferred(worldNew);
                }

                forceMoveEntityToPos(entity, (WorldServer) worldNew, new Vector3(entity), true);

                if (tList != null && !tList.isEmpty()) {
                    for (TileEntityTelemetry t : tList) {
                        t.addTrackedEntity(entity);
                    }
                }
            }
        } else // Same dimension player transfer
            if (entity instanceof EntityPlayerMP) {
                player = (EntityPlayerMP) entity;
                player.closeScreen();
                GCPlayerStats stats = GCPlayerStats.get(player);
                stats.setUsingPlanetSelectionGui(false);

                if (ridingRocket != null) {
                    spawnPos = new Vector3(ridingRocket);
                } else {
                    spawnPos = type.getPlayerSpawnLocation((WorldServer) entity.world, (EntityPlayerMP) entity);
                }
                forceMoveEntityToPos(entity, (WorldServer) worldNew, spawnPos, false);

                Galacticraft.LOGGER.info("Server attempting to transfer player {} within same dimension {}", PlayerUtil.getName(player), GCDimensionUtil.getDimensionID(worldNew));
                if (worldNew.provider instanceof WorldProviderSpaceStation) {
                    Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON, GCDimensionUtil.getDimensionID(worldNew), new Object[]
                            {}), player);
                }
                player.capabilities.isFlying = false;
            }

        // Update PlayerStatsGC
        if (player != null) {
            GCPlayerStats stats = GCPlayerStats.get(player);
            GCPlayerHandler.setUsingParachute(player, stats, ridingRocket == null && type.useParachute() && stats.getExtendedInventory().getStackInSlot(4) != null
                    && stats.getExtendedInventory().getStackInSlot(4).getItem() instanceof ItemParaChute);

            if (stats.getRocketStacks() != null && !stats.getRocketStacks().isEmpty()) {
                for (int stack = 0; stack < stats.getRocketStacks().size(); stack++) {
                    if (transferInv) {
                        if (stats.getRocketStacks().get(stack).isEmpty()) {
                            if (stack == stats.getRocketStacks().size() - 1) {
                                if (stats.getRocketItem() != null) {
                                    stats.getRocketStacks().set(stack, new ItemStack(stats.getRocketItem(), 1, stats.getRocketType()));
                                }
                            } else if (stack == stats.getRocketStacks().size() - 2) {
                                ItemStack launchpad = stats.getLaunchpadStack();
                                stats.getRocketStacks().set(stack, launchpad == null ? ItemStack.EMPTY : launchpad);
                                stats.setLaunchpadStack(null);
                            }
                        }
                    } else {
                        stats.getRocketStacks().set(stack, ItemStack.EMPTY);
                    }
                }
            }

            if (transferInv && stats.getChestSpawnCooldown() == 0) {
                stats.setChestSpawnVector(type.getParaChestSpawnLocation((WorldServer) entity.world, player, new Random()));
                stats.setChestSpawnCooldown(200);
            }
        }

        if (ridingRocket != null) {
            boolean previous = CompatibilityManager.forceLoadChunks((WorldServer) worldNew);
            ridingRocket.forceSpawn = true;
            worldNew.spawnEntity(ridingRocket);
            ridingRocket.setWorld(worldNew);
            worldNew.updateEntityWithOptionalForce(ridingRocket, true);
            CompatibilityManager.forceLoadChunksEnd((WorldServer) worldNew, previous);
            entity.startRiding(ridingRocket);
            Galacticraft.LOGGER.debug("Entering rocket at : {},{} rocket at: {},{}", entity.posX, entity.posZ, ridingRocket.posX, ridingRocket.posZ);
        } else if (otherRiddenEntity != null) {
            if (dimChange) {
                World worldOld = otherRiddenEntity.world;
                NBTTagCompound nbt = new NBTTagCompound();
                otherRiddenEntity.writeToNBTOptional(nbt);
                removeEntityFromWorld(worldOld, otherRiddenEntity, true);
                otherRiddenEntity = EntityList.createEntityFromNBT(nbt, worldNew);
                worldNew.spawnEntity(otherRiddenEntity);
                otherRiddenEntity.setWorld(worldNew);
            }
            otherRiddenEntity.setPositionAndRotation(entity.posX, entity.posY - 10, entity.posZ, otherRiddenEntity.rotationYaw, otherRiddenEntity.rotationPitch);
            worldNew.updateEntityWithOptionalForce(otherRiddenEntity, true);
        }

        if (entity instanceof EntityPlayerMP) {
            if (dimChange) {
                FMLCommonHandler.instance().firePlayerChangedDimensionEvent((EntityPlayerMP) entity, oldDimID, dimID);
            }

            // Spawn in a lander if appropriate
            type.onSpaceDimensionChanged(worldNew, (EntityPlayerMP) entity, ridingRocket != null);
        }

        return entity;
    }

    public static Entity teleportEntitySimple(World worldNew, int dimID, EntityPlayerMP player, Vector3 spawnPos) {
        if (player.getRidingEntity() != null) {
            player.getRidingEntity().setDead();
            player.dismountRidingEntity();
        }

        World worldOld = player.world;
        int oldDimID = GCDimensionUtil.getDimensionID(worldOld);
        boolean dimChange = worldOld != worldNew;
        // Make sure the entity is added to the correct chunk in the OLD world
        // so that it will be properly removed later if it needs to be unloaded
        // from that world
        worldOld.updateEntityWithOptionalForce(player, false);

        if (dimChange) {
            player.dimension = dimID;
            if (ConfigManagerCore.general.enableDebug) {
                Galacticraft.LOGGER.info("DEBUG: Sending respawn packet to player for dim {}", dimID);
            }
            player.connection.sendPacket(new SPacketRespawn(dimID, player.world.getDifficulty(), player.world.getWorldInfo().getTerrainType(), player.interactionManager.getGameType()));
            if (worldNew.provider instanceof WorldProviderSpaceStation) {
                if (DimensionRegistry.getRegisteredSpaceStations().containsKey(dimID))
                // TODO This has never been effective before due to the earlier
                // bug - what does it actually do?
                {
                    NBTTagCompound var2 = new NBTTagCompound();
                    SpaceStationWorldData.getStationData(worldNew, dimID, player).writeToNBT(var2);
                    Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_DATA, GCDimensionUtil.getDimensionID(player.world), new Object[]
                            {dimID, var2}), player);
                }
            }
            removeEntityFromWorld(worldOld, player, true);
            forceMoveEntityToPos(player, (WorldServer) worldNew, spawnPos, true);
            Galacticraft.LOGGER.info("Server attempting to transfer player {} to dimension {}", PlayerUtil.getName(player), GCDimensionUtil.getDimensionID(worldNew));

            player.server.getPlayerList().preparePlayer(player, (WorldServer) worldOld);
            player.interactionManager.setWorld((WorldServer) worldNew);
            player.server.getPlayerList().updateTimeAndWeatherForPlayer(player, (WorldServer) worldNew);
            player.server.getPlayerList().syncPlayerInventory(player);

            for (PotionEffect o : player.getActivePotionEffects()) {
                player.connection.sendPacket(new SPacketEntityEffect(player.getEntityId(), o));
            }

            player.connection.sendPacket(new SPacketSetExperience(player.experience, player.experienceTotal, player.experienceLevel));
            FMLCommonHandler.instance().firePlayerChangedDimensionEvent(player, oldDimID, dimID);
        } else {
            forceMoveEntityToPos(player, (WorldServer) worldNew, spawnPos, false);
            Galacticraft.LOGGER.info("Server attempting to transfer player {} within same dimension {}", PlayerUtil.getName(player), GCDimensionUtil.getDimensionID(worldNew));
        }
        player.capabilities.isFlying = false;
        Galacticraft.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON, GCDimensionUtil.getDimensionID(player.world), new Object[]
                {}), player);

        // Update PlayerStatsGC
        GCPlayerStats stats = GCPlayerStats.get(player);
        GCPlayerHandler.setUsingParachute(player, stats, false);

        return player;
    }

    /**
     * This correctly positions an entity at spawnPos in worldNew loading and
     * adding it to the chunk as required.
     *
     * @param spawnRequired - set this to true if the entity changed dimension so that a spawn in the new world is needed
     */
    public static void forceMoveEntityToPos(Entity entity, WorldServer worldNew, Vector3 spawnPos, boolean spawnRequired) {
        boolean previous = CompatibilityManager.forceLoadChunks(worldNew);
        ChunkPos pair = worldNew.getChunk(spawnPos.intX() >> 4, spawnPos.intZ() >> 4).getPos();
        Galacticraft.LOGGER.debug("Loading first chunk in new dimension at {},{}", pair.x, pair.z);
        worldNew.getChunkProvider().loadChunk(pair.x, pair.z);
        entity.setLocationAndAngles(spawnPos.x, spawnPos.y, spawnPos.z, entity.rotationYaw, entity.rotationPitch);
        if (spawnRequired) {
            ((WorldServer) entity.world).getEntityTracker().untrack(entity);
            entity.forceSpawn = true;
            worldNew.spawnEntity(entity);
            entity.setWorld(worldNew);
        }
        worldNew.updateEntityWithOptionalForce(entity, true);
        if (entity instanceof EntityPlayerMP) {
            ((EntityPlayerMP) entity).connection.setPlayerLocation(spawnPos.x, spawnPos.y, spawnPos.z, entity.rotationYaw, entity.rotationPitch);
        }
        CompatibilityManager.forceLoadChunksEnd(worldNew, previous);
    }

    @SideOnly(Side.CLIENT)
    public static EntityPlayer forceRespawnClient(int dimID, int par2, String par3, int par4) {
        SPacketRespawn fakePacket = new SPacketRespawn(dimID, EnumDifficulty.byId(par2), WorldType.byName(par3), WorldSettings.getGameTypeById(par4));
        FMLClientHandler.instance().getClient().player.connection.handleRespawn(fakePacket);
        return FMLClientHandler.instance().getClientPlayerEntity();
    }

    /**
     * This is similar to World.removeEntityDangerously() but without the risk
     * of concurrent modification error
     */
    private static void removeEntityFromWorld(World var0, Entity var1, boolean directlyRemove) {
        if (var1 instanceof EntityPlayer var2) {
            var2.closeScreen();
            var0.playerEntities.remove(var2);
            var0.updateAllPlayersSleepingFlag();
        }

        int i = var1.chunkCoordX;
        int j = var1.chunkCoordZ;

        if (var1.addedToChunk && var0.isBlockLoaded(new BlockPos(i << 4, 63, j << 4), true)) {
            var0.getChunk(i, j).removeEntity(var1);
        }

        if (directlyRemove) {
            List<Entity> l = new ArrayList<>();
            l.add(var1);
            var0.unloadEntities(l);
            // This will automatically remove the entity from the world and the
            // chunk prior to the world's next update entities tick
            // It is important NOT to directly modify World.loadedEntityList
            // here, as the World will be currently iterating through that list
            // when updating each entity (see the line
            // "this.loadedEntityList.remove(i--);" in World.updateEntities()
        }

        var1.isDead = false;
    }
}
