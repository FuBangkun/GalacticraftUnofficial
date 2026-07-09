package micdoodle8.mods.galacticraft.mixin.compatibility;

import micdoodle8.mods.galacticraft.core.energy.tile.TileCableIC2Sealed;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "ic2.core.block.wiring.TileEntityCable", remap = false)
public abstract class TileEntityCableMixin extends TileEntity {
	@SuppressWarnings("all")
	@Inject(method = "onLoaded", at = @At("HEAD"))
	private void onIC2CableLoaded(CallbackInfo ci) {
		if ((Object) this instanceof TileCableIC2Sealed) {
			TileCableIC2Sealed sealedCable = (TileCableIC2Sealed) (Object) this;
			World worldIn = sealedCable.getWorld();
			if (worldIn != null && !worldIn.isRemote) {
				sealedCable.onTick();
			}
		}
	}
}