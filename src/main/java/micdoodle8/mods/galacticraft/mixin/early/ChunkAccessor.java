package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Chunk.class)
public interface ChunkAccessor {
    @Accessor("precipitationHeightMap")
    int[] getPrecipitationHeightMap();

    @Accessor("heightMap")
    int[] getHeightMap();

    @Accessor("heightMapMinimum")
    void setHeightMapMinimum(int heightMapMinimum);
}
