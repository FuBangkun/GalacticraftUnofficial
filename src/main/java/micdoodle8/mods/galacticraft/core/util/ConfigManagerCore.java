/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import com.google.common.primitives.Ints;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.recipe.RecipeManagerGC;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

import java.util.*;

@Config(modid = Constants.MOD_ID_CORE, name = "galacticraft/core")
public class ConfigManagerCore {
	@Config.Ignore
	public static boolean challengeRecipes;
	@Config.Ignore
	public static boolean challengeMobDropsAndSpawning;
	@Config.Ignore
	public static boolean challengeSpawnHandling;
	@Config.Ignore
	public static boolean challengeAsteroidPopulation;
	@Config.Ignore
	public static int[] disableRocketLaunchDimensions = {-1, 1};
	@Config.Ignore
	public static boolean disableRocketLaunchAllNonGC;
	@Config.Ignore
	public static int keyOverrideMapI;
	@Config.Ignore
	public static int keyOverrideFuelLevelI;
	@Config.Ignore
	public static int keyOverrideToggleAdvGogglesI;
	@Config.Ignore
	public static ArrayList<Object> clientSave = null;

	@Config.Name("general")
	public static General general = new General();
	@Config.Name("dimensions")
	public static Dimensions dimensions = new Dimensions();
	@Config.Name("server")
	public static Server server = new Server();
	@Config.Name("schematic")
	public static Schematic schematic = new Schematic();
	@Config.Name("achievements")
	public static Achievements achievements = new Achievements();
	@Config.Name("client")
	public static Client client = new Client();
	@Config.Name("worldgen")
	public static Worldgen worldgen = new Worldgen();
	@Config.Name("compatibility")
	public static Compatibility compatibility = new Compatibility();
	@Config.Name("difficulty")
	public static Difficulty difficulty = new Difficulty();
	@Config.Name("keys")
	public static Keys keys = new Keys();
	@Config.Name("controls")
	public static Controls controls = new Controls();
	@Config.Name("chunkloading")
	public static Chunkloading chunkloading = new Chunkloading();

	public static class General {
		@Config.Comment("If this is enabled, debug messages will appear in the console. This is useful for finding bugs in the mod.")
		@Config.LangKey("gc.configgui.enable_debug")
		public boolean enableDebug = false;

		@Config.Comment("By default, you will respawn on Galacticraft dimensions if you die. If you are dying over and over on a planet, set this to true, and you will respawn back on the Overworld.")
		@Config.LangKey("gc.configgui.force_overworld_respawn")
		public boolean forceOverworldRespawn = false;

		@Config.Comment("If this is true, the player will parachute onto the Moon instead - use only in debug situations.")
		@Config.LangKey("gc.configgui.disable_lander")
		public boolean disableLander = false;

		@Config.Comment("Update check will not run if this is set to true.")
		@Config.LangKey("gc.configgui.disable_update_check")
		public boolean disableUpdateCheck = false;

		@Config.Comment("Liquids will not flow into Grating block if this is set to false.")
		@Config.LangKey("gc.configgui.allow_liquids_grating")
		@Config.RequiresMcRestart
		public boolean allowLiquidGratings = true;

		@Config.Comment("Space Race Manager will show on-screen after login, if enabled.")
		@Config.LangKey("gc.configgui.enable_space_race_manager_popup")
		public boolean enableSpaceRaceManagerPopup = false;
	}

	public static class Dimensions {
		@Config.Comment("Dimension ID for the Overworld (as seen in the Celestial Map)")
		@Config.LangKey("gc.configgui.id_dimension_overworld")
		@Config.RequiresMcRestart
		public int idDimensionOverworld = 0;

		@Config.Comment("Dimension ID for the Moon")
		@Config.LangKey("gc.configgui.id_dimension_moon")
		@Config.RequiresMcRestart
		public int idDimensionMoon = -28;

		@Config.Comment("WorldProvider ID for Overworld Space Stations (advanced: do not change unless you have conflicts)")
		@Config.LangKey("gc.configgui.id_dimension_overworld_orbit")
		@Config.RequiresMcRestart
		public int idDimensionOverworldOrbit = -27;

		@Config.Comment("WorldProvider ID for Static Space Stations (advanced: do not change unless you have conflicts)")
		@Config.LangKey("gc.configgui.id_dimension_overworld_orbit_static")
		@Config.RequiresMcRestart
		public int idDimensionOverworldOrbitStatic = -26;

