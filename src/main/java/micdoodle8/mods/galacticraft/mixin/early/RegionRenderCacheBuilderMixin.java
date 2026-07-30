package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.util.BlockRenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RegionRenderCacheBuilder.class)
public abstract class RegionRenderCacheBuilderMixin {
    @Inject(method = "getWorldRendererByLayer", at = @At("RETURN"))
    private void gc$getWorldRendererByLayer(BlockRenderLayer layer, CallbackInfoReturnable<BufferBuilder> cir) {
        var buffer = cir.getReturnValue();
        if (buffer != null) {
            GCMixinBridge.renderBuilder.set(buffer);
        }
    }
}
