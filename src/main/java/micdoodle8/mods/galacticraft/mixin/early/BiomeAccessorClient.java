package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Biome.class)
public interface BiomeAccessorClient {
    @Invoker("getWaterColor")
    int invokeGetWaterColor();
}
