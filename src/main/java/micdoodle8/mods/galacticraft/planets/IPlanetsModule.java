/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;

import java.lang.reflect.Method;
import java.util.List;

public interface IPlanetsModule {
	void preInit(FMLPreInitializationEvent event);

	void init(FMLInitializationEvent event);

	void postInit(FMLPostInitializationEvent event);

	void serverInit(FMLServerStartedEvent event);

	void serverStarting(FMLServerStartingEvent event);

	void getGuiIDs(List<Integer> idList);

	Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z);

	default void register(Class<? extends TileEntity> tileEntityClass, String key) {
		GameRegistry.registerTileEntity(tileEntityClass, new ResourceLocation(Constants.MOD_ID_PLANETS, key));
	}

	default void registerGalacticraftNonMobEntity(Class<? extends Entity> var0, String var1, int trackingDistance, int updateFreq, boolean sendVel) {
		ResourceLocation registryName = new ResourceLocation(Constants.MOD_ID_PLANETS, var1);
		EntityRegistry.registerModEntity(registryName, var0, var1, GCCoreUtil.nextInternalID(), Galacticraft.instance, trackingDistance, updateFreq, sendVel);
	}

	default void registerGalacticraftCreature(Class<? extends Entity> clazz, String name, int back, int fore) {
		registerGalacticraftNonMobEntity(clazz, name, 80, 3, true);
		int nextEggID = GCCoreUtil.getNextValidID();
		if (nextEggID < 65536) {
			ResourceLocation resourcelocation = new ResourceLocation(Constants.MOD_ID_PLANETS, name);
			EntityList.ENTITY_EGGS.put(resourcelocation, new EntityList.EntityEggInfo(resourcelocation, back, fore));
		}
	}

	default void registerMicroBlock(Block block, int meta, String name) {
		try {
			Class<?> clazz = Class.forName("codechicken.microblock.MicroMaterialRegistry");
			Method registerMethod = null;
			for (Method m : clazz.getMethods()) {
				if ("registerMaterial".equals(m.getName())) {
					registerMethod = m;
					break;
				}
			}
			Class<?> clazzbm = Class.forName("codechicken.microblock.BlockMicroMaterial");
			registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(block, meta), name);
		} catch (Exception ignored) {
		}
	}

	default IPlanetsBlocks getPlanetsBlocks() {
		return null;
	}

	default IPlanetsItems getPlanetsItems() {
		return null;
	}
}