		@Config.Comment("Biome ID base. GC will use biome IDs from this to this + 3, or more with addons. Allowed 40-250. Default 102.")
		@Config.LangKey("gc.configgui.biome_id_base")
		@Config.RequiresMcRestart
		@Config.RangeInt(min = 40, max = 250)
		public int biomeIDBase = 102;

		@Config.Comment("IDs to load at startup, and keep loaded until server stops. Can be added via /gckeeploaded")
		@Config.LangKey("gc.configgui.static_loaded_dimensions")
		public int[] staticLoadDimensions = new int[]{};

		@Config.Comment("Set this to true to have an automatic /gckeeploaded for any new Space Station created.")
		@Config.LangKey("gc.configgui.static_loaded_new_ss")
		public boolean keepLoadedNewSpaceStations = true;

		@Config.Comment("IDs of dimensions where rockets should not launch - this should always include the Nether.")
		@Config.LangKey("gc.configgui.rocket_disabled_dimensions")
		public String[] rocketDisabledDimensions = new String[]{"1", "-1"};

		@Config.Comment("If true, rockets will be unable to reach the Overworld (only use this in special modpacks!)")
		@Config.LangKey("gc.configgui.rocket_disable_overworld_return")
		public boolean disableRocketsToOverworld = false;
	}

	public static class Server {
		@Config.Comment("World border for landing location on other planets (Moon, Mars, etc)\nSet this to 0 for no borders (default).  If set to e.g. 2000, players will land on the Moon inside the x,z range -2000 to 2000.)")
		@Config.LangKey("gc.configgui.planet_worldborders")
		public int otherPlanetWorldBorders = 0;

		@Config.Comment("While true, space stations require you to invite other players using /ssinvite <playername>")
		@Config.LangKey("gc.configgui.space_stations_require_permission")
		public boolean spaceStationsRequirePermission = true;

		@Config.Comment("If set to true on a server, players will be completely unable to create space stations.")
		@Config.LangKey("gc.configgui.disable_space_station_creation")
		public boolean disableSpaceStationCreation = false;

		@Config.Comment("If this is enabled, areas sealed by Oxygen Sealers will run a seal check when the player breaks or places a block (or on block updates).  This should be enabled for a 100% accurate sealed status, but can be disabled on servers for performance reasons.")
		@Config.LangKey("gc.configgui.enable_sealer_edge_checks")
		public boolean enableSealerEdgeChecks = true;
	}

	public static class Schematic {
		@Config.Comment("Schematic ID for Tier 1 Rocket, must be unique.")
		@Config.LangKey("gc.configgui.id_schematic_rocket_t1")
		public int idSchematicRocketT1 = 0;

		@Config.Comment("Schematic ID for Moon Buggy, must be unique.")
		@Config.LangKey("gc.configgui.id_schematic_moon_buggy")
		public int idSchematicMoonBuggy = 1;

		@Config.Comment("Schematic ID for \"Add Schematic\" Page, must be unique")
		@Config.LangKey("gc.configgui.id_schematic_add_schematic")
		public int idSchematicAddSchematic = Integer.MAX_VALUE;
	}

	public static class Achievements {
		@Config.Comment("Base Achievement ID. All achievement IDs will start at this number.")
		@Config.LangKey("gc.configgui.id_achiev_base")
		public int idAchievBase = 1784;
	}

	public static class Client {
		@Config.Comment("Setting this to false will revert night skies back to default minecraft star count")
		@Config.LangKey("gc.configgui.more_stars")
		public boolean moreStars = true;

		@Config.Comment("If you have FPS problems, setting this to true will help if rocket particles are in your sights")
		@Config.LangKey("gc.configgui.disable_spaceship_particles")
		public boolean disableSpaceshipParticles = false;

		@Config.Comment("If you're using this mod in virtual reality, or if you don't want the camera changes when entering a Galacticraft vehicle, set this to true.")
		@Config.LangKey("gc.configgui.disable_vehicle_camera_changes")
		public boolean disableVehicleCameraChanges = false;

		@Config.Comment("If true, this will move the Oxygen Indicator to the left side. You can combine this with \"Minimap Bottom\"")
		@Config.LangKey("gc.configgui.oxygen_indicator_left")
		public boolean oxygenIndicatorLeft = false;

