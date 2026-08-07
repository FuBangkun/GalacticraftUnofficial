/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import com.google.common.base.Function;
import com.google.common.collect.ImmutableList;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.model.OBJLoaderGC;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.network.packet.PacketRequestFlagData;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import micdoodle8.mods.galacticraft.core.wrappers.ModelTransformWrapper;
import micdoodle8.mods.galacticraft.api.client.IItemMeshDefinitionCustom;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.List;

/**
 * Starting with Release 4.1.0 this class will be removed and all methods
 * moved to a dedicated utility class. At this time all planned utility classes
 * will be internal and non-accessible.
 * <p>
 * <strong>ADDON DEVELOPERS THAT MAKE CALLS TO ANY METHOD IN THIS CLASS ARE ADVISED
 * TO MOVE TO THEIR OWN IMPLEMENTATIONS</strong>
 *
 */
@ForRemoval(deadline = "4.1.0")
@SideOnly(Side.CLIENT)
public class ClientUtil {
    public static long getClientTimeTotal() {
        return (long) (Minecraft.getMinecraft().world.getTotalWorldTime() * 66.666666666666);
    }

    public static void addVariant(String modID, String name, String... variants) {
        Item itemBlockVariants = Item.REGISTRY.getObject(new ResourceLocation(modID, name));
        ResourceLocation[] variants0 = new ResourceLocation[variants.length];
        for (int i = 0; i < variants.length; ++i) {
            variants0[i] = new ResourceLocation(modID + ":" + variants[i]);
        }
        ModelBakery.registerItemVariants(itemBlockVariants, variants0);
    }

    public static void registerBlockJson(Block block) {
        registerBlockJson(block, 0, block.getTranslationKey().substring(5));
    }

