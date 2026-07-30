/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.Reference;
import net.minecraftforge.common.config.Config;

@Config(modid = Reference.MOD_ID, name = "galacticraft/mars")
public class ConfigManagerMars {
    @Config.Name("dimensions")
    public static Dimensions dimensions = new Dimensions();

    @Config.Name("schematic")
    public static Schematic schematic = new Schematic();

    @Config.Name("general")
    public static General general = new General();

    @Config.Name("worldgen")
    public static Worldgen worldgen = new Worldgen();

    public static class Dimensions {
        @Config.Comment("Dimension ID for Mars")
        @Config.LangKey("gc.configgui.dimension_id_mars")
        @Config.RequiresMcRestart
        public int dimensionIDMars = -29;
    }

    public static class Schematic {
        @Config.Comment("Schematic ID for Tier 2 Rocket, must be unique.")
        @Config.LangKey("gc.configgui.id_schematic_rocket_t2")
        public int idSchematicRocketT2 = 2;

        @Config.Comment("Schematic ID for Cargo Rocket, must be unique.")
        @Config.LangKey("gc.configgui.id_schematic_cargo_rocket")
        public int idSchematicCargoRocket = 3;
    }

    public static class General {
        @Config.Comment("Whether or not the launch controller acts as a chunk loader. Will cause issues if disabled!")
        @Config.LangKey("gc.configgui.launch_controller_chunk_load")
        public boolean launchControllerChunkLoad = true;

        @Config.Comment("May rarely cause issues if enabled, depends on how the other mod's dimensions are.")
        @Config.LangKey("gc.configgui.launch_controller_all_dims")
        public boolean launchControllerAllDims = false;
    }

    public static class Worldgen {
        @Config.Comment("Disable Desh Ore Gen on Mars.")
        @Config.LangKey("gc.configgui.disable_desh_gen_mars")
        public boolean disableDeshGenMars = false;

        @Config.Comment("Disable Tin Ore Gen on Mars.")
        @Config.LangKey("gc.configgui.disable_tin_gen_mars")
        public boolean disableTinGenMars = false;

        @Config.Comment("Disable Copper Ore Gen on Mars.")
        @Config.LangKey("gc.configgui.disable_copper_gen_mars")
        public boolean disableCopperGenMars = false;

        @Config.Comment("Disable Iron Ore Gen on Mars.")
        @Config.LangKey("gc.configgui.disable_iron_gen_mars")
        public boolean disableIronGenMars = false;
    }
}