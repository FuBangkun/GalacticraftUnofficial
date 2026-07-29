package micdoodle8.mods.galacticraft.planets.sol;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.traits.*;
import micdoodle8.mods.galacticraft.api.world.BiomeGenBaseGC;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.planets.IPlanetsModule;
import micdoodle8.mods.galacticraft.planets.sol.blocks.BlockSunPlasma;
import micdoodle8.mods.galacticraft.planets.sol.dimension.TeleportTypeSol;
import micdoodle8.mods.galacticraft.planets.sol.dimension.WorldProviderSol;
import micdoodle8.mods.galacticraft.planets.sol.helper.SolHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumRarity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;

import java.awt.Color;
import java.util.List;

public class SolModule implements IPlanetsModule {
	public static final MaterialLiquid materialSolPlasma = new MaterialLiquid(MapColor.YELLOW);
	public static Block blockSolPlasma;
	public static Fluid solPlasma;
	public static Fluid solPlasmaTTSR;
	public static Biome biomeSolFlat;
	public static CelestialNode nodeSun;

	static {
		FluidRegistry.enableUniversalBucket();
	}

	@Override
	public void preInit(FMLPreInitializationEvent event) {
		// 1. 注册太阳等离子体流体
		if (!FluidRegistry.isFluidRegistered("sol_plasma")) {
			solPlasmaTTSR = new Fluid("sol_plasma",
					new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "blocks/fluids/sol_plasma_still"),
					new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "blocks/fluids/sol_plasma_flow"),
					Color.YELLOW)
					.setDensity((int) Math.round(SolHelper.realDensityToForgeDensity(1410.0)))
					.setViscosity((int) Math.round(SolHelper.realViscosityToForgeViscosity(0.000041)))
					.setTemperature(5778)
					.setFillSound(SoundEvents.ITEM_BUCKET_FILL_LAVA)
					.setEmptySound(SoundEvents.ITEM_BUCKET_EMPTY_LAVA)
					.setRarity(EnumRarity.RARE);
			FluidRegistry.registerFluid(solPlasmaTTSR);
		}
		solPlasma = FluidRegistry.getFluid("sol_plasma");

		// 2. 注册流体方块
		if (solPlasma.getBlock() == null) {
			blockSolPlasma = new BlockSunPlasma(solPlasma, materialSolPlasma).setTranslationKey("sol_plasma");
			((BlockSunPlasma) blockSolPlasma).setQuantaPerBlock(3);
			GCBlocks.register(Constants.MOD_ID_PLANETS, blockSolPlasma, ItemBlockDesc.class);
			solPlasma.setBlock(blockSolPlasma);
		} else {
			blockSolPlasma = solPlasma.getBlock();
		}

		if (blockSolPlasma != null) {
			FluidRegistry.addBucketForFluid(solPlasma);
		}

		// 3. 注册群系
		biomeSolFlat = new BiomeSolGen(new Biome.BiomeProperties("sol")
				.setBaseHeight(1.5F)
				.setHeightVariation(0.4F)
				.setRainfall(0.0F)
				.setRainDisabled()
				.setWaterColor(0xFFFF00)
				.setTemperature((float) SolHelper.realTemperatureToMinecraftTemperature(((double) solPlasma.getTemperature()) - 273.15)));

		ForgeRegistries.BIOMES.register(biomeSolFlat);

		// 4. 获取由 Galacticraft 在更早阶段注册好的太阳节点
		nodeSun = Galacticraft.nodeSun;
	}

	@Override
	public void init(FMLInitializationEvent event) {
		nodeSun.addTrait(new LandableTrait(ConfigManagerSol.dimensions.idDimensionSol, WorldProviderSol.class, ConfigManagerSol.dimensions.tierRequiredSol)
						.setDimensionSuffix("_sun")
						.addChecklistKeys("equip_oxygen_suit", "equip_shield_controller", "thermal_padding_t2"))
				.addTrait(new AtmosphereTrait(false, false, true, 5.0F, 0.0F, 1.0F)
						.addGases(EnumAtmosphericGas.HELIUM, EnumAtmosphericGas.HYDROGEN))
				.addTrait(new BiomeSpawnTrait().setBiomeInfo(biomeSolFlat))
				.addTrait(new HazardTrait(HazardTrait.HazardType.EXTREME_HEAT, HazardTrait.HazardType.HIGH_RADIATION))
				.addTrait(new SelfLuminousTrait(1.0F, 1.5F, 0xFFFFFF));

		nodeSun.biomesToGenerate = new java.util.LinkedList<>(java.util.Collections.singletonList(biomeSolFlat));

		// 6. 注册传送方式与火箭UI
		GalacticraftRegistry.registerTeleportType(WorldProviderSol.class, new TeleportTypeSol());
		GalacticraftRegistry.registerRocketGui(WorldProviderSol.class, new ResourceLocation(Constants.ASSET_PREFIX, "textures/gui/earth_rocket_gui.png"));
	}

	@Override
	public void postInit(FMLPostInitializationEvent event) {
		LandableTrait land = nodeSun.getTrait(LandableTrait.class);
		if (land != null) {
			String suffix = land.getDimensionSuffix();
			if (suffix == null || suffix.isEmpty()) {
				suffix = "_sun";
			}
			DimensionType type = GalacticraftRegistry.registerDimension(
					nodeSun.getTranslationKey(),
					suffix,
					land.getDimensionId(),
					land.getProviderClass(),
					land.shouldForceStaticLoad());
			if (type != null) {
				Galacticraft.logger.info("Sun DimensionType registered: id=%d typeName=%s", type.getId(), type.getName());
				nodeSun.initialiseMobSpawns();
			} else {
				Galacticraft.logger.error("FAILED to register Sun DimensionType! id=%d may be already registered", land.getDimensionId());
			}
		}
	}

	@Override
	public void serverInit(FMLServerStartedEvent event) {}

	@Override
	public void serverStarting(FMLServerStartingEvent event) {}

	@Override
	public void getGuiIDs(List<Integer> idList) {}

	@Override
	public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
		return null;
	}

	private static class BiomeSolGen extends BiomeGenBaseGC {
		public BiomeSolGen(BiomeProperties var1) {
			super(var1, true);
		}

		@Override
		public void registerTypes(Biome b) {
			BiomeDictionary.addTypes(b, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DEAD);
			super.registerTypes(b);
		}
	}
}