package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.Reference;
import net.minecraftforge.common.config.Config;

@Config(modid = Reference.MOD_ID, name = "galacticraft/venus")
public class ConfigManagerVenus {
    @Config.Name("dimensions")
    public static Dimensions dimensions = new Dimensions();

    @Config.Name("general")
    public static General general = new General();

    @Config.Name("worldgen")
    public static Worldgen worldgen = new Worldgen();

    public static class Dimensions {
        @Config.Comment("Dimension ID for Venus")
        @Config.LangKey("gc.configgui.dimension_id_venus")
        @Config.RequiresMcRestart
        public int dimensionIDVenus = -31;
    }

    public static class General {
        @Config.Comment("Disables background thunder and lightning.")
        @Config.LangKey("gc.configgui.disable_ambient_lightning")
        public boolean disableAmbientLightning = false;
    }

    public static class Worldgen {
        @Config.Comment("Disable Aluminum Ore Gen on Venus.")
        @Config.LangKey("gc.configgui.disable_venus_aluminum_gen")
        public boolean disableAluminumGenVenus = false;

        @Config.Comment("Disable Copper Ore Gen on Venus.")
        @Config.LangKey("gc.configgui.disable_venus_copper_gen")
        public boolean disableCopperGenVenus = false;

        @Config.Comment("Disable Galena Ore Gen on Venus.")
        @Config.LangKey("gc.configgui.disable_venus_galena_gen")
        public boolean disableGalenaGenVenus = false;

        @Config.Comment("Disable Quartz Ore Gen on Venus.")
        @Config.LangKey("gc.configgui.disable_venus_quartz_gen")
        public boolean disableQuartzGenVenus = false;

        @Config.Comment("Disable Silicon Ore Gen on Venus.")
        @Config.LangKey("gc.configgui.disable_venus_silicon_gen")
        public boolean disableSiliconGenVenus = false;

        @Config.Comment("Disable Tin Ore Gen on Venus.")
        @Config.LangKey("gc.configgui.disable_venus_tin_gen")
        public boolean disableTinGenVenus = false;

        @Config.Comment("Disable Solar Ore Gen on Venus.")
        @Config.LangKey("gc.configgui.disable_venus_solar_gen")
        public boolean disableSolarGenVenus = false;
    }
}