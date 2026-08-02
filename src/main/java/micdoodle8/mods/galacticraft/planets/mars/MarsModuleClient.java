/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import com.google.common.collect.ImmutableList;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.item.ItemModelCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockBasicMars;
import micdoodle8.mods.galacticraft.planets.mars.client.fx.ParticleDrip;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.*;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderLandingBalloons;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderProjectileTNT;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.client.render.item.ItemModelRocketT2;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityLandingBalloons;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityProjectileTNT;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.event.EventHandlerClientMars;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemSchematicTier2;
import micdoodle8.mods.galacticraft.planets.mars.tile.*;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class MarsModuleClient implements IPlanetsModuleClient {
    public static void registerBlockRenderers() {
        for (var blockBasic : BlockBasicMars.EnumBlockBasic.values()) {
            ClientUtil.registerBlockJson(MarsBlocks.marsBlock, blockBasic.getMeta(), blockBasic.getName());
        }

        ClientUtil.registerBlockJson(MarsBlocks.machine, 0, "terraformer");
        ClientUtil.registerBlockJson(MarsBlocks.machine, 4, "cryogenic_chamber");
        ClientUtil.registerBlockJson(MarsBlocks.machine, 8, "launch_controller");
        ClientUtil.registerBlockJson(MarsBlocks.machineT2, 0, "gas_liquefier");
        ClientUtil.registerBlockJson(MarsBlocks.machineT2, 4, "methane_synthesizer");
        ClientUtil.registerBlockJson(MarsBlocks.machineT2, 8, "electrolyzer");
        ClientUtil.registerBlockJson(MarsBlocks.marsCobblestoneStairs);
        ClientUtil.registerItemJson(MarsItems.marsItemBasic, 0, "raw_desh");
        ClientUtil.registerItemJson(MarsItems.marsItemBasic, 1, "desh_stick");
        ClientUtil.registerItemJson(MarsItems.marsItemBasic, 2, "ingot_desh");
        ClientUtil.registerItemJson(MarsItems.marsItemBasic, 3, "reinforced_plate_t2");
        ClientUtil.registerItemJson(MarsItems.marsItemBasic, 4, "compressed_desh");
        ClientUtil.registerItemJson(MarsItems.marsItemBasic, 5, "fluid_manip");
        ClientUtil.registerItemJson(MarsItems.schematic, 0, "schematic_rocket_t3");
        ClientUtil.registerItemJson(MarsItems.schematic, 1, "schematic_rocket_cargo");
        ClientUtil.registerItemJson(MarsItems.schematic, 2, "schematic_astro_miner");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);

        RenderingRegistry.registerEntityRenderingHandler(EntityProjectileTNT.class, RenderProjectileTNT::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityCargoRocket.class, RenderCargoRocket::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityLandingBalloons.class, RenderLandingBalloons::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTier2Rocket.class, RenderTier2Rocket::new);
    }

    @Override
    public void registerVariants() {
        addPlanetVariants("mars", "ore_copper_mars", "ore_tin_mars", "ore_desh_mars", "ore_iron_mars", "cobblestone", "mars_surface", "mars_middle", "desh_block", "mars_stone");
        addPlanetVariants("item_basic_mars", "raw_desh", "desh_stick", "ingot_desh", "reinforced_plate_t2", "compressed_desh", "fluid_manip");
        addPlanetVariants("schematic", "schematic_rocket_t3", "schematic_rocket_cargo", "schematic_astro_miner");
        addPlanetVariants("mars_machine", "terraformer", "cryogenic_chamber", "launch_controller");
        addPlanetVariants("mars_machine_t2", "gas_liquefier", "methane_synthesizer", "electrolyzer");

        var modelResourceLocation = new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, "rocket_t2"), "inventory");
        for (int i = 0; i < EnumRocketType.values().length; ++i) {
            ModelLoader.setCustomModelResourceLocation(MarsItems.rocketMars, i, modelResourceLocation);
        }

        modelResourceLocation = new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, "rocket_cargo"), "inventory");
        for (int i = 0; i < EnumRocketType.values().length; ++i) {
            ModelLoader.setCustomModelResourceLocation(MarsItems.rocketCargo, i, modelResourceLocation);
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new EventHandlerClientMars());
        registerBlockRenderers();
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void loadTextures(TextureStitchEvent.Pre event) {
        registerTexture(event, "rocket_t2");
        registerTexture(event, "cargo_rocket");
        registerTexture(event, "landing_balloon");
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onModelBakeEvent(ModelBakeEvent event) {
        replaceModelDefault(event, "rocket_t2", "rocket_t2.obj", ImmutableList.of("Rocket"), ItemModelRocketT2.class, TRSRTransformation.identity());
        replaceModelDefault(event, "rocket_cargo", "cargo_rocket.obj", ImmutableList.of("Rocket"), ItemModelCargoRocket.class, TRSRTransformation.identity());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        ItemSchematicTier2.registerTextures();
    }

    @Override
    public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (side == Side.CLIENT && ID == PlanetsGuiIds.MACHINE_MARS) {
            var tile = world.getTileEntity(new BlockPos(x, y, z));

            if (tile instanceof TileEntityTerraformer terraformer) {
                return new GuiTerraformer(player.inventory, terraformer);
            } else if (tile instanceof TileEntityLaunchController launchController) {
                return new GuiLaunchController(player.inventory, launchController);
            } else if (tile instanceof TileEntityElectrolyzer electrolyzer) {
                return new GuiWaterElectrolyzer(player.inventory, electrolyzer);
            } else if (tile instanceof TileEntityGasLiquefier gasLiquefier) {
                return new GuiGasLiquefier(player.inventory, gasLiquefier);
            } else if (tile instanceof TileEntityMethaneSynthesizer methaneSynthesizer) {
                return new GuiMethaneSynthesizer(player.inventory, methaneSynthesizer);
            }
        }

        return null;
    }

    @Override
    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData) {
        var mc = FMLClientHandler.instance().getClient();

        if (mc != null && mc.getRenderViewEntity() != null && mc.effectRenderer != null) {
            final double dPosX = mc.getRenderViewEntity().posX - position.x;
            final double dPosY = mc.getRenderViewEntity().posY - position.y;
            final double dPosZ = mc.getRenderViewEntity().posZ - position.z;
            Particle particle = null;
            final double maxDistSqrd = 64.0D;

            if (dPosX * dPosX + dPosY * dPosY + dPosZ * dPosZ < maxDistSqrd * maxDistSqrd) {
                if ("bacterialDrip".equals(particleID)) {
                    particle = new ParticleDrip(mc.world, position.x, position.y, position.z);
                }
            }

            if (particle != null) {
                mc.effectRenderer.addEffect(particle);
            }
        }
    }

    @Override
    public void getGuiIDs(List<Integer> idList) {
        idList.add(PlanetsGuiIds.MACHINE_MARS);
    }
}