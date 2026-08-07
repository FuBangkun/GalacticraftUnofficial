/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids;

import com.google.common.collect.ImmutableList;
import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.asteroids.client.FluidTexturesGC;
import micdoodle8.mods.galacticraft.planets.asteroids.client.fx.EntityFXTeleport;
import micdoodle8.mods.galacticraft.planets.asteroids.client.gui.GuiAstroMinerDock;
import micdoodle8.mods.galacticraft.planets.asteroids.client.gui.GuiShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity.*;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.item.*;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityBeamReceiverRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityBeamReflectorRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityMinerBaseRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityShortRangeTelepadRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.*;
import micdoodle8.mods.galacticraft.planets.asteroids.event.EventHandlerClientAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReceiver;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReflector;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.mars.client.fx.EntityCryoFX;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.model.TRSRTransformation;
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

public class AsteroidsModuleClient implements IPlanetsModuleClient {
    public static void registerInventoryJsons() {
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockBasic, 0, "asteroid_rock_0");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockBasic, 1, "asteroid_rock_1");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockBasic, 2, "asteroid_rock_2");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockBasic, 3, "ore_aluminum_asteroids");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockBasic, 4, "ore_ilmenite_asteroids");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockBasic, 5, "ore_iron_asteroids");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockBasic, 6, "block_titanium");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockWalkway, 0, "walkway");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockWalkway, 1, "walkway_wire");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockWalkway, 2, "walkway_pipe");
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockDenseIce);
        ClientUtil.registerBlockJson(AsteroidsBlocks.blockMinerBase);
        ClientUtil.registerBlockJson(AsteroidsBlocks.minerBaseFull);
        ClientUtil.registerItemJson(AsteroidsItems.thermalPadding, 0, "thermal_padding_helm");
        ClientUtil.registerItemJson(AsteroidsItems.thermalPadding, 1, "thermal_padding_chestpiece");
        ClientUtil.registerItemJson(AsteroidsItems.thermalPadding, 2, "thermal_padding_leggings");
        ClientUtil.registerItemJson(AsteroidsItems.thermalPadding, 3, "thermal_padding_boots");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 5, "reinforced_plate_t3");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 1, "engine_t2");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 2, "rocket_fins_t2");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 3, "shard_iron");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 4, "shard_titanium");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 0, "ingot_titanium");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 6, "plate_titanium");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 7, "thermal_cloth");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 8, "beam_core");
        ClientUtil.registerItemJson(AsteroidsItems.basicItem, 9, "dust_titanium");
        ClientUtil.registerItemJson(AsteroidsItems.heavyNoseCone, 0, "heavy_nose_cone");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(EntitySmallAsteroid.class, RenderSmallAsteroid::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityGrapple.class, RenderGrapple::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityEntryPod.class, RenderEntryPod::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityTier3Rocket.class, RenderTier3Rocket::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityAstroMiner.class, RenderAstroMiner::new);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void registerVariants() {
        addPlanetVariants("asteroids_block", "asteroid_rock_0", "asteroid_rock_1", "asteroid_rock_2", "ore_aluminum_asteroids", "ore_ilmenite_asteroids", "ore_iron_asteroids", "block_titanium");
        addPlanetVariants("thermal_padding", "thermal_padding_helm", "thermal_padding_chestpiece", "thermal_padding_leggings", "thermal_padding_boots");
        addPlanetVariants("item_basic_asteroids", "ingot_titanium", "engine_t2", "rocket_fins_t2", "shard_iron", "shard_titanium", "reinforced_plate_t3", "plate_titanium", "thermal_cloth", "beam_core", "dust_titanium");
        addPlanetVariants("walkway", "walkway", "walkway_wire", "walkway_pipe");

        var receiver = Item.getItemFromBlock(AsteroidsBlocks.beamReceiver);
        var modelResourceLocation = new ModelResourceLocation("galacticraft:beam_receiver", "inventory");
        ModelLoader.setCustomModelResourceLocation(receiver, 0, modelResourceLocation);

        var reflector = Item.getItemFromBlock(AsteroidsBlocks.beamReflector);
        modelResourceLocation = new ModelResourceLocation("galacticraft:beam_reflector", "inventory");
        ModelLoader.setCustomModelResourceLocation(reflector, 0, modelResourceLocation);

        var teleporter = Item.getItemFromBlock(AsteroidsBlocks.shortRangeTelepad);
        modelResourceLocation = new ModelResourceLocation("galacticraft:telepad_short", "inventory");
        ModelLoader.setCustomModelResourceLocation(teleporter, 0, modelResourceLocation);

        modelResourceLocation = new ModelResourceLocation("galacticraft:grapple", "inventory");
        ModelLoader.setCustomModelResourceLocation(AsteroidsItems.grapple, 0, modelResourceLocation);

        modelResourceLocation = new ModelResourceLocation("galacticraft:rocket_t3", "inventory");
        for (int i = 0; i < EnumRocketType.values().length; ++i) {
            ModelLoader.setCustomModelResourceLocation(AsteroidsItems.tier3Rocket, i, modelResourceLocation);
        }

        modelResourceLocation = new ModelResourceLocation("galacticraft:astro_miner", "inventory");
        ModelLoader.setCustomModelResourceLocation(AsteroidsItems.astroMiner, 0, modelResourceLocation);
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onModelBakeEvent(ModelBakeEvent event) {
        replaceModelDefault(event, "beam_receiver", "block/receiver.obj", ImmutableList.of("Main", "Receiver", "Ring"), ItemModelBeamReceiver.class, TRSRTransformation.identity(), "inventory", "facing=up", "facing=down", "facing=north", "facing=west", "facing=east", "facing=south");
        replaceModelDefault(event, "beam_reflector", "block/reflector.obj", ImmutableList.of("Base", "Axle", "EnergyBlaster", "Ring"), ItemModelBeamReflector.class, TRSRTransformation.identity(), "inventory", "normal");
        replaceModelDefault(event, "telepad_short", "block/telepad_short.obj", ImmutableList.of("Top", "Bottom", "Connector"), ItemModelTelepad.class, TRSRTransformation.identity(), "inventory", "normal");
        replaceModelDefault(event, "grapple", "grapple.obj", ImmutableList.of("Grapple"), ItemModelGrapple.class, TRSRTransformation.identity());
        replaceModelDefault(event, "rocket_t3", "tier3rocket.obj", ImmutableList.of("Boosters", "Cube", "NoseCone", "Rocket"), ItemModelRocketT3.class, TRSRTransformation.identity());
        replaceModelDefault(event, "astro_miner", "astro_miner_inv.obj", ImmutableList.of("Hull_Center"), ItemModelAstroMiner.class, TRSRTransformation.identity());
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void loadTextures(TextureStitchEvent.Pre event) {
        registerTexture(event, "minerbase");
        registerTexture(event, "beam_reflector");
        registerTexture(event, "beam_receiver");
        registerTexture(event, "telepad_short");
        registerTexture(event, "telepad_short0");
        registerTexture(event, "grapple");
        registerTexture(event, "tier3rocket");
        registerTexture(event, "astro_miner");
        registerTexture(event, "astro_miner_off");
        registerTexture(event, "astro_miner_fx");
        registerTexture(event, "space_pod");
        registerTexture(event, "fluids/argon");
        registerTexture(event, "fluids/atmosphericgases");
        registerTexture(event, "fluids/carbondioxide");
        registerTexture(event, "fluids/helium");
        registerTexture(event, "fluids/liquidargon");
        registerTexture(event, "fluids/liquidmethane");
        registerTexture(event, "fluids/liquidnitrogen");
        registerTexture(event, "fluids/liquidoxygen");
        registerTexture(event, "fluids/methane");
        registerTexture(event, "fluids/nitrogen");
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new EventHandlerClientAsteroids());
        FluidTexturesGC.init();
        registerInventoryJsons();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBeamReflector.class, new TileEntityBeamReflectorRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBeamReceiver.class, new TileEntityBeamReceiverRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMinerBase.class, new TileEntityMinerBaseRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShortRangeTelepad.class, new TileEntityShortRangeTelepadRenderer());
    }

    @Override
    public void getGuiIDs(List<Integer> idList) {
        idList.add(PlanetsGuiIds.MACHINE_ASTEROIDS);
    }

    @Override
    public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == PlanetsGuiIds.MACHINE_ASTEROIDS) {
            var tile = world.getTileEntity(new BlockPos(x, y, z));

            // 模式匹配 instanceof
            if (tile instanceof TileEntityShortRangeTelepad telepad) {
                return new GuiShortRangeTelepad(player.inventory, telepad);
            } else if (tile instanceof TileEntityMinerBase minerBase) {
                return new GuiAstroMinerDock(player.inventory, minerBase);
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

            if (dX * dX + dY * dY + dZ * dZ < viewDistance * viewDistance) {
                if ("portalBlue".equals(particleID)) {
                    particle = new EntityFXTeleport(mc.world, position, motion, (TileEntityShortRangeTelepad) extraData[0], (Boolean) extraData[1]);
                } else if ("cryoFreeze".equals(particleID)) {
                    particle = new EntityCryoFX(mc.world, position, motion);
                }
            }

            if (particle != null) {
                mc.effectRenderer.addEffect(particle);
            }
        }
    }
}