package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Redirect(
            method = "canRenderOnFire",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isBurning()Z")
    )
    private boolean gc$canRenderOnFire(Entity entity) {
        if (entity.world == null || !(entity.world.provider instanceof IGalacticraftWorldProvider)) {
            return entity.isBurning();
        }

        if (!(entity instanceof EntityLivingBase) && !(entity instanceof EntityArrow)) {
            return entity.isBurning();
        }

        if (entity.isBurning()) {
            if (OxygenUtil.noAtmosphericCombustion(entity.world.provider)) {
                return OxygenUtil.isAABBInBreathableAirBlock(entity.world, entity.getEntityBoundingBox());
            } else {
                return true;
            }
        }

        return false;
    }
}
