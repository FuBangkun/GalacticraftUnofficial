package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(KeyBinding.class)
public interface KeyBindingAccessor {
    @Invoker("unpressKey")
    void gc$unpressKey();
}