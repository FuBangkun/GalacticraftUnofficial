package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.IOrbitDimension;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityItem.class)
public abstract class EntityItemMixin {
	@ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.03999999910593033D))
	private double modifyItemGravity(double original) {
		EntityItem item = (EntityItem) (Object) this;

		if (item.world.provider instanceof IGalacticraftWorldProvider) {
			IGalacticraftWorldProvider customProvider = (IGalacticraftWorldProvider) item.world.provider;
			return Math.max(0.002D, 0.03999999910593033D - (customProvider instanceof IOrbitDimension ? 0.05999999910593033D : customProvider.getGravity()) / 1.75D);
		}

		return original;
	}
}