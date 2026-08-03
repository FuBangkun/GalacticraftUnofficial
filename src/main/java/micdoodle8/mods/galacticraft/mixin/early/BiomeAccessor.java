package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Biome.class)
public interface BiomeAccessor {
    @Invoker("getBaseHeight")
    float invokeGetBaseHeight();

    @Invoker("getHeightVariation")
    float invokeGetHeightVariation();

    @Invoker("getWaterColor")
    int invokeGetWaterColor();
}
