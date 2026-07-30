package micdoodle8.mods.galacticraft.planets.sol.world.gen;


import micdoodle8.mods.galacticraft.api.world.BiomeData;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;

public class BiomeFlatSol extends BiomeSol {
    public BiomeFlatSol(BiomeData properties) {
        super(properties);
    }

    @Override
    public void registerTypes(Biome b) {
        BiomeDictionary.addTypes(b, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DEAD);
    }
}
