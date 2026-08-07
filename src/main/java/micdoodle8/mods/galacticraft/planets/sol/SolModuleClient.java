/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.sol;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.EventHandlerClientCelestial;
import micdoodle8.mods.galacticraft.planets.sol.client.SkyProviderSol;
import micdoodle8.mods.galacticraft.planets.sol.dimension.WorldProviderSol;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

public class SolModuleClient implements IPlanetsModuleClient {
    private static final ModelResourceLocation solPlasmaLocation = new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, "sol_plasma"), "fluid");

    @Override
    public void registerVariants() {
        ClientUtil.registerFluidModel(SolBlocks.blockSolPlasma, solPlasmaLocation);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new EventHandlerClientCelestial(WorldProviderSol.class, _ -> new SkyProviderSol()));
    }
}