    public static void registerBlockJson(Block block, int meta, String name) {
        FMLClientHandler.instance().getClient().getRenderItem().getItemModelMesher().register(Item.getItemFromBlock(block), meta, new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, name), "inventory"));
    }

    public static void registerItemJson(Item item) {
        registerItemJson(item, 0, item.getTranslationKey().substring(5));
    }

    public static void registerItemJson(Item item, int meta, String name) {
        FMLClientHandler.instance().getClient().getRenderItem().getItemModelMesher().register(item, meta, new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, name), "inventory"));
    }

    public static ScaledResolution getScaledRes(Minecraft minecraft, int width, int height) {
        return new ScaledResolution(minecraft);
    }

    public static FlagData updateFlagData(String playerName, boolean sendPacket) {
        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(playerName);

        if (race != null) {
            return race.getFlagData();
        }
        if (!ClientProxyCore.flagRequestsSent.contains(playerName) && sendPacket) {
            Galacticraft.packetPipeline.sendToServer(new PacketRequestFlagData(FMLClientHandler.instance().getClient().world, playerName));
            ClientProxyCore.flagRequestsSent.add(playerName);
        }

        return FlagData.DEFAULT;
    }

    public static Vector3 updateTeamColor(String playerName, boolean sendPacket) {
        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(playerName);

        if (race != null) {
            return race.getTeamColor();
        }
        if (!ClientProxyCore.flagRequestsSent.contains(playerName) && sendPacket) {
            Galacticraft.packetPipeline.sendToServer(new PacketRequestFlagData(FMLClientHandler.instance().getClient().world, playerName));
            ClientProxyCore.flagRequestsSent.add(playerName);
        }

        return new Vector3(1, 1, 1);
    }

    public static void replaceModel(String modid, ModelBakeEvent event, String resLoc, String objLoc, List<String> visibleGroups, Class<? extends ModelTransformWrapper> clazz, IModelState parentState, String... variants) {
        OBJModel model;
        try {
            model = (OBJModel) OBJLoaderGC.instance.loadModel(new ResourceLocation(modid, objLoc));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Function<ResourceLocation, TextureAtlasSprite> spriteFunction = location -> Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(location.toString());
        IBakedModel newModelBase = model.bake(new OBJModel.OBJState(visibleGroups, false, parentState), DefaultVertexFormats.ITEM, spriteFunction);
        IBakedModel newModelAlt = null;
        if (variants.length == 0) {
            variants = new String[]
                    {"inventory"};
        } else if (variants.length > 1 || !"inventory".equals(variants[0])) {
            newModelAlt = model.bake(new OBJModel.OBJState(visibleGroups, false, TRSRTransformation.identity()), DefaultVertexFormats.ITEM, spriteFunction);
        }

        for (String variant : variants) {
            ModelResourceLocation modelResourceLocation = new ModelResourceLocation(modid + ":" + resLoc, variant);
            IBakedModel object = event.getModelRegistry().getObject(modelResourceLocation);
            if (object != null) {
                IBakedModel newModel = "inventory".equals(variant) ? newModelBase : newModelAlt;
                if (clazz != null) {
                    try {
                        newModel = clazz.getConstructor(IBakedModel.class).newInstance(newModel);
                    } catch (Exception e) {
                        Galacticraft.LOGGER.error("ItemModel constructor problem for {}", modelResourceLocation);
                        e.printStackTrace();
                    }
                }
                event.getModelRegistry().putObject(modelResourceLocation, newModel);
            }
        }
    }

    public static IBakedModel modelFromOBJ(ResourceLocation loc) throws IOException {
        return modelFromOBJ(loc, ImmutableList.of("main"));
    }

    public static IBakedModel modelFromOBJ(ResourceLocation loc, List<String> visibleGroups) throws IOException {
        return modelFromOBJ(loc, visibleGroups, TRSRTransformation.identity());
    }

    public static IBakedModel modelFromOBJ(ResourceLocation loc, List<String> visibleGroups, IModelState parentState) throws IOException {
        IModel model = OBJLoaderGC.instance.loadModel(loc);
        Function<ResourceLocation, TextureAtlasSprite> spriteFunction = location -> Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(location.toString());
        return model.bake(new OBJModel.OBJState(visibleGroups, false, parentState), DefaultVertexFormats.ITEM, spriteFunction);
    }

    public static void drawBakedModel(IBakedModel model) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder worldrenderer = tessellator.getBuffer();
        worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.ITEM);

        for (BakedQuad bakedquad : model.getQuads(null, null, 0)) {
            worldrenderer.addVertexData(bakedquad.getVertexData());
        }

        tessellator.draw();
    }

    public static void drawBakedModelColored(IBakedModel model, int color) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder worldrenderer = tessellator.getBuffer();
        worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.ITEM);

        for (BakedQuad bakedquad : model.getQuads(null, null, 0)) {
            int[] data = bakedquad.getVertexData();
            data[3] = color;
            data[10] = color;
            data[17] = color;
            data[24] = color;
            worldrenderer.addVertexData(data);
        }

        tessellator.draw();
    }

    /**
     * Registers a custom fluid model for the given block, replacing the default
     * fluid rendering with a static {@link ModelResourceLocation}. Applies to
     * both the inventory item mesh and the in-world block state.
     */
    public static void registerFluidModel(Block block, ModelResourceLocation fluidModel) {
        Item item = Item.getItemFromBlock(block);
        ModelBakery.registerItemVariants(item, fluidModel);
        ModelLoader.setCustomMeshDefinition(item, IItemMeshDefinitionCustom.create(stack -> fluidModel));
        ModelLoader.setCustomStateMapper(block, new StateMapperBase() {
            @Override
            protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                return fluidModel;
            }
        });
    }

    public static boolean isKeyPressed(KeyBinding keyBinding) {
        try {
            int key = keyBinding.getKeyCode();
            return key < 0 ? Mouse.isButtonDown(key + 100) : Keyboard.isKeyDown(key);
        } catch (Exception e) {
            return false;
        }
    }
}
