package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import net.minecraft.world.gen.layer.IntCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = IntCache.class, priority = 999)
public class IntCacheMixin {
	@Inject(method = "getIntCache", at = @At("HEAD"), cancellable = true)
	private static void onGetIntCacheHead(int size, CallbackInfoReturnable<int[]> cir) {
		if (MapUtil.backgroundMapping(Thread.currentThread())) {
			cir.setReturnValue(GCMixinBridge.getIntCache(size));
		}
	}

	@Inject(method = "resetIntCache", at = @At("HEAD"), cancellable = true)
	private static void onResetIntCacheHead(CallbackInfo ci) {
		if (MapUtil.backgroundMapping(Thread.currentThread())) {
			GCMixinBridge.resetIntCache();
			ci.cancel();
		}
	}
}