/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.render.tile;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.client.model.OBJLoaderGC;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.function.Function;

@SideOnly(Side.CLIENT)
public class TileEntityLaserTurretRenderer extends TileEntitySpecialRenderer<TileEntityLaserTurret> {
    public static OBJModel.OBJBakedModel laserBase;
    public static OBJModel.OBJBakedModel laserPhalange;
    public static OBJModel.OBJBakedModel laserPhalangeAxle;
    public static OBJModel.OBJBakedModel laserTurrets;
    public static OBJModel.OBJBakedModel laserTurretsOff;
    public static OBJModel.OBJBakedModel orb1;
    public static OBJModel.OBJBakedModel orb2;

    private static final int CYLINDER_SEGMENTS = 8;
    private static final float[] COS_LUT = new float[CYLINDER_SEGMENTS + 1];
    private static final float[] SIN_LUT = new float[CYLINDER_SEGMENTS + 1];

    static {
        for (int i = 0; i <= CYLINDER_SEGMENTS; i++) {
            double angle = (2.0 * Math.PI * i) / CYLINDER_SEGMENTS;
            COS_LUT[i] = (float) Math.cos(angle);
            SIN_LUT[i] = (float) Math.sin(angle);
        }
    }

    public IBakedModel updateModels() {
        if (laserBase == null) {
            try {
                IModel model0 = OBJLoaderGC.instance.loadModel(new ResourceLocation(Reference.MOD_ID, "laser.obj"));
                IModel model1 = OBJLoaderGC.instance.loadModel(new ResourceLocation(Reference.MOD_ID, "orb.obj"));

                Function<ResourceLocation, TextureAtlasSprite> spriteFunction = location -> Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(location.toString());

                laserBase = (OBJModel.OBJBakedModel) model0.bake(new OBJModel.OBJState(List.of("baseConnector0", "baseConnector1"), false), DefaultVertexFormats.ITEM, spriteFunction);
                laserPhalange = (OBJModel.OBJBakedModel) model0.bake(new OBJModel.OBJState(List.of("phalange"), false), DefaultVertexFormats.ITEM, spriteFunction);
                laserPhalangeAxle = (OBJModel.OBJBakedModel) model0.bake(new OBJModel.OBJState(List.of("phalangeAxle"), false), DefaultVertexFormats.ITEM, spriteFunction);
                laserTurrets = (OBJModel.OBJBakedModel) model0.bake(new OBJModel.OBJState(List.of("turretLeft", "turretRight"), false), DefaultVertexFormats.ITEM, spriteFunction);
                laserTurretsOff = (OBJModel.OBJBakedModel) model0.bake(new OBJModel.OBJState(List.of("turretLeft_off", "turretRight_off"), false), DefaultVertexFormats.ITEM, spriteFunction);
                orb1 = (OBJModel.OBJBakedModel) model1.bake(new OBJModel.OBJState(List.of("inner_Icosphere"), false), DefaultVertexFormats.ITEM, spriteFunction);
                orb2 = (OBJModel.OBJBakedModel) model1.bake(new OBJModel.OBJState(List.of("outer_Icosphere.001"), false), DefaultVertexFormats.ITEM, spriteFunction);
            } catch (Exception e) {
                throw new IllegalStateException("Failed to load laser turret models", e);
            }
        }
        return laserBase;
    }

    @Override
    public void render(TileEntityLaserTurret tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.5F, (float) z + 0.5F);
        GlStateManager.pushMatrix();
        RenderHelper.disableStandardItemLighting();

        this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

        GlStateManager.shadeModel(Minecraft.isAmbientOcclusionEnabled() ? GL11.GL_SMOOTH : GL11.GL_FLAT);

        this.updateModels();

        GlStateManager.scale(1 / 16.0F, 1 / 16.0F, 1 / 16.0F);

