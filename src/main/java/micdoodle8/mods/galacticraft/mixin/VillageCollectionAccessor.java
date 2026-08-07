package micdoodle8.mods.galacticraft.mixin;

import net.minecraft.village.VillageCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VillageCollection.class)
public interface VillageCollectionAccessor {
    @Accessor("tickCounter")
    int getTickCounter();

    @Accessor("tickCounter")
    void setTickCounter(int tickCounter);
}
