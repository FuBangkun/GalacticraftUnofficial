package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {
    @ModifyConstant(method = "travel", constant = @Constant(doubleValue = 0.08D))
    private double gc$travel(double original) {
        return GCMixinBridge.getGravityForEntity((EntityLivingBase) (Object) this);
    }

    @ModifyArg(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V"), index = 0)
    private int gc$attackEntityFrom(int originalDamage) {
        return (int) (originalDamage * GCMixinBridge.armorDamageHook((EntityLivingBase) (Object) this));
    }
}