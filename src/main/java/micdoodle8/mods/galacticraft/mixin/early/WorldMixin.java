package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.client.SkyProviderOverworld;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
	@Inject(method = "getRainStrength", at = @At("HEAD"), cancellable = true)
	private void getRainStrengthMixin(float partialTicks, CallbackInfoReturnable<Float> cir) {
		World world = (World) (Object) this;

		if (world.isRemote) {
			if (world.provider.getSkyRenderer() instanceof SkyProviderOverworld) {
				cir.setReturnValue(0.0F);
				return;
			}
		}

		cir.setReturnValue(world.prevRainingStrength + (world.rainingStrength - world.prevRainingStrength) * partialTicks);
	}
}