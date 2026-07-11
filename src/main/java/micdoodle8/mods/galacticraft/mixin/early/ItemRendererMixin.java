package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
	@Inject(method = "renderOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;enableAlpha()V"))
	private void onBeforeEnableAlpha(float partialTicks, CallbackInfo ci) {
		if (ClientProxyCore.mc.player == null) {
			return;
		}

		boolean within = false;
		for (Map.Entry<Fluid, ResourceLocation> entry : ClientProxyCore.submergedTextures.entrySet()) {
			if (FluidUtil.isInsideOfFluid(ClientProxyCore.mc.player, entry.getKey())) {
				within = true;
				ClientProxyCore.mc.getTextureManager().bindTexture(entry.getValue());
				break;
			}
		}

		if (!within) {
			return;
		}

		Tessellator tessellator = Tessellator.getInstance();
		float f1 = ClientProxyCore.mc.player.getBrightness() / 3.0F;
		GlStateManager.color(f1, f1, f1, 1.0F);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		GlStateManager.pushMatrix();

		float f2 = 4.0F;
		float f3 = -1.1F;
		float f4 = 1.1F;
		float f5 = -1.1F;
		float f6 = 1.1F;
		float f7 = -0.25F;
		float f8 = -ClientProxyCore.mc.player.rotationYaw / 64.0F;
		float f9 = ClientProxyCore.mc.player.rotationPitch / 64.0F;

		BufferBuilder worldRenderer = tessellator.getBuffer();
		worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
		worldRenderer.pos(f3, f5, f7).tex(f2 + f8, f2 + f9).endVertex();
		worldRenderer.pos(f4, f5, f7).tex(0.0F + f8, f2 + f9).endVertex();
		worldRenderer.pos(f4, f6, f7).tex(0.0F + f8, 0.0F + f9).endVertex();
		worldRenderer.pos(f3, f6, f7).tex(f2 + f8, 0.0F + f9).endVertex();
		tessellator.draw();

		GlStateManager.popMatrix();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.disableBlend();
	}
}
