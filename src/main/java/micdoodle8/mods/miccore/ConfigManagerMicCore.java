/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.miccore;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class ConfigManagerMicCore {
	public static boolean loaded;
	public static boolean enableDebug;
	static Configuration configuration;

	public static void init() {
		if (!ConfigManagerMicCore.loaded) {
			ConfigManagerMicCore.configuration = new Configuration(new File(MicdoodlePlugin.canonicalConfigDir, "Galacticraft/MicdoodleCore.cfg"));
		}

		ConfigManagerMicCore.configuration.load();
		ConfigManagerMicCore.syncConfig();
	}

	public static void syncConfig() {
		try {
			ConfigManagerMicCore.enableDebug = ConfigManagerMicCore.configuration.get(Configuration.CATEGORY_GENERAL, "logDebugOutput", false, "If `true` Enable debug messages during Galacticraft bytecode injection at startup").getBoolean(false);
		} catch (final Exception e) {
			MicdoodlePlugin.miccoreLogger.error("Problem loading core config (\"MicdoodleCore.conf\")");
		} finally {
			if (ConfigManagerMicCore.configuration.hasChanged()) {
				ConfigManagerMicCore.configuration.save();
			}

			ConfigManagerMicCore.loaded = true;
		}
	}
}
