package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldProvider.class)
public interface WorldProviderAccessor {
    @Accessor("world")
    World getWorld();
}
