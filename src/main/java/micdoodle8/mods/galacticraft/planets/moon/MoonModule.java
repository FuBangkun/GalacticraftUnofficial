package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.AtmosphereTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.BiomeSpawnTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.OrbitableTrait;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.*;
import micdoodle8.mods.galacticraft.core.schematic.SchematicMoonBuggy;
import micdoodle8.mods.galacticraft.core.util.GCEntityRegistry;
import micdoodle8.mods.galacticraft.planets.IPlanetsBlocks;
import micdoodle8.mods.galacticraft.planets.IPlanetsItems;
import micdoodle8.mods.galacticraft.planets.IPlanetsModule;
import micdoodle8.mods.galacticraft.planets.PlanetsDimensions;
import micdoodle8.mods.galacticraft.planets.moon.dimension.TeleportTypeMoon;
import micdoodle8.mods.galacticraft.planets.moon.dimension.WorldProviderMoon;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityMeteor;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityMeteorChunk;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityTier1Rocket;
import micdoodle8.mods.galacticraft.planets.moon.recipe.RecipeManagerMoon;
import micdoodle8.mods.galacticraft.planets.moon.schematic.SchematicRocketT1;
import micdoodle8.mods.galacticraft.planets.moon.world.gen.BiomeMoon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.util.LinkedList;
import java.util.List;

public class MoonModule implements IPlanetsModule {
    public static CelestialNode nodeMoon;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        nodeMoon = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "moon"))
                .addTrait(new OrbitableTrait()
                        .setRelativeSize(0.2667F)
                        .setRelativeDistance(13F, 13F)
                        .setRelativeOrbitTime(100.0F))
                .addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeMoon.moonFlat));
        UniversalRegistry.register(Galacticraft.nodeEarth, nodeMoon);
        GalaxyRegistry.register(nodeMoon);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        SchematicRegistry.registerSchematicRecipe(new SchematicRocketT1());
        SchematicRegistry.registerSchematicRecipe(new SchematicMoonBuggy());

        registerOtherEntities();

        nodeMoon.setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/moon.png"))
                .addTrait(new LandableTrait(ConfigManagerMoon.dimensions.idDimensionMoon, WorldProviderMoon.class, 1)
                        .addChecklistKeys("equip_oxygen_suit"))
                .addTrait(new AtmosphereTrait(false, false, false, 0.0F, 0.0F, 0.0F));

        var moonBiomeTrait = nodeMoon.getTrait(BiomeSpawnTrait.class);
        if (moonBiomeTrait != null) {
            moonBiomeTrait
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedZombie.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSpider.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedSkeleton.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedCreeper.class, 8, 2, 3))
                    .addMobInfo(new Biome.SpawnListEntry(EntityEvolvedEnderman.class, 10, 1, 4));
        }
        nodeMoon.biomesToGenerate = new LinkedList<>(List.of(BiomeMoon.moonFlat));

        GalacticraftRegistry.registerTeleportType(WorldProviderMoon.class, new TeleportTypeMoon());
        GalacticraftRegistry.registerRocketGui(WorldProviderMoon.class, new ResourceLocation(Reference.MOD_ID, "textures/gui/moon_rocket_gui.png"));
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        RecipeManagerMoon.loadCompatibilityRecipes();

        var land = nodeMoon.getTrait(LandableTrait.class);
        if (land != null) {
            var suffix = land.getDimensionSuffix();
            if (suffix == null || suffix.isBlank()) {
                suffix = "_moon";
            }
            var type = GalacticraftRegistry.registerDimension(
                    nodeMoon.getTranslationKey(),
                    suffix,
                    land.getDimensionId(),
                    land.getProviderClass(),
                    land.shouldForceStaticLoad());
            if (type != null) {
                Galacticraft.LOGGER.info("Moon DimensionType registered OK: id={} typeName={}", type.getId(), type.getName());
                PlanetsDimensions.MOON = type;
            } else {
                Galacticraft.LOGGER.error("FAILED to register Moon DimensionType! id={} may be already registered", land.getDimensionId());
            }
        }
    }

    public void registerOtherEntities() {
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityTier1Rocket.class, "rocket_t1", 150, 1, false);
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityMeteor.class, "meteor", 150, 5, true);
        GCEntityRegistry.registerGalacticraftNonMobEntity(EntityMeteorChunk.class, "meteor_chunk", 150, 5, true);
    }

    @Override
    public IPlanetsItems getPlanetsItems() {
        return MoonItems.INSTANCE;
    }

    @Override
    public IPlanetsBlocks getPlanetsBlocks() {
        return MoonBlocks.INSTANCE;
    }
}