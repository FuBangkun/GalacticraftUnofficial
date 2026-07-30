/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.celestial.UniversalRegistry;
import micdoodle8.mods.galacticraft.api.celestial.traits.*;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.*;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBucketGC;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.*;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockSulphuricAcid;
import micdoodle8.mods.galacticraft.planets.venus.dimension.TeleportTypeVenus;
import micdoodle8.mods.galacticraft.planets.venus.dimension.WorldProviderVenus;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityEntryPodVenus;
import micdoodle8.mods.galacticraft.planets.venus.event.EventHandlerVenus;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerCrashedProbe;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerGeothermal;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerLaserTurret;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerSolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import micdoodle8.mods.galacticraft.planets.venus.recipe.RecipeManagerVenus;
import micdoodle8.mods.galacticraft.planets.venus.tick.VenusTickHandlerServer;
import micdoodle8.mods.galacticraft.planets.venus.tile.*;
import micdoodle8.mods.galacticraft.planets.venus.world.gen.BiomeVenus;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome.SpawnListEntry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.LinkedList;
import java.util.List;

public class VenusModule implements IPlanetsModule {
    public static CelestialNode nodeVenus;
    public static Fluid sulphuricAcid;
    public static Fluid sulphuricAcidGC;
    public static Material acidMaterial = new MaterialLiquid(MapColor.EMERALD);

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        nodeVenus = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "venus"))
                .addTrait(new OrbitableTrait()
                        .setRingColorRGB(0.1F, 0.9F, 0.6F)
                        .setPhaseShift(2.0F)
                        .setRelativeDistance(0.75F, 0.75F)
                        .setRelativeOrbitTime(0.61527929901423877327491785323111F))
                .addTrait(new BiomeSpawnTrait().setBiomeInfo(BiomeVenus.venusFlat, BiomeVenus.venusMountain, BiomeVenus.venusValley));
        UniversalRegistry.register(Galacticraft.nodeSun, nodeVenus);
        GalaxyRegistry.register(nodeVenus);

        MinecraftForge.EVENT_BUS.register(new EventHandlerVenus());

        if (!FluidRegistry.isFluidRegistered("sulphuricacid")) {
            var stillIcon = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/sulphuric_acid_still");
            var flowingIcon = new ResourceLocation(Reference.MOD_ID, "blocks/fluids/sulphuric_acid_flow");
            sulphuricAcidGC = new Fluid("sulphuricacid", stillIcon, flowingIcon).setDensity(6229).setViscosity(1400);
            FluidRegistry.registerFluid(sulphuricAcidGC);
        } else {
            Galacticraft.LOGGER.info("Galacticraft sulphuric acid is not default, issues may occur.");
        }

        sulphuricAcid = FluidRegistry.getFluid("sulphuricacid");

        if (sulphuricAcid.getBlock() == null) {
            VenusBlocks.sulphuricAcid = new BlockSulphuricAcid("sulphuric_acid");
            ((BlockSulphuricAcid) VenusBlocks.sulphuricAcid).setQuantaPerBlock(5);
            PlanetsUtil.registerBlock(VenusBlocks.sulphuricAcid, ItemBlockDesc.class);
            sulphuricAcid.setBlock(VenusBlocks.sulphuricAcid);
        } else {
            VenusBlocks.sulphuricAcid = sulphuricAcid.getBlock();
        }

        if (VenusBlocks.sulphuricAcid != null) {
            FluidRegistry.addBucketForFluid(sulphuricAcid);
            VenusItems.bucketSulphuricAcid = new ItemBucketGC(VenusBlocks.sulphuricAcid, sulphuricAcid).setTranslationKey("bucket_sulphuric_acid");
            PlanetsUtil.registerItem(VenusItems.bucketSulphuricAcid);
            EventHandlerGC.bucketList.put(VenusBlocks.sulphuricAcid, VenusItems.bucketSulphuricAcid);
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        Galacticraft.packetPipeline.addDiscriminator(8, PacketSimpleVenus.class);

        this.registerTileEntities();
        this.registerOtherEntities();

        nodeVenus.setBodyIcon(new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/venus.png"))
                .addTrait(new LandableTrait(ConfigManagerVenus.dimensions.dimensionIDVenus, WorldProviderVenus.class, 3)
                        .addChecklistKeys("equip_oxygen_suit", "equip_shield_controller", "thermal_padding_t2"))
                .addTrait(new AtmosphereTrait(false, true, true, 5.0F, 0.3F, 54.0F)
                        .addGases(EnumAtmosphericGas.CO2, EnumAtmosphericGas.NITROGEN))
                .addTrait(new HazardTrait(HazardTrait.HazardType.EXTREME_HEAT, HazardTrait.HazardType.CORROSIVE));

        var venusBiomeTrait = nodeVenus.getTrait(BiomeSpawnTrait.class);
        if (venusBiomeTrait != null) {
            venusBiomeTrait
                    .addMobInfo(new SpawnListEntry(EntityEvolvedZombie.class, 8, 2, 3))
                    .addMobInfo(new SpawnListEntry(EntityEvolvedSpider.class, 8, 2, 3))
                    .addMobInfo(new SpawnListEntry(EntityEvolvedSkeleton.class, 8, 2, 3))
                    .addMobInfo(new SpawnListEntry(EntityEvolvedCreeper.class, 8, 2, 3))
                    .addMobInfo(new SpawnListEntry(EntityEvolvedEnderman.class, 10, 1, 4));
        }
        nodeVenus.biomesToGenerate = new LinkedList<>(List.of(BiomeVenus.venusFlat, BiomeVenus.venusMountain, BiomeVenus.venusValley));

        GalacticraftRegistry.registerTeleportType(WorldProviderVenus.class, new TeleportTypeVenus());
        GalacticraftRegistry.registerRocketGui(WorldProviderVenus.class, new ResourceLocation(Reference.MOD_ID, "textures/gui/venus_rocket_gui.png"));

        GalacticraftRegistry.registerGear(Constants.GEAR_ID_SHIELD_CONTROLLER, EnumExtendedInventorySlot.SHIELD_CONTROLLER, new ItemStack(VenusItems.basicItem, 1, 0));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_HELMET, EnumExtendedInventorySlot.THERMAL_HELMET, new ItemStack(VenusItems.thermalPaddingTier2, 1, 0));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_CHESTPLATE, EnumExtendedInventorySlot.THERMAL_CHESTPLATE, new ItemStack(VenusItems.thermalPaddingTier2, 1, 1));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_LEGGINGS, EnumExtendedInventorySlot.THERMAL_LEGGINGS, new ItemStack(VenusItems.thermalPaddingTier2, 1, 2));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_BOOTS, EnumExtendedInventorySlot.THERMAL_BOOTS, new ItemStack(VenusItems.thermalPaddingTier2, 1, 3));

        Galacticraft.proxy.registerFluidTexture(sulphuricAcid, new ResourceLocation(Reference.MOD_ID, "textures/misc/underacid.png"));

        MinecraftForge.EVENT_BUS.register(new VenusTickHandlerServer());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        RecipeManagerVenus.loadCompatibilityRecipes();

        var land = nodeVenus.getTrait(LandableTrait.class);
        if (land != null) {
            var suffix = land.getDimensionSuffix();
            if (suffix == null || suffix.isBlank()) {
                suffix = "_venus";
            }
            var type = GalacticraftRegistry.registerDimension(
                    nodeVenus.getTranslationKey(),
                    suffix,
                    land.getDimensionId(),
                    land.getProviderClass(),
                    land.shouldForceStaticLoad());
            if (type != null) {
                Galacticraft.LOGGER.info("Venus DimensionType registered OK: id=%d typeName=%s",
                        type.getId(), type.getName());
            } else {
                Galacticraft.LOGGER.error("FAILED to register Venus DimensionType! id=%d may be already registered",
                        land.getDimensionId());
            }
        }

        PlanetsDimensions.VENUS = WorldUtil.getDimensionTypeById(ConfigManagerVenus.dimensions.dimensionIDVenus);
        if (PlanetsDimensions.VENUS != null) {
            Galacticraft.LOGGER.info("PlanetsDimensions.VENUS set OK: id=%d typeName=%s expectedProvider=%s",
                    PlanetsDimensions.VENUS.getId(),
                    PlanetsDimensions.VENUS.getName(),
                    WorldProviderVenus.class.getName());
        } else {
            Galacticraft.LOGGER.error("FATAL: PlanetsDimensions.VENUS is NULL! Venus dimension ID %d not registered correctly!",
                    ConfigManagerVenus.dimensions.dimensionIDVenus);
        }
    }

    public void registerTileEntities() {
        register(TileEntitySpout.class, "gc_venus_spout");
        register(TileEntityGeothermalGenerator.class, "gc_geothermal_generator");
        register(TileEntityCrashedProbe.class, "gc_crashed_probe");
        register(TileEntitySolarArrayModule.class, "gc_solar_array_module");
        register(TileEntitySolarArrayController.class, "gc_solar_array_controller");
        register(TileEntityLaserTurret.class, "gc_laser_turret");
    }

    public void registerOtherEntities() {
        registerGalacticraftNonMobEntity(EntityEntryPodVenus.class, "entry_pod_venus", 150, 1, true);
    }

    @Override
    public void getGuiIDs(List<Integer> idList) {
        idList.add(PlanetsGuiIds.MACHINE_VENUS);
    }

    @Override
    public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == PlanetsGuiIds.MACHINE_VENUS) {
            var pos = new BlockPos(x, y, z);
            var tile = world.getTileEntity(pos);

            if (tile instanceof TileEntityGeothermalGenerator geothermal) {
                return new ContainerGeothermal(player.inventory, geothermal);
            } else if (tile instanceof TileEntityCrashedProbe probe) {
                return new ContainerCrashedProbe(player.inventory, probe);
            } else if (tile instanceof TileEntitySolarArrayController solar) {
                return new ContainerSolarArrayController(player.inventory, solar);
            } else if (tile instanceof TileEntityLaserTurret turret) {
                return new ContainerLaserTurret(player.inventory, turret);
            }
        }

        return null;
    }

    @Override
    public IPlanetsBlocks getPlanetsBlocks() {
        return VenusBlocks.INSTANCE;
    }

    @Override
    public IPlanetsItems getPlanetsItems() {
        return VenusItems.INSTANCE;
    }
}