package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public EntityPlayerSP player;

    @Inject(
            method = "processKeyBinds",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/settings/KeyBinding;isPressed()Z",
                    ordinal = 0
            )
    )
    private void gc$clearSwapHandsIfHoldingTwoHanded(CallbackInfo ci) {
        if (this.player != null && gc$isHoldingHoldableItem(this.player)) {
            KeyBinding swapKey = ((Minecraft) (Object) this).gameSettings.keyBindSwapHands;
            ((KeyBindingAccessor) swapKey).gc$unpressKey();
        }
    }

    @Unique
    private boolean gc$isHoldingHoldableItem(EntityPlayerSP player) {
        ItemStack main = player.getHeldItemMainhand();
        if (!main.isEmpty() && main.getItem() instanceof IHoldableItem) {
            return true;
        }
        ItemStack off = player.getHeldItemOffhand();
        return !off.isEmpty() && off.getItem() instanceof IHoldableItem;
    }
}