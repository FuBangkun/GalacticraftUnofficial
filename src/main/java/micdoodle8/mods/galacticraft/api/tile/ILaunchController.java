package micdoodle8.mods.galacticraft.api.tile;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket.EnumAutoLaunch;

/**
 * Interface for launch controller tiles, decoupling the rocket entity
 * (in the API module) from the concrete controller implementation
 * (in the planets module). Eliminates the need for reflection.
 */
public interface ILaunchController {

    /**
     * @return true if the controller has a valid frequency pair (source + destination).
     */
    boolean validFrequency();

    /**
     * @return this controller's own source frequency.
     */
    int getFrequency();

    /**
     * @return the destination frequency this controller is targeting.
     */
    int getDestFrequency();

    /**
     * @return true if the launch controller is enabled (scheduling on, powered, not disabled).
     */
    boolean isControlEnabled();

    /**
     * @return the currently selected auto-launch mode.
     */
    EnumAutoLaunch getLaunchDropdownSelection();
}
