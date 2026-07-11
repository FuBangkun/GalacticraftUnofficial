package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {
	@Redirect(method = "setupTerrain(Lnet/minecraft/entity/Entity;DLnet/minecraft/client/renderer/culling/ICamera;IZ)V", at = @At(value = "NEW", target = "net/minecraft/util/math/BlockPos", ordinal = 0))
	private BlockPos redirectBlockPos1(double x, double y, double z, Entity viewEntity, double partialTicks) {
		if (viewEntity.posY >= 256.0D) {
			return new BlockPos(x, 255.0D, z);
		} else {
			return new BlockPos(x, y, z);
		}
	}
}
