package micdoodle8.mods.galacticraft.mixin.early;

import com.mojang.authlib.GameProfile;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("DataFlowIssue")
@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPMixin extends EntityPlayer {
    public EntityPlayerMPMixin(World worldIn, GameProfile gameProfileIn) {
        super(worldIn, gameProfileIn);
    }

    @Override
    public void updateRidden() {
        Galacticraft.proxy.player.updateRiddenPre((EntityPlayerMP) (Object) this);
        super.updateRidden();
        Galacticraft.proxy.player.updateRiddenPost((EntityPlayerMP) (Object) this);
    }

    @Inject(method = "dismountRidingEntity", at = @At("HEAD"), cancellable = true)
    public void gc$dismountRidingEntity(CallbackInfo ci) {
        if (Galacticraft.proxy.player.dismountEntity((EntityPlayerMP) (Object) this, this.getRidingEntity())) {
            ci.cancel();
        }
    }

    @Override
    public void move(MoverType type, double x, double y, double z) {
        super.move(type, x, y, z);
        Galacticraft.proxy.player.move((EntityPlayerMP) (Object) this, type, x, y, z);
    }

    @ModifyVariable(method = "attackEntityFrom", at = @At("HEAD"), argsOnly = true)
    private float gc$modifyDamageAmount(float amount, DamageSource source) {
        return Galacticraft.proxy.player.attackEntityFrom((EntityPlayerMP) (Object) this, source, amount);
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void gc$attackEntityFrom(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (amount == -1F) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "wakeUpPlayer", at = @At("HEAD"), cancellable = true)
    public void gc$wakeUpPlayer(boolean immediately, boolean updateWorldFlag, boolean setSpawn, CallbackInfo ci) {
        if (Galacticraft.proxy.player.wakeUpPlayer((EntityPlayerMP) (Object) this, immediately, updateWorldFlag, setSpawn)) {
            ci.cancel();
        }
    }

    @Override
    public void knockBack(Entity entityIn, float strength, double xRatio, double zRatio) {
        Galacticraft.proxy.player.knockBack((EntityPlayerMP) (Object) this, entityIn, strength, xRatio, zRatio);
    }

    @Inject(method = "isSpectator", at = @At("HEAD"), cancellable = true)
    private void gc$isSpectator(CallbackInfoReturnable<Boolean> cir) {
        if (Galacticraft.proxy.player.isSpectator((EntityPlayerMP) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
