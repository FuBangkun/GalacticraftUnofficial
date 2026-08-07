package micdoodle8.mods.galacticraft.planets.moon;

import com.google.common.collect.ImmutableList;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import micdoodle8.mods.galacticraft.core.client.model.ModelRocketTier1;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderTier1Rocket;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.moon.blocks.BlockFallenMeteor;
import micdoodle8.mods.galacticraft.planets.moon.client.render.entities.RenderMeteor;
import micdoodle8.mods.galacticraft.planets.moon.client.render.entities.RenderMeteorChunk;
import micdoodle8.mods.galacticraft.planets.moon.client.render.item.ItemModelRocketT1;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityMeteor;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityMeteorChunk;
import micdoodle8.mods.galacticraft.planets.moon.entities.EntityTier1Rocket;
import micdoodle8.mods.galacticraft.planets.EventHandlerClientCelestial;
import micdoodle8.mods.galacticraft.planets.moon.client.SkyProviderMoon;
import micdoodle8.mods.galacticraft.planets.moon.dimension.WorldProviderMoon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class MoonModuleClient implements IPlanetsModuleClient {
    public static void registerInventoryJsons() {
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 0, "ore_copper_moon");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 1, "ore_tin_moon");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 2, "moon_dirt");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 3, "moon_stone");
        ClientUtil.registerBlockJson(MoonBlocks.blockMoon, 4, "moon_turf");
        ClientUtil.registerBlockJson(MoonBlocks.moonStoneStairs);
        ClientUtil.registerBlockJson(MoonBlocks.fallenMeteor);

        ClientUtil.registerItemJson(MoonItems.itemBasicMoon, 0, "ingot_meteoric_iron");
        ClientUtil.registerItemJson(MoonItems.itemBasicMoon, 1, "plate_meteoric_iron");
        ClientUtil.registerItemJson(MoonItems.meteorChunk, 0, "meteor_chunk");
        ClientUtil.registerItemJson(MoonItems.meteorChunk, 1, "meteor_chunk_hot");
    }

    @Override
    public void registerVariants() {
        addPlanetVariants("basic_block_moon", "ore_copper_moon", "ore_tin_moon", "moon_dirt", "moon_stone", "moon_turf");
        addPlanetVariants("item_basic_moon", "ingot_meteoric_iron", "plate_meteoric_iron");

        ModelResourceLocation modelResourceLocation = new ModelResourceLocation("galacticraft:rocket_t1", "inventory");
        for (int i = 0; i < EnumRocketType.values().length; ++i) {
            ModelLoader.setCustomModelResourceLocation(MoonItems.rocketTier1, i, modelResourceLocation);
        }
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(EntityTier1Rocket.class, (RenderManager manager) -> new RenderTier1Rocket(manager, new ModelRocketTier1(), Reference.MOD_ID, "rocket_t1"));
        RenderingRegistry.registerEntityRenderingHandler(EntityMeteor.class, RenderMeteor::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityMeteorChunk.class, RenderMeteorChunk::new);

        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new EventHandlerClientCelestial(WorldProviderMoon.class, _ -> new SkyProviderMoon()));
        registerInventoryJsons();

        Minecraft.getMinecraft().getBlockColors().registerBlockColorHandler((_, world, pos, _) -> BlockFallenMeteor.colorMultiplier(world, pos), MoonBlocks.fallenMeteor);
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onModelBakeEvent(ModelBakeEvent event) {
        replaceModelDefault(event, "rocket_t1", "rocket_t1.obj", ImmutableList.of("Rocket"), ItemModelRocketT1.class, TRSRTransformation.identity());
    }
}