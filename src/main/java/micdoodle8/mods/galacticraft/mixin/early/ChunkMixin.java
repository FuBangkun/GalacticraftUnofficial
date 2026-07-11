package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderSpaceStation;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Mixin(Chunk.class)
public abstract class ChunkMixin {
	@Unique
	private static final List<IWorldGenerator> gc$otherModGeneratorsWhitelist = new LinkedList<>();
	@Unique
	private static boolean gc$generatorsInitialised = false;
	@Unique
	private static IWorldGenerator gc$generatorTCAuraNodes = null;
	@Unique
	private static Method gc$generateTCAuraNodes = null;

	@Unique
	private static void gc$addWorldGenForName(String logString, String name) {
		try {
			Class<?> target = Class.forName(name);
			final Field regField = GameRegistry.class.getDeclaredField("worldGenerators");
			regField.setAccessible(true);
			Set<IWorldGenerator> registeredGenerators = (Set<IWorldGenerator>) regField.get(null);
			for (IWorldGenerator gen : registeredGenerators) {
				if (target.isInstance(gen)) {
					gc$otherModGeneratorsWhitelist.add(gen);
					GalacticraftCore.logger.info("Whitelisting " + logString + " on planets.");
					return;
				}
			}
		} catch (Exception ignored) {
		}
	}

	@Redirect(method = "populate(Lnet/minecraft/world/gen/IChunkGenerator;)V", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/registry/GameRegistry;generateWorld(IILnet/minecraft/world/World;Lnet/minecraft/world/gen/IChunkGenerator;Lnet/minecraft/world/chunk/IChunkProvider;)V"), remap = false)
	private void redirectGameRegistryCall(int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
		if (world.provider instanceof WorldProviderSpaceStation) {
			return;
		}

		if (!(world.provider instanceof IGalacticraftWorldProvider) || ConfigManagerCore.worldgen.enableOtherModsFeatures) {
			try {
				GameRegistry.generateWorld(chunkX, chunkZ, world, chunkGenerator, chunkProvider);
			} catch (Exception e) {
				GalacticraftCore.logger.error("Error in another mod's worldgen.  This is *NOT* a Galacticraft bug, report it to the other mod please.");
				GalacticraftCore.logger.error("Details:- Dimension:" + GCCoreUtil.getDimensionID(world) + "  Chunk cx,cz:" + chunkX + "," + chunkZ + "  Seed:" + world.getSeed());
				e.printStackTrace();
			}
			return;
		}

		if (!gc$generatorsInitialised) {
			gc$generatorsInitialised = true;

			if (ConfigManagerCore.worldgen.whitelistCoFHCoreGen) {
				gc$addWorldGenForName("CoFHCore custom oregen", "cofh.cofhworld.init.WorldHandler");
			}
			gc$addWorldGenForName("GalacticGreg oregen", "bloodasp.galacticgreg.GT_Worldgenerator_Space");
			gc$addWorldGenForName("Dense Ores oregen", "com.rwtema.denseores.WorldGenOres");
			gc$addWorldGenForName("AE2 meteorites worldgen", "appeng.worldgen.MeteoriteWorldGen");

			try {
				Class<?> genThaumCraft = Class.forName("thaumcraft.common.lib.world.ThaumcraftWorldGenerator");
				if (ConfigManagerCore.worldgen.enableThaumCraftNodes) {
					final Field regField = GameRegistry.class.getDeclaredField("worldGenerators");
					regField.setAccessible(true);
					Set<IWorldGenerator> registeredGenerators = (Set<IWorldGenerator>) regField.get(null);
					for (IWorldGenerator gen : registeredGenerators) {
						if (genThaumCraft.isInstance(gen)) {
							gc$generatorTCAuraNodes = gen;
							break;
						}
					}
					if (gc$generatorTCAuraNodes != null) {
						gc$generateTCAuraNodes = genThaumCraft.getDeclaredMethod("generateWildNodes", World.class, Random.class, int.class, int.class, boolean.class, boolean.class);
						gc$generateTCAuraNodes.setAccessible(true);
						GalacticraftCore.logger.info("Whitelisting ThaumCraft aura node generation on planets.");
					}
				}
			} catch (Exception ignored) {
			}
		}

		if (!gc$otherModGeneratorsWhitelist.isEmpty() || gc$generateTCAuraNodes != null) {
			try {
				long worldSeed = world.getSeed();
				Random fmlRandom = new Random(worldSeed);
				long xSeed = fmlRandom.nextLong() >> 2 + 1L;
				long zSeed = fmlRandom.nextLong() >> 2 + 1L;
				long chunkSeed = (xSeed * chunkX + zSeed * chunkZ) ^ worldSeed;
				fmlRandom.setSeed(chunkSeed);

				for (IWorldGenerator gen : gc$otherModGeneratorsWhitelist) {
					gen.generate(fmlRandom, chunkX, chunkZ, world, chunkGenerator, chunkProvider);
				}
				if (gc$generateTCAuraNodes != null) {
					gc$generateTCAuraNodes.invoke(gc$generatorTCAuraNodes, world, fmlRandom, chunkX, chunkZ, false, true);
				}
			} catch (Exception e) {
				GalacticraftCore.logger.error("Error in another mod's worldgen.  This is *NOT* a Galacticraft bug, report it to the other mod please.");
				e.printStackTrace();
			}
		}
	}
}