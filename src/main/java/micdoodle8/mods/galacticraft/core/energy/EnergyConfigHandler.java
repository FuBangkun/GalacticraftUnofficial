/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy;

import buildcraft.api.mj.MjAPI;
import mekanism.api.gas.Gas;
import mekanism.api.gas.GasRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import net.minecraftforge.common.config.Config;

import java.util.List;

@Config(modid = Constants.MOD_ID_CORE, name = "galacticraft/energy")
public class EnergyConfigHandler {
	@Config.Name("compatibility")
	public static Compatibility compatibility = new Compatibility();

	@Config.Name("display")
	public static Display display = new Display();
	@Config.Ignore
	public static float BC3_RATIO = 16F;
	@Config.Ignore
	public static float RF_RATIO = 1.0F;
	@Config.Ignore
	public static float IC2_RATIO = 6.557F;
	@Config.Ignore
	public static float MEKANISM_RATIO = 0.6557F;
	@Config.Ignore
	public static float TO_RF_RATIO = 1.0F;
	@Config.Ignore
	public static float TO_RF_RATIOdisp = 1.0F;
	@Config.Ignore
	public static float TO_MEKANISM_RATIO = 1 / 0.6557F;
	@Config.Ignore
	public static float TO_MEKANISM_RATIOdisp = 1 / 0.6557F;
	@Config.Ignore
	public static float TO_IC2_RATIO = 1 / 6.557F;
	@Config.Ignore
	public static float TO_IC2_RATIOdisp = 1 / 6.557F;
	@Config.Ignore
	public static float TO_BC_RATIOdisp = 1 / 16F;
	@Config.Ignore
	public static float TO_BC_RATIO = 1 / 16F;
	@Config.Ignore
	public static Object gasOxygen = null;
	@Config.Ignore
	public static Object gasHydrogen = null;
	@Config.Ignore
	private static float BC8_MICROJOULE_RATIO = 1000000F;
	@Config.Ignore
	public static float BC8_INTERNAL_RATIO = BC3_RATIO / BC8_MICROJOULE_RATIO;
	@Config.Ignore
	private static boolean cachedBCRLoaded = false;
	@Config.Ignore
	private static boolean cachedBCRLoadedValue = false;
	@Config.Ignore
	private static boolean cachedRFLoaded = false;
	@Config.Ignore
	private static boolean cachedRFLoadedValue = false;
	@Config.Ignore
	private static boolean cachedRF1LoadedValue = false;
	@Config.Ignore
	private static boolean cachedRF2LoadedValue = false;

	public static void init() {
		updateRatios();

		if (!isIndustrialCraft2Loaded()) {
			display.displayEnergyUnitsIC2 = false;
		}
		if (!isMekanismLoaded()) {
			display.displayEnergyUnitsMek = false;
		}

		if (display.displayEnergyUnitsIC2) {
			display.displayEnergyUnitsBC = false;
		}
		if (display.displayEnergyUnitsMek) {
			display.displayEnergyUnitsBC = false;
			display.displayEnergyUnitsIC2 = false;
		}
		if (display.displayEnergyUnitsRF) {
			display.displayEnergyUnitsBC = false;
			display.displayEnergyUnitsIC2 = false;
			display.displayEnergyUnitsMek = false;
		}
	}

	private static void updateRatios() {
		IC2_RATIO = Math.min(Math.max(compatibility.ic2ConversionRatio, 0.01F), 1000F);
		RF_RATIO = Math.min(Math.max(compatibility.rfConversionRatio, 0.001F), 100F);
		BC3_RATIO = Math.min(Math.max(compatibility.buildcraftConversionRatio, 0.01F), 1000F);
		MEKANISM_RATIO = Math.min(Math.max(compatibility.mekanismConversionRatio, 0.001F), 100F);

		float factor = compatibility.conversionLossFactor / 100F;

		TO_BC_RATIO = factor / BC3_RATIO * BC8_MICROJOULE_RATIO;
		TO_RF_RATIO = 1.0F / RF_RATIO;
		TO_IC2_RATIO = factor / IC2_RATIO;
		TO_MEKANISM_RATIO = factor / MEKANISM_RATIO;

		TO_BC_RATIOdisp = 1 / BC3_RATIO;
		TO_RF_RATIOdisp = 1 / RF_RATIO;
		TO_IC2_RATIOdisp = 1 / IC2_RATIO;
		TO_MEKANISM_RATIOdisp = 1 / MEKANISM_RATIO;

		BC3_RATIO *= factor;
		IC2_RATIO *= factor;
		MEKANISM_RATIO *= factor;
	}

	public static void initGas() {
		if (isMekanismLoaded()) {
			Gas oxygen = GasRegistry.getGas("oxygen");
			if (oxygen == null) {
				gasOxygen = GasRegistry.register(new Gas(GCFluids.fluidOxygenGas)).registerFluid();
			} else {
				gasOxygen = oxygen;
			}
			Gas hydrogen = GasRegistry.getGas("hydrogen");
			if (hydrogen == null) {
				gasHydrogen = GasRegistry.register(new Gas(GCFluids.fluidHydrogenGas)).registerFluid();
			} else {
				gasHydrogen = hydrogen;
			}
		}
	}

	public static boolean isIndustrialCraft2Loaded() {
		return CompatibilityManager.isIc2Loaded();
	}

