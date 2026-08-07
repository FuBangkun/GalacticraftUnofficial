/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.moon.dimension;

import micdoodle8.mods.galacticraft.api.prefab.world.TeleportTypeBase;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Moon teleport type. Uses lander with parachute logic (configurable via {@link ConfigManagerCore}).
 */
public class TeleportTypeMoon extends TeleportTypeBase {

    public TeleportTypeMoon() {
        super(new TeleportConfig(ConfigManagerCore.general.disableLander, 900.0, true));
    }

    @Override
    protected Entity createLander(EntityPlayerMP player) {
        return new EntityLander(player);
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

        if (!ConfigManagerCore.general.disableLander) {
            var lander = createLander(player);
            lander.setPosition(player.posX, player.posY, player.posZ);

            if (!newWorld.isRemote) {
                boolean previous = CompatibilityManager.forceLoadChunks((WorldServer) newWorld);
                lander.forceSpawn = true;
                newWorld.spawnEntity(lander);
                lander.setWorld(newWorld);
                newWorld.updateEntityWithOptionalForce(lander, true);
                player.startRiding(lander);
                CompatibilityManager.forceLoadChunksEnd((WorldServer) newWorld, previous);
                Galacticraft.LOGGER.debug("Entering lander at : {},{} lander spawn at: {},{}", player.posX, player.posZ, lander.posX, lander.posZ);
            }
        }

        stats.setTeleportCooldown(10);
    }
}
