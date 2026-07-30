/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.core.wrappers.ModelTransformWrapper;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Arrays;
import java.util.List;

public interface IPlanetsModuleClient {
    default void preInit(FMLPreInitializationEvent event) {}

    default void registerVariants() {}

    default void init(FMLInitializationEvent event) {}

    default void postInit(FMLPostInitializationEvent event) {}

    default void getGuiIDs(List<Integer> idList) {}

    default Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    default void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData) {}

    default void registerTexture(TextureStitchEvent.Pre event, String texture) {
        event.getMap().registerSprite(new ResourceLocation(Reference.MOD_ID, "blocks/" + texture));
    }

    default void replaceModelDefault(ModelBakeEvent event, String resLoc, String objLoc, List<String> visibleGroups, Class<? extends ModelTransformWrapper> clazz, IModelState parentState, String... variants) {
        ClientUtil.replaceModel(Reference.MOD_ID, event, resLoc, objLoc, visibleGroups, clazz, parentState, variants);
    }

    default void addPlanetVariants(String name, String... variants) {
        var itemBlockVariants = Item.REGISTRY.getObject(new ResourceLocation(Reference.MOD_ID, name));
        var variants0 = Arrays.stream(variants)
                .map(variant -> new ResourceLocation(Reference.MOD_ID, variant))
                .toArray(ResourceLocation[]::new);
        if (itemBlockVariants != null) {
            ModelBakery.registerItemVariants(itemBlockVariants, variants0);
        }
    }
}