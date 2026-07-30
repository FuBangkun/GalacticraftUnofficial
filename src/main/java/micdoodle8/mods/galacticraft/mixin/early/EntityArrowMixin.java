package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import net.minecraft.entity.projectile.EntityArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityArrow.class)
public abstract class EntityArrowMixin {
    @ModifyConstant(method = "onUpdate", constant = @Constant(floatValue = 0.05F))
    private float gc$onUpdate(float original) {
        var arrow = (EntityArrow) (Object) this;

        if (arrow.world.provider instanceof IGalacticraftWorldProvider) {
            return ((IGalacticraftWorldProvider) arrow.world.provider).getArrowGravity();
        }

        return original;
    }
}