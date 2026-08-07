package micdoodle8.mods.galacticraft.planets.sol;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.traits.*;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.IPlanetsFluids;
import micdoodle8.mods.galacticraft.planets.IPlanetsModule;
import micdoodle8.mods.galacticraft.planets.PlanetsDimensions;
import micdoodle8.mods.galacticraft.planets.sol.dimension.TeleportTypeSol;
import micdoodle8.mods.galacticraft.planets.sol.dimension.WorldProviderSol;
import micdoodle8.mods.galacticraft.planets.sol.world.gen.BiomeSol;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.util.LinkedList;
import java.util.List;

public class SolModule implements IPlanetsModule {
    public static CelestialNode nodeSun;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        // 获取由 Galacticraft 在更早阶段注册好的太阳节点
        nodeSun = Galacticraft.nodeSun;
    }

    @Override
    public void init(FMLInitializationEvent event) {
        nodeSun.addTrait(new LandableTrait(ConfigManagerSol.dimensions.idDimensionSol, WorldProviderSol.class, ConfigManagerSol.dimensions.tierRequiredSol)
                        .setDimensionSuffix("_sun")
                        .addChecklistKeys("equip_oxygen_suit", "equip_shield_controller", "thermal_padding_t2"))
                .addTrait(new AtmosphereTrait(false, false, true, 5.0F, 0.0F, 1.0F)
                        .addGases(EnumAtmosphericGas.HELIUM, EnumAtmosphericGas.HYDROGEN))
                .addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeSol.solFlat))
                .addTrait(new HazardTrait(HazardTrait.HazardType.EXTREME_HEAT, HazardTrait.HazardType.HIGH_RADIATION))
                .addTrait(new SelfLuminousTrait(1.0F, 1.5F, 0xFFFFFF));

        nodeSun.biomesToGenerate = new LinkedList<>(List.of(BiomeSol.solFlat));

        // 5. 注册传送方式与火箭UI
        GalacticraftRegistry.registerTeleportType(WorldProviderSol.class, new TeleportTypeSol());
        GalacticraftRegistry.registerRocketGui(WorldProviderSol.class, new ResourceLocation(Reference.MOD_ID, "textures/gui/earth_rocket_gui.png"));
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        var land = nodeSun.getTrait(LandableTrait.class);
        if (land != null) {
            var suffix = land.getDimensionSuffix();
            if (suffix == null || suffix.isBlank()) {
                suffix = "_sun";
            }
            var type = GalacticraftRegistry.registerDimension(
                    nodeSun.getTranslationKey(),
                    suffix,
                    land.getDimensionId(),
                    land.getProviderClass(),
                    land.shouldForceStaticLoad());
            if (type != null) {
                Galacticraft.LOGGER.info("Sun DimensionType registered: id={} typeName={}", type.getId(), type.getName());
                PlanetsDimensions.SOL = type;
                nodeSun.initialiseMobSpawns();
            } else {
                Galacticraft.LOGGER.error("FAILED to register Sun DimensionType! id={} may be already registered", land.getDimensionId());
            }
        }
    }

    @Override
    public IPlanetsBlocks getPlanetsBlocks() {
        return SolBlocks.INSTANCE;
    }

    @Override
    public IPlanetsFluids getPlanetsFluids() {
        return SolFluids.INSTANCE;
    }
}