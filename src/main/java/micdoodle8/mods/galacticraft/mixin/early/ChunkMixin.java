package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderSpaceStation;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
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

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Mixin(Chunk.class)
public abstract class ChunkMixin {
    @Unique
    private static final List<IWorldGenerator> gc$otherModGeneratorsWhitelist = new ArrayList<>();
    @Unique
    private static final ThreadLocal<Random> gc$fmlRandom = ThreadLocal.withInitial(Random::new);
    @Unique
    private static boolean gc$generatorsInitialised = false;
    @Unique
    private static IWorldGenerator gc$generatorTCAuraNodes = null;
    @Unique
    private static Method gc$generateTCAuraNodes = null;

    @Unique
    @SuppressWarnings("unchecked")
    private static Set<IWorldGenerator> gc$getRegisteredGenerators() {
        try {
            var regField = GameRegistry.class.getDeclaredField("worldGenerators");
            regField.setAccessible(true);
            return (Set<IWorldGenerator>) regField.get(null);
        } catch (Exception e) {
            Galacticraft.LOGGER.error("Failed to fetch GameRegistry.worldGenerators via reflection", e);
            return Set.of();
        }
    }

    @Unique
    private static void gc$addWorldGenForName(String logString, String name, Set<IWorldGenerator> registeredGenerators) {
        try {
            var target = Class.forName(name);
            for (var gen : registeredGenerators) {
                if (target.isInstance(gen)) {
                    gc$otherModGeneratorsWhitelist.add(gen);
                    Galacticraft.LOGGER.info("Whitelisting {} on planets.", logString);
                    return;
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Redirect(
            method = "populate(Lnet/minecraft/world/gen/IChunkGenerator;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/fml/common/registry/GameRegistry;generateWorld(IILnet/minecraft/world/World;Lnet/minecraft/world/gen/IChunkGenerator;Lnet/minecraft/world/chunk/IChunkProvider;)V"
            ),
            remap = false
    )
    private void gc$populate(int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider instanceof WorldProviderSpaceStation) {
            return;
        }

        if (!(world.provider instanceof IGalacticraftWorldProvider) || ConfigManagerCore.worldgen.enableOtherModsFeatures) {
            try {
                GameRegistry.generateWorld(chunkX, chunkZ, world, chunkGenerator, chunkProvider);
            } catch (Exception e) {
                Galacticraft.LOGGER.error("Error in another mod's worldgen.  This is *NOT* a Galacticraft bug, report it to the other mod please.");
                Galacticraft.LOGGER.error("Details:- Dimension:{}  Chunk cx,cz:{},{}  Seed:{}", GCDimensionUtil.getDimensionID(world), chunkX, chunkZ, world.getSeed());
                e.printStackTrace();
            }
            return;
        }

        if (!gc$generatorsInitialised) {
            gc$generatorsInitialised = true;
            var registeredGenerators = gc$getRegisteredGenerators();

            if (ConfigManagerCore.worldgen.whitelistCoFHCoreGen) {
                gc$addWorldGenForName("CoFHCore custom oregen", "cofh.cofhworld.init.WorldHandler", registeredGenerators);
            }
            gc$addWorldGenForName("GalacticGreg oregen", "bloodasp.galacticgreg.GT_Worldgenerator_Space", registeredGenerators);
            gc$addWorldGenForName("Dense Ores oregen", "com.rwtema.denseores.WorldGenOres", registeredGenerators);
            gc$addWorldGenForName("AE2 meteorites worldgen", "appeng.worldgen.MeteoriteWorldGen", registeredGenerators);

            try {
                var genThaumCraft = Class.forName("thaumcraft.common.lib.world.ThaumcraftWorldGenerator");
                if (ConfigManagerCore.worldgen.enableThaumCraftNodes) {
                    for (var gen : registeredGenerators) {
                        if (genThaumCraft.isInstance(gen)) {
                            gc$generatorTCAuraNodes = gen;
                            break;
                        }
                    }
                    if (gc$generatorTCAuraNodes != null) {
                        gc$generateTCAuraNodes = genThaumCraft.getDeclaredMethod("generateWildNodes", World.class, Random.class, int.class, int.class, boolean.class, boolean.class);
                        gc$generateTCAuraNodes.setAccessible(true);
                        Galacticraft.LOGGER.info("Whitelisting ThaumCraft aura node generation on planets.");
                    }
                }
            } catch (Exception ignored) {
            }
        }

        if (!gc$otherModGeneratorsWhitelist.isEmpty() || gc$generateTCAuraNodes != null) {
            try {
                var worldSeed = world.getSeed();

                var fmlRandom = gc$fmlRandom.get();
                fmlRandom.setSeed(worldSeed);
                var xSeed = fmlRandom.nextLong() >> 2 + 1L;
                var zSeed = fmlRandom.nextLong() >> 2 + 1L;
                var chunkSeed = (xSeed * chunkX + zSeed * chunkZ) ^ worldSeed;
                fmlRandom.setSeed(chunkSeed);

                for (var gen : gc$otherModGeneratorsWhitelist) {
                    gen.generate(fmlRandom, chunkX, chunkZ, world, chunkGenerator, chunkProvider);
                }
                if (gc$generateTCAuraNodes != null) {
                    gc$generateTCAuraNodes.invoke(gc$generatorTCAuraNodes, world, fmlRandom, chunkX, chunkZ, false, true);
                }
            } catch (Exception e) {
                Galacticraft.LOGGER.error("Error in another mod's worldgen.  This is *NOT* a Galacticraft bug, report it to the other mod please.");
                e.printStackTrace();
            }
        }
    }
}