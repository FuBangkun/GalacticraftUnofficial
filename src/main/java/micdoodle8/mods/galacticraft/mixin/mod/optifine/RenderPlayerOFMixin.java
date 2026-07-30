package micdoodle8.mods.galacticraft.mixin.mod.optifine;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "RenderPlayerOF", remap = false)
public abstract class RenderPlayerOFMixin {
    @Inject(
            method = "registerOF",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gc$registerOF(CallbackInfo ci) {
        ci.cancel();
    }
}