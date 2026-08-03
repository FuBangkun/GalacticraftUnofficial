package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.network.NetHandlerPlayClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NetHandlerPlayClient.class)
public abstract class NetHandlerPlayClientMixin {
    @Redirect(
            method = "handleSetPassengers",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiIngame;setOverlayMessage(Ljava/lang/String;Z)V"
            )
    )
    private void redirectSetOverlayMessageOnMount(GuiIngame instance, String message, boolean animateColor) {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player != null && mc.player.getRidingEntity() instanceof IIgnoreShift ignoreShift && ignoreShift.shouldIgnoreShiftExit()) {
            return;
        }

        instance.setOverlayMessage(message, animateColor);
    }
}