        GlStateManager.pushMatrix();
        GlStateManager.scale(0.9F, 1.0F, 0.9F);
        ClientUtil.drawBakedModel(laserBase);
        GlStateManager.popMatrix();

        GlStateManager.rotate(tile.yaw, 0.0F, 1.0F, 0.0F);

        float partialRot = Math.signum(tile.pitch) * tile.pitch * (tile.pitch / 120.0F);
        GlStateManager.rotate(partialRot, 0.0F, 0.0F, -1.0F);

        GlStateManager.pushMatrix();
        GlStateManager.scale(1.1F, 1.0F, 1.0F);
        ClientUtil.drawBakedModel(laserPhalange);
        GlStateManager.popMatrix();

        GlStateManager.rotate(tile.pitch - partialRot, 0.0F, 0.0F, -1.0F);

        ClientUtil.drawBakedModel(laserPhalangeAxle);
        ClientUtil.drawBakedModel(tile.active ? laserTurrets : laserTurretsOff);

        GlStateManager.popMatrix();
        Tessellator tess = Tessellator.getInstance();

        float inv = (float) Math.pow(tile.chargeLevel / 5.0F + 1.0F, 2.5F);
        float invNext = (float) Math.pow((tile.chargeLevel + 1) / 5.0F + 1.0F, 2.5F);

        float rotate = Math.fma(invNext - inv, partialTicks, inv);