		@Config.Comment("If true, this will move the Oxygen Indicator to the bottom. You can combine this with \"Minimap Left\"")
		@Config.LangKey("gc.configgui.oxygen_indicator_bottom")
		public boolean oxygenIndicatorBottom = false;

		@Config.Comment("If you have FPS problems, setting this to true will disable GC Rocket icons from rotating in GUI's")
		@Config.LangKey("gc.configgui.disable_rocket_icon_rotation")
		public boolean disableRocketIconRotation = false;

		@Config.Comment("By default, Galacticraft will override capes with the mod's donor cape. Set to false to disable.")
		@Config.LangKey("gc.configgui.override_capes")
		public boolean overrideCapes = true;
	}

	public static class Worldgen {
		@Config.Comment("Increasing this will increase amount of oil that will generate in each chunk.")
		@Config.LangKey("gc.configgui.oil_gen_factor")
		public double oilGenFactor = 1.8;

		@Config.Comment("List of non-galacticraft dimension IDs to generate oil in.")
		@Config.LangKey("gc.configgui.external_oil_gen")
		public int[] externalOilGen = new int[]{0};

		@Config.Comment("If this is enabled, GC oil will be added to existing Overworld maps where possible.")
		@Config.LangKey("gc.configgui.enable_retrogen_oil")
		public boolean retrogenOil = false;

		@Config.Comment("If this is enabled, copper ore will generate on the overworld.")
		@Config.LangKey("gc.configgui.enable_copper_ore_gen")
		@Config.RequiresMcRestart
		public boolean enableCopperOreGen = true;

		@Config.Comment("If this is enabled, tin ore will generate on the overworld.")
		@Config.LangKey("gc.configgui.enable_tin_ore_gen")
		@Config.RequiresMcRestart
		public boolean enableTinOreGen = true;

		@Config.Comment("If this is enabled, aluminum ore will generate on the overworld.")
		@Config.LangKey("gc.configgui.enable_aluminum_ore_gen")
		@Config.RequiresMcRestart
		public boolean enableAluminumOreGen = true;

		@Config.Comment("If this is enabled, silicon ore will generate on the overworld.")
		@Config.LangKey("gc.configgui.enable_silicon_ore_gen")
		@Config.RequiresMcRestart
		public boolean enableSiliconOreGen = true;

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

		@Config.Comment("If this is enabled, other mods' standard ores and all other features (eg. plants) can generate on the Moon and planets. Apart from looking wrong, this make cause 'Already Decorating!' type crashes.  NOT RECOMMENDED!")
		@Config.LangKey("gc.configgui.enable_other_mods_features")
		public boolean enableOtherModsFeatures = false;

		@Config.Comment("If generate other mods features is disabled as recommended, this setting can whitelist CoFHCore custom worldgen on planets.")
		@Config.LangKey("gc.configgui.whitelist_co_f_h_core_gen")
		public boolean whitelistCoFHCoreGen = false;

		@Config.Comment("If ThaumCraft is installed, ThaumCraft wild nodes can generate on the Moon and planets.")
		@Config.LangKey("gc.configgui.enable_thaum_craft_nodes")
		public boolean enableThaumCraftNodes = true;

		@Config.Comment("Enter IDs of other mods' ores here for Galacticraft to generate them on the Moon and other planets. Format is BlockName or BlockName:metadata. Use optional parameters at end of each line: /RARE /UNCOMMON or /COMMON for rarity in a chunk; /DEEP /SHALLOW or /BOTH for height; /SINGLE /STANDARD or /LARGE for clump size; /XTRARANDOM for ores sometimes there sometimes not at all.  /ONLYMOON or /ONLYMARS if wanted on one planet only.  If nothing specified, defaults are /COMMON, /BOTH and /STANDARD.  Repeat lines to generate a huge quantity of ores.")
		@Config.LangKey("gc.configgui.other_mod_ore_gen_i_ds")
		public String[] oregenIDs = new String[]{};

		@Config.Comment("Biome Types will not be registered in the BiomeDictionary if this is set to true.")
		@Config.LangKey("gc.configgui.disable_biome_type_registrations")
		public boolean disableBiomeTypeRegistrations = false;
	}

