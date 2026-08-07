/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.dimension;

import micdoodle8.mods.galacticraft.api.prefab.world.TeleportTypeBase;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityLandingBalloons;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

public class TeleportTypeMars extends TeleportTypeBase {

    public TeleportTypeMars() {
        super(new TeleportConfig(false, 900.0, true)); // balloons, no parachute
    }

    @Override
    protected Entity createLander(EntityPlayerMP player) {
        return new EntityLandingBalloons(player);
    }
}
