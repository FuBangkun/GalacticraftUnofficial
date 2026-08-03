/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.render.entity;

import com.google.common.collect.ImmutableList;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.mars.client.model.ModelBalloonParachute;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityLandingBalloons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.Objects;

@SideOnly(Side.CLIENT)
public class RenderLandingBalloons extends Render<EntityLandingBalloons> {
    private static final ResourceLocation BALLOON_OBJ_RESOURCE = new ResourceLocation(Reference.MOD_ID, "landing_balloon.obj");
    private static final ImmutableList<String> BALLOON_MODEL_DOMAINS = ImmutableList.of("Sphere");
    private static final float PARACHUTE_RENDER_ALTITUDE = 500.0F;

    private final ModelBalloonParachute parachuteModel = new ModelBalloonParachute();
    private IBakedModel balloonModel;

    public RenderLandingBalloons(RenderManager manager) {
        super(manager);
        this.shadowSize = 1.2F;
    }

    private void ensureModelLoaded() {
        if (this.balloonModel == null) {
            try {
                this.balloonModel = Objects.requireNonNull(
                        ClientUtil.modelFromOBJ(BALLOON_OBJ_RESOURCE, BALLOON_MODEL_DOMAINS),
                        "Failed to load OBJ model for landing balloon"
                );
            } catch (Exception e) {
                throw new IllegalStateException("Critical error loading balloon model: " + BALLOON_OBJ_RESOURCE, e);
            }
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLandingBalloons entity) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }

    @Override
    public void doRender(EntityLandingBalloons entity, double x, double y, double z, float entityYaw, float partialTicks) {
        float interpolatedYaw = Math.fma(entity.rollYaw - entity.prevRollYaw, partialTicks, entity.prevRollYaw);
        float interpolatedPitch = Math.fma(entity.rollPitch - entity.prevRollPitch, partialTicks, entity.prevRollPitch);

        GlStateManager.disableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y + 0.8F, (float) z);

        GlStateManager.rotate(interpolatedYaw, 0.0F, 1.0F, 0.0F);   // Yaw angle
        GlStateManager.rotate(interpolatedPitch, 1.0F, 0.0F, 0.0F); // Main roll angle
        GlStateManager.rotate(interpolatedPitch * 0.5F, 0.0F, 0.0F, 1.0F); // Rolling side roll

        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);

        this.ensureModelLoaded();
        this.bindEntityTexture(entity);

        GlStateManager.shadeModel(Minecraft.isAmbientOcclusionEnabled() ? GL11.GL_SMOOTH : GL11.GL_FLAT);

        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        ClientUtil.drawBakedModel(this.balloonModel);
        GlStateManager.popMatrix();

        if (entity.posY >= PARACHUTE_RENDER_ALTITUDE) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x - 1.25F, (float) y - 0.93F, (float) z - 0.3F);
            GlStateManager.scale(2.5F, 3.0F, 2.5F);
            this.parachuteModel.renderAll();
            GlStateManager.popMatrix();
        }

        RenderHelper.enableStandardItemLighting();
    }

    @Override
    public boolean shouldRender(EntityLandingBalloons lander, ICamera camera, double camX, double camY, double camZ) {
        var renderBoundingBox = lander.getEntityBoundingBox().grow(2.0D, 1.0D, 2.0D);
        return lander.isInRangeToRender3d(camX, camY, camZ) && camera.isBoundingBoxInFrustum(renderBoundingBox);
    }
}