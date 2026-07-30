package micdoodle8.mods.galacticraft.planets.asteroids;

import micdoodle8.mods.galacticraft.Reference;
import net.minecraftforge.common.config.Config;

@Config(modid = Reference.MOD_ID, name = "galacticraft/asteroids")
public class ConfigManagerAsteroids {
    @Config.Name("dimensions")
    public static Dimensions dimensions = new Dimensions();

    @Config.Name("schematic")
    public static Schematic schematic = new Schematic();

    @Config.Name("general")
    public static General general = new General();

    @Config.Name("worldgen")
    public static Worldgen worldgen = new Worldgen();

    public static class Dimensions {
        @Config.Comment("Dimension ID for Asteroids")
        @Config.LangKey("gc.configgui.dimension_id_asteroids")
        @Config.RequiresMcRestart
        public int dimensionIDAsteroids = -30;
    }

    public static class Schematic {
        @Config.Comment("Schematic ID for Tier 3 Rocket, must be unique.")
        @Config.LangKey("gc.configgui.id_schematic_rocket_t3")
        public int idSchematicRocketT3 = 4;

        @Config.Comment("Schematic ID for Astro Miner, must be unique.")
        @Config.LangKey("gc.configgui.id_schematic_astro_miner")
        public int idSchematicAstroMiner = 5;
    }

    public static class General {
        @Config.Comment("Maximum number of Astro Miners each player is allowed to have active (default 6).")
        @Config.LangKey("gc.configgui.astro_miners_max")
        public int maximumAstroMiners = 6;

        @Config.Comment("Option to disable small asteroids from spawning in the Asteroids Dimension.")
        @Config.LangKey("gc.configgui.disable_small_asteroids")
        public boolean disableSmallAsteroids = false;
    }

    public static class Worldgen {
        @Config.Comment("Disable Iron Ore Gen on Asteroids.")
        @Config.LangKey("gc.configgui.disable_iron_gen_asteroids")
        public boolean disableIronGenAsteroids = false;

        @Config.Comment("Disable Aluminum Ore Gen on Asteroids.")
        @Config.LangKey("gc.configgui.disable_aluminum_gen_asteroids")
        public boolean disableAluminumGenAsteroids = false;

        @Config.Comment("Disable Ilmenite Ore Gen on Asteroids.")
        @Config.LangKey("gc.configgui.disable_ilmenite_gen_asteroids")
        public boolean disableIlmeniteGenAsteroids = false;
    }
}