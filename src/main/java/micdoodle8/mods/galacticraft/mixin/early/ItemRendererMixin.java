package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Inject(method = "renderOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;enableAlpha()V"))
    private void gc$renderOverlays(float partialTicks, CallbackInfo ci) {
        var player = ClientProxyCore.mc.player;
        if (player == null) {
            return;
        }

        ResourceLocation textureToBind = null;
        for (var entry : ClientProxyCore.submergedTextures.entrySet()) {
            if (FluidUtil.isInsideOfFluid(player, entry.getKey())) {
                textureToBind = entry.getValue();
                break;
            }
        }

        if (textureToBind == null) {
            return;
        }

        ClientProxyCore.mc.getTextureManager().bindTexture(textureToBind);

        var tessellator = Tessellator.getInstance();
        var brightness = player.getBrightness() / 3.0F;

        GlStateManager.color(brightness, brightness, brightness, 1.0F);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );
        GlStateManager.pushMatrix();

        var uOffset = -player.rotationYaw / 64.0F;
        var vOffset = player.rotationPitch / 64.0F;

        var buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(-1.1F, -1.1F, -0.25F).tex(4.0F + uOffset, 4.0F + vOffset).endVertex();
        buffer.pos(1.1F, -1.1F, -0.25F).tex(uOffset, 4.0F + vOffset).endVertex();
        buffer.pos(1.1F, 1.1F, -0.25F).tex(uOffset, vOffset).endVertex();
        buffer.pos(-1.1F, 1.1F, -0.25F).tex(4.0F + uOffset, vOffset).endVertex();
        tessellator.draw();

        GlStateManager.popMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }
}