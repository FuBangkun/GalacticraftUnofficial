package micdoodle8.mods.galacticraft.planets.sol;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.sol.event.EventHandlerClientSun;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import java.util.List;

@Mod.EventBusSubscriber(modid = "galacticraftplanets", value = Side.CLIENT)
public class SolModuleClient implements IPlanetsModuleClient {
	private static final ModelResourceLocation FLUID_MODEL = new ModelResourceLocation("galacticraftplanets:sol_plasma", "fluid");

	@Override
	public void preInit(FMLPreInitializationEvent event) {}

	@Override
	public void registerVariants() {}

	@Override
	public void init(FMLInitializationEvent event) {
		MinecraftForge.EVENT_BUS.register(new EventHandlerClientSun());
	}

	@Override
	public void postInit(FMLPostInitializationEvent event) {}

	@Override
	public void getGuiIDs(List<Integer> idList) {}

	@Override
	public Object getGuiElement(Side side, int ID, EntityPlayer player, World world, int x, int y, int z) {
		return null;
	}

	@Override
	public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData) {}

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void registerModels(ModelRegistryEvent event) {
		if (SolModule.blockSolPlasma != null) {
			Item item = Item.getItemFromBlock(SolModule.blockSolPlasma);
			ModelBakery.registerItemVariants(item);
			ModelLoader.setCustomMeshDefinition(item, stack -> FLUID_MODEL);
			ModelLoader.setCustomStateMapper(SolModule.blockSolPlasma,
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
}