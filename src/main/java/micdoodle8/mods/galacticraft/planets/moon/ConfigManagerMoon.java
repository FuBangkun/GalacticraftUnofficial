package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraftforge.common.config.Config;

@Config(modid = Constants.MOD_ID_PLANETS, name = "galacticraft/moon")
public class ConfigManagerMoon {
	@Config.Name("dimensions")
	public static Dimensions dimensions = new Dimensions();

	@Config.Name("schematic")
	public static Schematic schematic = new Schematic();

	@Config.Name("worldgen")
	public static Worldgen worldgen = new Worldgen();

	public static class Dimensions {
		@Config.Comment("Dimension ID for the Moon")
		@Config.LangKey("gc.configgui.id_dimension_moon")
		@Config.RequiresMcRestart
		public int idDimensionMoon = -28;
	}

	public static class Schematic {
		@Config.Comment("Schematic ID for Tier 1 Rocket, must be unique.")
		@Config.LangKey("gc.configgui.id_schematic_rocket_t1")
		public int idSchematicRocketT1 = 0;

		@Config.Comment("Schematic ID for Moon Buggy, must be unique.")
		@Config.LangKey("gc.configgui.id_schematic_moon_buggy")
		public int idSchematicMoonBuggy = 1;
	}

	public static class Worldgen {
		@Config.Comment("Disable Cheese Ore Gen on Moon.")
		@Config.LangKey("gc.configgui.disable_cheese_moon")
		public boolean disableCheeseMoon = false;

		@Config.Comment("Disable Tin Ore Gen on Moon.")
		@Config.LangKey("gc.configgui.disable_tin_moon")
		public boolean disableTinMoon = false;

		@Config.Comment("Disable Copper Ore Gen on Moon.")
		@Config.LangKey("gc.configgui.disable_copper_moon")
		public boolean disableCopperMoon = false;

		@Config.Comment("Disable Sapphire Ore Gen on Moon.")
		@Config.LangKey("gc.configgui.disable_sapphire_moon")
		public boolean disableSapphireMoon = false;

		@Config.Comment("If true, moon villages will not generate.")
		@Config.LangKey("gc.configgui.disable_moon_village_gen")
		public boolean disableMoonVillageGen = false;
	}
}
