/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.event;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler.ThermalArmorEvent;
import micdoodle8.mods.galacticraft.planets.PlanetsUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsItems;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class EventHandlerAsteroids {
    @SubscribeEvent
    public void onThermalArmorEvent(ThermalArmorEvent event) {
        PlanetsUtil.handleThermalArmorEvent(event, AsteroidsItems.thermalPadding);
    }
}