	public static class Compatibility {
		@Config.Comment("Set to true to make Galacticraft oil register as oilgc, for backwards compatibility with previously generated worlds.")
		@Config.LangKey("gc.configgui.use_old_oil_fluid_i_d")
		public boolean useOldOilFluidID = false;

		@Config.Comment("Set to true to make Galacticraft fuel register as fuelgc, for backwards compatibility with previously generated worlds.")
		@Config.LangKey("gc.configgui.use_old_fuel_fluid_i_d")
		public boolean useOldFuelFluidID = false;

		@Config.Comment("List non-opaque blocks from other mods (for example, special types of glass) that the Oxygen Sealer should recognize as solid seals. Format is 'modid:blockname:meta'\n'modid' is optional but will default to 'minecraft'\n'meta' can be '*' and will be all variants of that block if any")
		@Config.LangKey("gc.configgui.sealable_i_ds")
		@Config.RequiresMcRestart
		public String[] sealableIDs = new String[]{"glass_pane"};

		@Config.Comment("List blocks from other mods that the Sensor Glasses should recognize as solid blocks. Format is 'modid:blockname:meta'\n'modid' is optional but will default to 'minecraft'\n'meta' can be '*' and will be all variants of that block if any")
		@Config.LangKey("gc.configgui.detectable_i_ds")
		@Config.RequiresMcRestart
		public String[] detectableIDs = new String[]{
				"coal_ore", "diamond_ore", "gold_ore", "iron_ore", "lapis_ore", "redstone_ore", "lit_redstone_ore"
		};

		@Config.Comment("Enable this if the standard canister recipe causes a conflict.")
		@Config.LangKey("gc.configgui.alternate_canister_recipe")
		@Config.RequiresMcRestart
		public boolean alternateCanisterRecipe = false;

		@Config.Comment("This needs to match the OreDictionary name used in the other mod. Set a nonsense name to disable.")
		@Config.LangKey("gc.configgui.ore_dict_silicon")
		public String otherModsSilicon = "itemSilicon";

		@Config.Comment("Should normally be true. If you set this to false, in a modpack with other mods with the same metals, players may be able to craft advanced GC items without travelling to Moon, Mars, Asteroids etc.")
		@Config.LangKey("gc.configgui.disable_ore_dict_space_metals")
		public boolean recipesRequireGCAdvancedMetals = true;

		@Config.Comment("The normal factor is 1.  Increase this to 2 - 5 if other mods with a lot of oil (e.g. BuildCraft) are installed to increase GC rocket fuel requirement.")
		@Config.LangKey("gc.configgui.rocket_fuel_factor")
		public int rocketFuelFactor = 1;
	}

	public static class Difficulty {
		@Config.Comment("Spaceships will not explode on contact if set to true.")
		@Config.LangKey("gc.configgui.disable_spaceship_grief")
		public boolean disableSpaceshipGrief = false;

		@Config.Comment("Solar panels will work (default 2x) more effective on space stations.")
		@Config.LangKey("gc.configgui.space_station_energy_scalar")
		public double spaceStationEnergyScalar = 2.0;

		@Config.Comment("Set this to true for less metal use in Galacticraft recipes (makes the game easier).")
		@Config.LangKey("gc.configgui.quick_mode")
		public boolean quickMode = false;

		@Config.Comment("Set this to true for increased difficulty in modpacks (see forum for more info).")
		@Config.LangKey("gc.configgui.hard_mode")
		public boolean hardMode = false;

		@Config.Comment("Set this to true for a challenging adventure where the player starts the game stranded in the Asteroids dimension with low resources (only effective if Galacticraft Planets installed).")
		@Config.LangKey("gc.configgui.asteroids_start")
		public boolean challengeMode = false;

		@Config.Comment("Add together flags 8, 4, 2, 1 to enable the four elements of adventure game mode. Default 15.  1 = extended compressor recipes.  2 = mob drops and spawning.  4 = more trees in hollow asteroids.  8 = start stranded in Asteroids.")
		@Config.LangKey("gc.configgui.asteroids_flags")
		public int challengeFlags = 15;

		@Config.Comment("Lower/Raise this value to change time between suffocation damage ticks (allowed range 50-250)")
		@Config.LangKey("gc.configgui.suffocation_cooldown")
		@Config.RangeInt(min = 50, max = 250)
		public int suffocationCooldown = 100;

