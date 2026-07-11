/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

public interface IPlanetsModule {
	void preInit(FMLPreInitializationEvent event);

	void init(FMLInitializationEvent event);

	void postInit(FMLPostInitializationEvent event);

	void serverInit(FMLServerStartedEvent event);

	void serverStarting(FMLServerStartingEvent event);

	void getGuiIDs(List<Integer> idList);

	Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z);

	void syncConfig();

	default void register(Class<? extends TileEntity> tileEntityClass, String key) {
		GameRegistry.registerTileEntity(tileEntityClass, new ResourceLocation(Constants.MOD_ID_PLANETS, key));
	}
}
