/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.GCEntityRegistry;
import micdoodle8.mods.galacticraft.core.util.GCItemRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

public interface IPlanetsModule {
    void preInit(FMLPreInitializationEvent event);

    void init(FMLInitializationEvent event);

    void postInit(FMLPostInitializationEvent event);

    default void serverInit(FMLServerStartedEvent event) {}

    default void serverStarting(FMLServerStartingEvent event) {}

    default void getGuiIDs(List<Integer> idList) {}

    default Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    default void register(Class<? extends TileEntity> tileEntityClass, String key) {
        GameRegistry.registerTileEntity(tileEntityClass, new ResourceLocation(Reference.MOD_ID, key));
    }

    default void registerGalacticraftNonMobEntity(Class<? extends Entity> entityClass, String name, int trackingDistance, int updateFreq, boolean sendVel) {
        var registryName = new ResourceLocation(Reference.MOD_ID, name);
        EntityRegistry.registerModEntity(registryName, entityClass, name, GCEntityRegistry.nextInternalID(), Galacticraft.instance, trackingDistance, updateFreq, sendVel);
    }

    default void registerMicroBlock(Block block, int meta, String name) {
        MicroBlockHelper.register(block, meta, name);
    }

    default IPlanetsBlocks getPlanetsBlocks() {
        return null;
    }

    default IPlanetsItems getPlanetsItems() {
        return null;
    }

    default IPlanetsFluids getPlanetsFluids() {
        return null;
    }

    /**
     * 内部静态类：缓存 ChickenChunks Microblock 反射对象，避免重复查找 Method
     */
    class MicroBlockHelper {
        private static Method REGISTER_METHOD;
        private static Constructor<?> CONSTRUCTOR;
        private static boolean INITIALIZED = false;

        private static void initReflection() {
            if (INITIALIZED) {
                return;
            }
            INITIALIZED = true;
            try {
                Class<?> clazz = Class.forName("codechicken.microblock.MicroMaterialRegistry");
                for (Method m : clazz.getMethods()) {
                    if ("registerMaterial".equals(m.getName())) {
                        REGISTER_METHOD = m;
                        break;
                    }
                }
                Class<?> clazzbm = Class.forName("codechicken.microblock.BlockMicroMaterial");
                CONSTRUCTOR = clazzbm.getConstructor(Block.class, int.class);
            } catch (Exception ignored) {
            }
        }

        static void register(Block block, int meta, String name) {
            initReflection();
            if (REGISTER_METHOD != null && CONSTRUCTOR != null) {
                try {
                    REGISTER_METHOD.invoke(null, CONSTRUCTOR.newInstance(block, meta), name);
                } catch (Exception ignored) {
                }
            }
        }
    }
}