		@Config.Comment("Change this value to modify the damage taken per suffocation tick")
		@Config.LangKey("gc.configgui.suffocation_damage")
		public int suffocationDamage = 2;

		@Config.Comment("Change this if you wish to balance the mod (if you have more powerful weapon mods).")
		@Config.LangKey("gc.configgui.dungeon_boss_health_mod")
		public double dungeonBossHealthMod = 1.0;

		@Config.Comment("Set to a value between 0.0 and 1.0 to decrease meteor spawn chance (all dimensions).")
		@Config.LangKey("gc.configgui.meteor_spawn_mod")
		@Config.RangeDouble(min = 0.0, max = 1.0)
		public double meteorSpawnMod = 1.0;

		@Config.Comment("Set to false to stop meteors from breaking blocks on contact.")
		@Config.LangKey("gc.configgui.meteor_block_damage")
		public boolean meteorBlockDamageEnabled = true;

		@Config.Comment("Disable space stations' zero gravity environment.")
		@Config.LangKey("gc.configgui.disable_space_station_zerog")
		public boolean disableSpaceStationZeroG = false;
	}

	public static class Keys {
		@Config.Comment("Default Map key on first Galacticraft run only. After first run, change keys by Minecraft in-game Controls menu.  Valid settings: KEY_ followed by 0-9 or A-Z.")
		@Config.LangKey("gc.configgui.override_map")
		@Config.RequiresMcRestart
		public String keyOverrideMap = "KEY_M";

		@Config.Comment("Default Rocket/Fuel key on first Galacticraft run only. After first run, change keys by Minecraft in-game Controls menu.  Valid settings: KEY_ followed by 0-9 or A-Z.")
		@Config.LangKey("gc.configgui.key_override_fuel_level")
		@Config.RequiresMcRestart
		public String keyOverrideFuelLevel = "KEY_G";

		@Config.Comment("Default Goggles key on first Galacticraft run only. After first run, change keys by Minecraft in-game Controls menu.  Valid settings: KEY_ followed by 0-9 or A-Z.")
		@Config.LangKey("gc.configgui.key_override_toggle_adv_goggles")
		@Config.RequiresMcRestart
		public String keyOverrideToggleAdvGoggles = "KEY_K";
	}

	public static class Controls {
		@Config.Comment("Increase to make the mouse drag scroll more sensitive, decrease to lower sensitivity.")
		@Config.LangKey("gc.configgui.map_scroll_sensitivity")
		public double mapMouseScrollSensitivity = 1.0;

		@Config.Comment("Set to true to invert the mouse scroll feature on the galaxy map.")
		@Config.LangKey("gc.configgui.map_scroll_invert")
		public boolean invertMapMouseScroll = false;
	}

	public static class Chunkloading {
		@Config.Comment("If you don't want each player's chunks to load when they log in, set to false.")
		@Config.LangKey("gc.configgui.load_on_login")
		public boolean loadOnLogin = true;
	}

	public static void syncConfig() {
		boolean disableAll = false;
		List<Integer> list = new ArrayList<>();
		for (String s : dimensions.rocketDisabledDimensions) {
			if (s != null && "*".equals(s.trim())) {
				disableAll = true;
			} else {
				try {
					list.add(Integer.parseInt(s.trim()));
				} catch (NumberFormatException ignored) {}
			}
		}
		disableRocketLaunchAllNonGC = disableAll;
		disableRocketLaunchDimensions = list.stream().mapToInt(i -> i).toArray();

		keyOverrideMapI = parseKeyValue(keys.keyOverrideMap);
		keyOverrideFuelLevelI = parseKeyValue(keys.keyOverrideFuelLevel);
		keyOverrideToggleAdvGogglesI = parseKeyValue(keys.keyOverrideToggleAdvGoggles);

		difficulty.suffocationCooldown = Math.min(Math.max(50, difficulty.suffocationCooldown), 250);

		EnergyConfigHandler.init();

		challengeModeUpdate();
	}

