/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.dimension;

import micdoodle8.mods.galacticraft.api.prefab.world.TeleportTypeBase;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityEntryPodVenus;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

public class TeleportTypeVenus extends TeleportTypeBase {

    @Override
    protected Entity createLander(EntityPlayerMP player) {
        return new EntityEntryPodVenus(player);
    }
}
