package micdoodle8.mods.galacticraft.planets.sol.world.gen;

import micdoodle8.mods.galacticraft.api.world.BiomeData;
import micdoodle8.mods.galacticraft.api.world.BiomeGenBaseGC;
import micdoodle8.mods.galacticraft.planets.sol.SolFluids;
import micdoodle8.mods.galacticraft.planets.sol.SolModule;
import micdoodle8.mods.galacticraft.planets.sol.helper.SolHelper;
import net.minecraft.world.biome.Biome;

public class BiomeSol extends BiomeGenBaseGC {
    public static final Biome solFlat = new BiomeFlatSol(BiomeData.builder()
            .biomeName("Sol Flat")
            .baseHeight(1.5F)
            .heightVariation(0.4F)
            .rainfall(0.0F)
            .enableRain(false)
            .waterColor(0xFFFF00)
            .temperature((float) SolHelper.realTemperatureToMinecraftTemperature(((double) SolFluids.solPlasma.getTemperature()) - 273.15))
            .build()
    );

    BiomeSol(BiomeData var1) {
        super(var1, true);
    }
}