	public static boolean setLoaded(int newID) {
		boolean found = false;
		for (int staticLoadDimension : dimensions.staticLoadDimensions) {
			if (staticLoadDimension == newID) {
				found = true;
				break;
			}
		}

		if (!found) {
			int[] oldIDs = dimensions.staticLoadDimensions;
			dimensions.staticLoadDimensions = new int[oldIDs.length + 1];
			System.arraycopy(oldIDs, 0, dimensions.staticLoadDimensions, 0, oldIDs.length);
			dimensions.staticLoadDimensions[dimensions.staticLoadDimensions.length - 1] = newID;
			Arrays.sort(dimensions.staticLoadDimensions);

			ConfigManager.sync(Constants.MOD_ID_CORE, Config.Type.INSTANCE);
		}
		return !found;
	}

	public static boolean setUnloaded(int idToRemove) {
		int foundCount = 0;
		for (int staticLoadDimension : dimensions.staticLoadDimensions) {
			if (staticLoadDimension == idToRemove) {
				foundCount++;
			}
		}

		if (foundCount > 0) {
			List<Integer> idArray = new ArrayList<>(Ints.asList(dimensions.staticLoadDimensions));
			idArray.removeAll(Collections.singleton(idToRemove));

			dimensions.staticLoadDimensions = new int[idArray.size()];
			for (int i = 0; i < idArray.size(); i++) {
				dimensions.staticLoadDimensions[i] = idArray.get(i);
			}
			Arrays.sort(dimensions.staticLoadDimensions);

			ConfigManager.sync(Constants.MOD_ID_CORE, Config.Type.INSTANCE);
		}
		return foundCount > 0;
	}

	public static void challengeModeUpdate() {
		if (difficulty.challengeMode) {
			challengeRecipes = (difficulty.challengeFlags & 1) > 0;
			challengeMobDropsAndSpawning = (difficulty.challengeFlags & 2) > 0;
			challengeAsteroidPopulation = (difficulty.challengeFlags & 4) > 0;
			challengeSpawnHandling = (difficulty.challengeFlags & 8) > 0;
		} else {
			challengeRecipes = false;
			challengeMobDropsAndSpawning = false;
			challengeAsteroidPopulation = false;
			challengeSpawnHandling = false;
		}
	}

	public static List<IConfigElement> getConfigElements() {
		List<IConfigElement> list = new ArrayList<>();
		try {
			java.lang.reflect.Method getConfiguration = ConfigManager.class.getDeclaredMethod("getConfiguration", String.class, String.class);
			getConfiguration.setAccessible(true);
			Configuration config = (Configuration) getConfiguration.invoke(null, Constants.MOD_ID_CORE, "galacticraft/core");

			list.addAll(new ConfigElement(config.getCategory("general")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("dimensions")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("server")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("schematic")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("achievements")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("client")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("worldgen")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("compatibility")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("difficulty")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("keys")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("controls")).getChildElements());
			list.addAll(new ConfigElement(config.getCategory("chunkloading")).getChildElements());
		} catch (Exception e) {
			GalacticraftCore.logger.error("Failed to inject config elements for GuiConfig", e);
		}
		return list;
	}

	public static List<Object> getServerConfigOverride() {
		ArrayList<Object> returnList = new ArrayList<>();
		int modeFlags = difficulty.hardMode ? 1 : 0;
		modeFlags += difficulty.quickMode ? 2 : 0;
		modeFlags += difficulty.challengeMode ? 4 : 0;
		modeFlags += server.disableSpaceStationCreation ? 8 : 0;
		modeFlags += compatibility.recipesRequireGCAdvancedMetals ? 16 : 0;
		modeFlags += challengeRecipes ? 32 : 0;
		modeFlags += general.allowLiquidGratings ? 64 : 0;
		returnList.add(modeFlags);
		returnList.add(difficulty.dungeonBossHealthMod);
		returnList.add(difficulty.suffocationDamage);
		returnList.add(difficulty.suffocationCooldown);
		returnList.add(compatibility.rocketFuelFactor);
		returnList.add(compatibility.otherModsSilicon);
		EnergyConfigHandler.serverConfigOverride(returnList);

		returnList.add(compatibility.detectableIDs.clone());
		return returnList;
	}

