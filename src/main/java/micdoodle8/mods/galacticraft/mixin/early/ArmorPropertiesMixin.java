package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.common.ISpecialArmor;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ISpecialArmor.ArmorProperties.class, remap = false)
public abstract class ArmorPropertiesMixin {
    @Redirect(method = "applyArmor", at = @At(value = "FIELD", target = "Lnet/minecraftforge/common/ISpecialArmor$ArmorProperties;AbsorbRatio:D", opcode = Opcodes.GETFIELD))
    private static double redirectAbsorbRatio(ISpecialArmor.ArmorProperties prop, EntityLivingBase entity) {
        return prop.AbsorbRatio * GCMixinBridge.armorDamageHook(entity);
    }

    @Redirect(method = "applyArmor", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(DD)D"))
    private static double redirectArmorDamageMax(double a, double b, EntityLivingBase entity) {
        return (float) (Math.max(a, b) * GCMixinBridge.armorDamageHook(entity));
    }
}