        float lightMapSaveX = OpenGlHelper.lastBrightnessX;
        float lightMapSaveY = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        if (tile.chargeLevel > 0) {
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.rotate(tile.yaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(tile.pitch, 0.0F, 0.0F, -1.0F);
            GlStateManager.translate(-0.6F, 0.28F, 0.0F);

            float chargeProgress = Math.min(1.0F, tile.chargeLevel / 10.0F);

            GlStateManager.disableTexture2D();
            GlStateManager.pushMatrix();
            GlStateManager.rotate(-rotate * 1.5F, 0.0F, 1.0F, 1.0F);

            BufferBuilder bb = tess.getBuffer();
            float boxSize = 0.10F + chargeProgress * 0.25F;
            render3DOctahedron(bb, boxSize, 0.0F, 1.0F, 0.6F, 0.8F);

            GlStateManager.popMatrix();
            GlStateManager.enableTexture2D();

            float baseScale = 0.04F;
            float maxAddition = 0.18F;
            float scale = baseScale + chargeProgress * maxAddition;

            GlStateManager.pushMatrix();
            GlStateManager.scale(scale, scale, scale);
            GlStateManager.rotate(rotate, 0.0F, 1.0F, 0.0F);
            ClientUtil.drawBakedModel(orb1);
            GlStateManager.rotate(rotate, 0.0F, 1.0F, 0.0F);
            ClientUtil.drawBakedModel(orb2);
            GlStateManager.popMatrix();

            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }

        if (tile.timeSinceShot > 0 && tile.timeSinceShot < 5) {
            Entity entity = tile.getWorld().getEntityByID(tile.targettedEntity);

            if (entity != null) {
                GlStateManager.disableTexture2D();
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.disableCull();

                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

                GlStateManager.rotate(tile.yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(tile.pitch, 0.0F, 0.0F, -1.0F);
                GlStateManager.translate(-0.6F, 0.28F, 0.0F);

                Vector3 vec = new Vector3(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
                vec.translate(new Vector3(-(tile.getPos().getX() + 0.5F), -(tile.getPos().getY() + 1.78F), -(tile.getPos().getZ() + 0.5F)));
                float dist = (float) vec.getMagnitude() - 0.8F;

                float shotTimer = (float) (Math.pow((5.0F - tile.timeSinceShot) / 5.0F + 1.0F, 2.5F) * 0.5F);
                float shotTimerNext = (float) (Math.pow((5.0F - (tile.timeSinceShot + 1)) / 5.0F + 1.0F, 2.5F) * 0.5F);
                float fade = Math.fma(shotTimerNext - shotTimer, partialTicks, shotTimer);

                BufferBuilder bb = tess.getBuffer();
                bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

                render3DCylinderLaser(bb, 0.12F, dist, fade, 0.0F, 1.0F, 0.2F, 0.35F);

                render3DCylinderLaser(bb, 0.05F, dist, fade, 0.7F, 1.0F, 0.7F, 0.85F);

                tess.draw();

                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                GlStateManager.enableCull();
                GlStateManager.enableTexture2D();
                GlStateManager.popMatrix();
            }
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightMapSaveX, lightMapSaveY);
        GlStateManager.popMatrix();
    }

    private static void render3DCylinderLaser(BufferBuilder bb, float baseRadius, float dist, float fade, float r, float g, float b, float a) {
        float rStart = baseRadius * fade;
        float rEnd = rStart * 0.4F;

        for (int i = 0; i < CYLINDER_SEGMENTS; i++) {
            float cosCurr = COS_LUT[i];
            float sinCurr = SIN_LUT[i];
            float cosNext = COS_LUT[i + 1];
            float sinNext = SIN_LUT[i + 1];

            float y1Start = cosCurr * rStart;
            float z1Start = sinCurr * rStart;
            float y2Start = cosNext * rStart;
            float z2Start = sinNext * rStart;

            float y1End = cosCurr * rEnd;
            float z1End = sinCurr * rEnd;
            float y2End = cosNext * rEnd;
            float z2End = sinNext * rEnd;

            bb.pos(0.0F, y1Start, z1Start).color(r, g, b, a).endVertex();
            bb.pos(0.0F, y2Start, z2Start).color(r, g, b, a).endVertex();
            bb.pos(-dist, y2End, z2End).color(r, g, b, a).endVertex();
            bb.pos(-dist, y1End, z1End).color(r, g, b, a).endVertex();
        }
    }

    private static void render3DOctahedron(BufferBuilder bb, float size, float r, float g, float b, float a) {
        bb.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);

        bb.pos(0, size, 0).color(r, g, b, a).endVertex(); bb.pos(size, 0, 0).color(r, g, b, a).endVertex();
        bb.pos(0, size, 0).color(r, g, b, a).endVertex(); bb.pos(-size, 0, 0).color(r, g, b, a).endVertex();
        bb.pos(0, size, 0).color(r, g, b, a).endVertex(); bb.pos(0, 0, size).color(r, g, b, a).endVertex();
        bb.pos(0, size, 0).color(r, g, b, a).endVertex(); bb.pos(0, 0, -size).color(r, g, b, a).endVertex();

        bb.pos(0, -size, 0).color(r, g, b, a).endVertex(); bb.pos(size, 0, 0).color(r, g, b, a).endVertex();
        bb.pos(0, -size, 0).color(r, g, b, a).endVertex(); bb.pos(-size, 0, 0).color(r, g, b, a).endVertex();
        bb.pos(0, -size, 0).color(r, g, b, a).endVertex(); bb.pos(0, 0, size).color(r, g, b, a).endVertex();
        bb.pos(0, -size, 0).color(r, g, b, a).endVertex(); bb.pos(0, 0, -size).color(r, g, b, a).endVertex();

        bb.pos(size, 0, 0).color(r, g, b, a).endVertex(); bb.pos(0, 0, size).color(r, g, b, a).endVertex();
        bb.pos(0, 0, size).color(r, g, b, a).endVertex(); bb.pos(-size, 0, 0).color(r, g, b, a).endVertex();
        bb.pos(-size, 0, 0).color(r, g, b, a).endVertex(); bb.pos(0, 0, -size).color(r, g, b, a).endVertex();
        bb.pos(0, 0, -size).color(r, g, b, a).endVertex(); bb.pos(size, 0, 0).color(r, g, b, a).endVertex();

        Tessellator.getInstance().draw();
    }
}