package micdoodle8.mods.galacticraft.mixin.compatibility;

import micdoodle8.mods.galacticraft.GCMixinBridge;
import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

/**
 * Used to supplement the hard-coded blocklist in AE2's MeteoritePlacer class
 */
@Pseudo
@Mixin(targets = "appeng.worldgen.MeteoritePlacer", remap = false)
public abstract class MeteoritePlacerMixin {
	@Final
	@Shadow
	private Collection<Block> validSpawn;

	@Inject(method = "<init>()V", at = @At("RETURN"))
	private void onConstructorReturn(CallbackInfo ci) {
		if (this.validSpawn != null && !GCMixinBridge.spawnListAE2_GC.isEmpty()) {
			this.validSpawn.addAll(GCMixinBridge.spawnListAE2_GC);
		}
	}
}