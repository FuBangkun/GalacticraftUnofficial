package micdoodle8.mods.galacticraft.planets.sol;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.sol.event.EventHandlerClientSol;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Side.CLIENT)
public class SolModuleClient implements IPlanetsModuleClient {
    private static final ModelResourceLocation FLUID_MODEL = new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, "sol_plasma"), "fluid");

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void registerModels(ModelRegistryEvent event) {
        if (SolBlocks.blockSolPlasma != null) {
            var item = Item.getItemFromBlock(SolBlocks.blockSolPlasma);
            ModelBakery.registerItemVariants(item);
            ModelLoader.setCustomMeshDefinition(item, stack -> FLUID_MODEL);
            ModelLoader.setCustomStateMapper(SolBlocks.blockSolPlasma,
                    new StateMapperBase() {
                        @Nonnull
                        @Override
                        protected ModelResourceLocation getModelResourceLocation(@Nonnull IBlockState state) {
                            return FLUID_MODEL;
                        }
                    }
            );
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new EventHandlerClientSol());
    }
}