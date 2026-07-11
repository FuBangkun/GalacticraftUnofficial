package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiSleepMP.class)
public class GuiSleepMPMixin {
	@Inject(method = "wakeFromSleep", at = @At("HEAD"))
	private void onWakeFromSleepHead(CallbackInfo ci) {
		try {
			MinecraftForge.EVENT_BUS.post(new EventHandlerGC.SleepCancelledEvent());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
