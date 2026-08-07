/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.sol.dimension;

import micdoodle8.mods.galacticraft.api.prefab.world.TeleportTypeBase;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityEntryPodVenus;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;

/**
 * Sol (Sun) teleport type. Spawns at fixed coordinates (0.5, y, 0.5).
 */
public class TeleportTypeSol extends TeleportTypeBase {

    public TeleportTypeSol() {
        super(new TeleportConfig(false, 900.0, true));
    }

    @Override
    protected Entity createLander(EntityPlayerMP player) {
        return new EntityEntryPodVenus(player);
    }

    @Override
    public Vector3 getPlayerSpawnLocation(WorldServer world, EntityPlayerMP player) {
        // Sol spawns at fixed center position
        return new Vector3(0.5, ConfigManagerCore.general.disableLander ? 250.0 : 900.0, 0.5);
    }

    @Override
    public Vector3 getEntitySpawnLocation(WorldServer world, Entity entity) {
        return new Vector3(0.5, 900.0, 0.5);
    }
}