	public static boolean isBuildcraftLoaded() {
		if (!cachedBCRLoaded) {
			boolean mjAPIFound = false;
			try {
				Class.forName("buildcraft.api.mj.MjAPI");
				mjAPIFound = true;
				BC8_MICROJOULE_RATIO = MjAPI.MJ;
				BC8_INTERNAL_RATIO = BC3_RATIO / BC8_MICROJOULE_RATIO;
				TO_BC_RATIO = (compatibility.conversionLossFactor / 100F) / BC3_RATIO * BC8_MICROJOULE_RATIO;
			} catch (Throwable ignore) {
			}
			cachedBCRLoaded = true;
			cachedBCRLoadedValue = mjAPIFound && CompatibilityManager.isBCraftEnergyLoaded() && CompatibilityManager.classBCTransportPipeTile != null;
		}
		return cachedBCRLoadedValue;
	}

	public static boolean isRFAPILoaded() {
		if (!cachedRFLoaded) {
			initialiseRF();
		}
		return cachedRFLoadedValue;
	}

	public static boolean isRFAPIv1Loaded() {
		if (!cachedRFLoaded) {
			initialiseRF();
		}
		return cachedRF1LoadedValue;
	}

	public static boolean isRFAPIv2Loaded() {
		if (!cachedRFLoaded) {
			initialiseRF();
		}
		return cachedRF2LoadedValue;
	}

	private static void initialiseRF() {
		cachedRFLoaded = true;
		cachedRFLoadedValue = false;
		cachedRF2LoadedValue = false;
		int count = 0;
		int count2 = 0;
		try {
			Class.forName("cofh.redstoneflux.api.IEnergyConnection");
			count++;
			Class.forName("cofh.redstoneflux.api.IEnergyHandler");
			count += 2;
		} catch (Exception ignored) {
		}
		try {
			Class.forName("cofh.redstoneflux.api.IEnergyProvider");
			count2++;
		} catch (Exception ignored) {
		}
		try {
			Class.forName("cofh.redstoneflux.api.IEnergyReceiver");
			count2++;
		} catch (Exception ignored) {
		}

		if (count + count2 == 3 || count + count2 == 5) {
			cachedRFLoadedValue = true;
			cachedRF1LoadedValue = (count == 3);
			cachedRF2LoadedValue = (count2 == 2);
		} else if (count > 0 || count2 > 0) {
			GalacticraftCore.logger.error("Incomplete Redstone Flux API detected: Galacticraft will not support RF energy connections until this is fixed.");
		}
	}

	public static boolean isMekanismLoaded() {
		return CompatibilityManager.isMekanismLoaded();
	}

	public static void serverConfigOverride(List<Object> returnList) {
		returnList.add(BC3_RATIO);
		returnList.add(RF_RATIO);
		returnList.add(IC2_RATIO);
		returnList.add(MEKANISM_RATIO);
		returnList.add(compatibility.conversionLossFactor);
	}

	public static void setConfigOverride(float sBC3, float sRF, float sIC2, float sMEK, int sLossRatio) {
		BC3_RATIO = sBC3;
		RF_RATIO = sRF;
		IC2_RATIO = sIC2;
		MEKANISM_RATIO = sMEK;
		compatibility.conversionLossFactor = sLossRatio;
		updateRatios();
	}

	public static class Compatibility {
		@Config.Comment("Ratio of IndustrialCraft energy (EU) to Galacticraft energy(gJ).")
		public float ic2ConversionRatio = 16F / 2.44F;

		@Config.Comment("Ratio of RF energy to Galacticraft energy(FE).")
		public float rfConversionRatio = 1.0F;

		@Config.Comment("Ratio of Buildcraft(MJ) energy to Galacticraft energy(gJ).")
		public float buildcraftConversionRatio = 16F;

		@Config.Comment("Ratio of Mekanism energy (J) to Galacticraft energy(gJ).")
		public float mekanismConversionRatio = (16F / 2.44F) / 10F;

		@Config.Comment("Loss factor when converting energy as a percentage (100 = no loss, 90 = 10% loss ...)")
		@Config.RangeInt(min = 5, max = 100)
		public int conversionLossFactor = 100;

		public boolean disableBuildCraftInput = false;
		public boolean disableBuildCraftOutput = false;
		public boolean disableRFInput = false;
		public boolean disableRFOutput = false;
		public boolean disableFEInput = false;
		public boolean disableFEOutput = false;
		public boolean disableIC2Input = false;
		public boolean disableIC2Output = false;
		public boolean disableMekanismInput = false;
		public boolean disableMekanismOutput = false;
	}

	public static class Display {
		@Config.Comment("If BuildCraft is loaded, show Galacticraft machines energy as MJ instead of gJ?")
		public boolean displayEnergyUnitsBC = false;

		@Config.Comment("If IndustrialCraft2 is loaded, show Galacticraft machines energy as EU instead of gJ?")
		public boolean displayEnergyUnitsIC2 = false;

		@Config.Comment("If Mekanism is loaded, show Galacticraft machines energy as Joules (J) instead of gJ?")
		public boolean displayEnergyUnitsMek = false;

		@Config.Comment("Show Galacticraft machines energy in RF instead of gJ?")
		public boolean displayEnergyUnitsRF = false;
	}
}