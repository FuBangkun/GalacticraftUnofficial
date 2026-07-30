package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.client.SkyProviderEarth;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
    @Inject(method = "getRainStrength", at = @At("HEAD"), cancellable = true)
    private void gc$getRainStrength(float delta, CallbackInfoReturnable<Float> cir) {
        var world = (World) (Object) this;

        if (world.isRemote) {
            if (world.provider.getSkyRenderer() instanceof SkyProviderEarth) {
                cir.setReturnValue(0.0F);
                return;
            }
        }

        cir.setReturnValue(world.prevRainingStrength + (world.rainingStrength - world.prevRainingStrength) * delta);
    }
}