	@SideOnly(Side.CLIENT)
	public static void setConfigOverride(List<Object> configs) {
		int dataCount = 0;
		int modeFlag = (Integer) configs.get(dataCount++);
		difficulty.hardMode = (modeFlag & 1) != 0;
		difficulty.quickMode = (modeFlag & 2) != 0;
		difficulty.challengeMode = (modeFlag & 4) != 0;
		server.disableSpaceStationCreation = (modeFlag & 8) != 0;
		compatibility.recipesRequireGCAdvancedMetals = (modeFlag & 16) != 0;
		challengeRecipes = (modeFlag & 32) != 0;
		general.allowLiquidGratings = (modeFlag & 64) != 0;
		difficulty.dungeonBossHealthMod = (Double) configs.get(dataCount++);
		difficulty.suffocationDamage = (Integer) configs.get(dataCount++);
		difficulty.suffocationCooldown = (Integer) configs.get(dataCount++);
		compatibility.rocketFuelFactor = (Integer) configs.get(dataCount++);
		compatibility.otherModsSilicon = (String) configs.get(dataCount++);

		EnergyConfigHandler.setConfigOverride((Float) configs.get(dataCount++), (Float) configs.get(dataCount++), (Float) configs.get(dataCount++), (Float) configs.get(dataCount++), (Integer) configs.get(dataCount++));

		int sizeIDs = configs.size() - dataCount;
		if (sizeIDs > 0) {
			Object dataLast = configs.get(dataCount);
			if (dataLast instanceof String) {
				compatibility.detectableIDs = new String[sizeIDs];
				for (int j = 0; j < sizeIDs; j++) {
					compatibility.detectableIDs[j] = (String) configs.get(dataCount++);
				}
			} else if (dataLast instanceof String[]) {
				compatibility.detectableIDs = ((String[]) dataLast);
			}
			TickHandlerClient.registerDetectableBlocks(false);
		}

		challengeModeUpdate();
		RecipeManagerGC.setConfigurableRecipes();
	}

	public static void saveClientConfigOverrideable() {
		if (clientSave == null) {
			clientSave = (ArrayList<Object>) getServerConfigOverride();
		}
	}

	public static void restoreClientConfigOverrideable() {
		if (clientSave != null) {
			setConfigOverride(clientSave);
		}
	}

	private static int parseKeyValue(String key) {
		switch (key) {
			case "KEY_A": return Keyboard.KEY_A;
			case "KEY_B": return Keyboard.KEY_B;
			case "KEY_C": return Keyboard.KEY_C;
			case "KEY_D": return Keyboard.KEY_D;
			case "KEY_E": return Keyboard.KEY_E;
			case "KEY_F": return Keyboard.KEY_F;
			case "KEY_G": return Keyboard.KEY_G;
			case "KEY_H": return Keyboard.KEY_H;
			case "KEY_I": return Keyboard.KEY_I;
			case "KEY_J": return Keyboard.KEY_J;
			case "KEY_K": return Keyboard.KEY_K;
			case "KEY_L": return Keyboard.KEY_L;
			case "KEY_M": return Keyboard.KEY_M;
			case "KEY_N": return Keyboard.KEY_N;
			case "KEY_O": return Keyboard.KEY_O;
			case "KEY_P": return Keyboard.KEY_P;
			case "KEY_Q": return Keyboard.KEY_Q;
			case "KEY_R": return Keyboard.KEY_R;
			case "KEY_S": return Keyboard.KEY_S;
			case "KEY_T": return Keyboard.KEY_T;
			case "KEY_U": return Keyboard.KEY_U;
			case "KEY_V": return Keyboard.KEY_V;
			case "KEY_W": return Keyboard.KEY_W;
			case "KEY_X": return Keyboard.KEY_X;
			case "KEY_Y": return Keyboard.KEY_Y;
			case "KEY_Z": return Keyboard.KEY_Z;
			case "KEY_1": return Keyboard.KEY_1;
			case "KEY_2": return Keyboard.KEY_2;
			case "KEY_3": return Keyboard.KEY_3;
			case "KEY_4": return Keyboard.KEY_4;
			case "KEY_5": return Keyboard.KEY_5;
			case "KEY_6": return Keyboard.KEY_6;
			case "KEY_7": return Keyboard.KEY_7;
			case "KEY_8": return Keyboard.KEY_8;
			case "KEY_9": return Keyboard.KEY_9;
			case "KEY_0": return Keyboard.KEY_0;
		}
		GalacticraftCore.logger.error("Failed to parse keyboard key: " + key + "... Use values A-Z or 0-9");
		return 0;
	}
}