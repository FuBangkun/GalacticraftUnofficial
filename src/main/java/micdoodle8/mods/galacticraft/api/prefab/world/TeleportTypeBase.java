/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.world;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.ITeleportType;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Random;

/**
 * Base class for planet teleport types using Java 25 record for config.
 * Eliminates duplicated world-border clamping and lander-spawning boilerplate
 * across Moon, Mars, Venus, and Sol teleport types.
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * public class TeleportTypeMoon extends TeleportTypeBase {
 *     public TeleportTypeMoon() {
 *         super(new TeleportConfig(true, 900.0, true)); // use parachute, lander at 900
 *     }
 *     @Override
 *     protected Entity createLander(EntityPlayerMP player) {
 *         return new EntityLander(player);
 *     }
 * }
 * }</pre>
 */
public abstract class TeleportTypeBase implements ITeleportType {

    /**
     * Immutable teleport configuration (Java 25 record).
     *
     * @param useParachute  whether the player uses a parachute on entry
     * @param landerHeight  the Y coordinate to spawn the lander at
     * @param useLander     whether to spawn a lander/entry pod entity
     */
    public record TeleportConfig(
        boolean useParachute,
        double landerHeight,
        boolean useLander
    ) {
        /** Default config: no parachute, lander at 900, lander enabled. */
        public static final TeleportConfig DEFAULT = new TeleportConfig(false, 900.0, true);
    }

    private final TeleportConfig config;

    /** Construct with default config. */
    protected TeleportTypeBase() {
        this(TeleportConfig.DEFAULT);
    }

    /** Construct with custom config. */
    protected TeleportTypeBase(TeleportConfig config) {
        this.config = config;
    }

    /**
     * Create the lander/entry pod entity for this dimension.
     * Called from {@link #onSpaceDimensionChanged} when {@code useLander} is true.
     */
    protected abstract Entity createLander(EntityPlayerMP player);

    @Override
    public boolean useParachute() {
        return config.useParachute();
    }

    @Override
    public Vector3 getPlayerSpawnLocation(WorldServer world, EntityPlayerMP player) {
        if (player == null) {
            return null;
        }
        var stats = GCPlayerStats.get(player);
        double x = stats.getCoordsTeleportedFromX();
        double z = stats.getCoordsTeleportedFromZ();
        int limit = ConfigManagerCore.server.otherPlanetWorldBorders - 2;

        if (limit > 20) {
            if (x > limit) {
                z *= limit / x;
                x = limit;
            } else if (x < -limit) {
                z *= -limit / x;
                x = -limit;
            }
            if (z > limit) {
                x *= limit / z;
                z = limit;
            } else if (z < -limit) {
                x *= -limit / z;
                z = -limit;
            }
        }
        return new Vector3(x, config.useLander() ? config.landerHeight() : 250.0, z);
    }

    @Override
    public Vector3 getEntitySpawnLocation(WorldServer world, Entity entity) {
        return new Vector3(entity.posX, config.useLander() ? config.landerHeight() : 250.0, entity.posZ);
    }

    @Override
    public Vector3 getParaChestSpawnLocation(WorldServer world, EntityPlayerMP player, Random rand) {
        if (!config.useLander()) {
            var x = (rand.nextDouble() * 2 - 1.0) * 4.0;
            var z = (rand.nextDouble() * 2 - 1.0) * 4.0;
            return new Vector3(player.posX + x, 220.0, player.posZ + z);
        }
        return null;
    }

    @Override
    public void onSpaceDimensionChanged(World newWorld, EntityPlayerMP player, boolean ridingAutoRocket) {
        if (ridingAutoRocket || player == null) {
            return;
        }
        var stats = GCPlayerStats.get(player);
        if (stats.getTeleportCooldown() > 0) {
            return;
        }

        player.capabilities.isFlying = false;

        if (!newWorld.isRemote && config.useLander()) {
            var lander = createLander(player);
            var previous = CompatibilityManager.forceLoadChunks((WorldServer) newWorld);
            lander.forceSpawn = true;
            newWorld.spawnEntity(lander);
            CompatibilityManager.forceLoadChunksEnd((WorldServer) newWorld, previous);
        }

        stats.setTeleportCooldown(10);
    }

    @Override
    public void setupAdventureSpawn(EntityPlayerMP player) {
        // Default: no-op. Override for dimensions with adventure mode (e.g. Asteroids).
    }
}
