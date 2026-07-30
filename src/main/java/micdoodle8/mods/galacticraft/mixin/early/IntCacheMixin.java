package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.util.MapUtil;
import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import net.minecraft.world.gen.layer.IntCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = IntCache.class, priority = 999)
public abstract class IntCacheMixin {
    @Inject(method = "getIntCache", at = @At("HEAD"), cancellable = true)
    private static void gc$getIntCache(int size, CallbackInfoReturnable<int[]> cir) {
        if (MapUtil.backgroundMapping(Thread.currentThread())) {
            cir.setReturnValue(GCMixinBridge.getIntCache(size));
        }
    }

    @Inject(method = "resetIntCache", at = @At("HEAD"), cancellable = true)
    private static void gc$resetIntCache(CallbackInfo ci) {
        if (MapUtil.backgroundMapping(Thread.currentThread())) {
            GCMixinBridge.resetIntCache();
            ci.cancel();
        }
    }
}