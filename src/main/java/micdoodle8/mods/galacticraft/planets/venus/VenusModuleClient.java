/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.client.IItemMeshDefinitionCustom;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.venus.client.fx.ParticleAcidExhaust;
import micdoodle8.mods.galacticraft.planets.venus.client.fx.ParticleAcidVapor;
import micdoodle8.mods.galacticraft.planets.venus.client.gui.GuiCrashedProbe;
import micdoodle8.mods.galacticraft.planets.venus.client.gui.GuiGeothermal;
import micdoodle8.mods.galacticraft.planets.venus.client.gui.GuiLaserTurret;
import micdoodle8.mods.galacticraft.planets.venus.client.gui.GuiSolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.client.render.entity.RenderEntryPodVenus;
import micdoodle8.mods.galacticraft.planets.venus.client.render.tile.TileEntityLaserTurretRenderer;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityEntryPodVenus;
import micdoodle8.mods.galacticraft.planets.venus.event.EventHandlerClientVenus;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityCrashedProbe;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityGeothermalGenerator;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarArrayController;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class VenusModuleClient implements IPlanetsModuleClient {
    private static final ModelResourceLocation sulphuricAcidLocation = new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, "sulphuric_acid"), "fluid");

    public static void registerInventoryJsons() {
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 0, "venus_rock_0");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 1, "venus_rock_1");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 2, "venus_rock_2");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 3, "venus_rock_3");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 4, "venus_ore_aluminum");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 5, "venus_ore_copper");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 6, "venus_ore_galena");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 7, "venus_ore_quartz");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 8, "venus_ore_silicon");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 9, "venus_ore_tin");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 10, "lead_block");
        ClientUtil.registerBlockJson(VenusBlocks.venusBlock, 11, "venus_ore_solar");
        ClientUtil.registerBlockJson(VenusBlocks.spout, 0, "spout");
        ClientUtil.registerBlockJson(VenusBlocks.geothermalGenerator, 0, "geothermal_generator");
        ClientUtil.registerBlockJson(VenusBlocks.crashedProbe);
        ClientUtil.registerBlockJson(VenusBlocks.scorchedRock);
        ClientUtil.registerBlockJson(VenusBlocks.solarArrayModule);
        ClientUtil.registerBlockJson(VenusBlocks.solarArrayController, 0, "solar_array_controller");
        ClientUtil.registerBlockJson(VenusBlocks.laserTurret);
        ClientUtil.registerItemJson(VenusItems.thermalPaddingTier2, 0, "isothermal_helm");
        ClientUtil.registerItemJson(VenusItems.thermalPaddingTier2, 1, "isothermal_chestpiece");
        ClientUtil.registerItemJson(VenusItems.thermalPaddingTier2, 2, "isothermal_leggings");
        ClientUtil.registerItemJson(VenusItems.thermalPaddingTier2, 3, "isothermal_boots");
        ClientUtil.registerItemJson(VenusItems.basicItem, 0, "shield_controller");
        ClientUtil.registerItemJson(VenusItems.basicItem, 1, "ingot_lead");
        ClientUtil.registerItemJson(VenusItems.basicItem, 2, "radioisotope_core");
        ClientUtil.registerItemJson(VenusItems.basicItem, 3, "isothermal_fabric");
        ClientUtil.registerItemJson(VenusItems.basicItem, 4, "dust_solar");
        ClientUtil.registerItemJson(VenusItems.basicItem, 5, "solar_panel_array");
        ClientUtil.registerItemJson(VenusItems.basicItem, 6, "wafer_solar_array");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        RenderingRegistry.registerEntityRenderingHandler(EntityEntryPodVenus.class, RenderEntryPodVenus::new);
    }

    @Override
    public void registerVariants() {
        addPlanetVariants("venus", "venus_rock_0", "venus_rock_1", "venus_rock_2", "venus_rock_3", "venus_ore_aluminum", "venus_ore_copper", "venus_ore_galena", "venus_ore_quartz", "venus_ore_silicon", "venus_ore_tin", "lead_block", "venus_ore_solar");
        addPlanetVariants("thermal_padding_t2", "isothermal_helm", "isothermal_chestpiece", "isothermal_leggings", "isothermal_boots");
        addPlanetVariants("basic_item_venus", "shield_controller", "ingot_lead", "radioisotope_core", "isothermal_fabric", "dust_solar", "solar_panel_array", "wafer_solar_array");

        var sulphuricAcid = Item.getItemFromBlock(VenusBlocks.sulphuricAcid);
        ModelBakery.registerItemVariants(sulphuricAcid, new ResourceLocation(Reference.MOD_ID, "sulphuric_acid"));
        ModelLoader.setCustomMeshDefinition(sulphuricAcid, IItemMeshDefinitionCustom.create(stack -> sulphuricAcidLocation));
        ModelLoader.setCustomStateMapper(VenusBlocks.sulphuricAcid, new StateMapperBase() {
            @Override
            @Nonnull
            protected ModelResourceLocation getModelResourceLocation(@Nonnull IBlockState state) {
                return sulphuricAcidLocation;
            }
        });
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new EventHandlerClientVenus());
        registerInventoryJsons();
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void loadTextures(TextureStitchEvent.Pre event) {
        registerTexture(event, "pod_flame");
        registerTexture(event, "web");
        registerTexture(event, "laser");
        registerTexture(event, "laser_off");
        registerTexture(event, "orb");
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLaserTurret.class, new TileEntityLaserTurretRenderer());
    }

    @Override
    public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (side == Side.CLIENT && ID == PlanetsGuiIds.MACHINE_VENUS) {
            var tile = world.getTileEntity(new BlockPos(x, y, z));

            // 模式匹配 instanceof
            if (tile instanceof TileEntityGeothermalGenerator geothermal) {
                return new GuiGeothermal(player.inventory, geothermal);
            } else if (tile instanceof TileEntityCrashedProbe probe) {
                return new GuiCrashedProbe(player.inventory, probe);
            } else if (tile instanceof TileEntitySolarArrayController solar) {
                return new GuiSolarArrayController(player.inventory, solar);
            } else if (tile instanceof TileEntityLaserTurret turret) {
                return new GuiLaserTurret(player.inventory, turret);
            }
        }

        return null;
    }

    @Override
    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData) {
        var mc = FMLClientHandler.instance().getClient();

        if (mc != null && mc.getRenderViewEntity() != null && mc.effectRenderer != null) {
            double dX = mc.getRenderViewEntity().posX - position.x;
            double dY = mc.getRenderViewEntity().posY - position.y;
            double dZ = mc.getRenderViewEntity().posZ - position.z;
            Particle particle = null;
            double viewDistance = 64.0D;

            if ("acidVapor".equals(particleID)) {
                particle = new ParticleAcidVapor(mc.world, position.x, position.y, position.z, motion.x, motion.y, motion.z, 2.5F);
            }

            if (dX * dX + dY * dY + dZ * dZ < viewDistance * viewDistance) {
                if ("acidExhaust".equals(particleID)) {
                    particle = new ParticleAcidExhaust(mc.world, position.x, position.y, position.z, motion.x, motion.y, motion.z, 0.5F);
                }
            }

            if (particle != null) {
                mc.effectRenderer.addEffect(particle);
            }
        }
    }

    @Override
    public void getGuiIDs(List<Integer> idList) {
        idList.add(PlanetsGuiIds.MACHINE_VENUS);
    }
}