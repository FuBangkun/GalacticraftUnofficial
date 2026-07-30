/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity;

import com.google.common.base.Function;
import com.google.common.collect.ImmutableList;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.model.OBJLoaderGC;
import micdoodle8.mods.galacticraft.core.perlin.NoiseModule;
import micdoodle8.mods.galacticraft.core.perlin.generator.Gradient;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Random;

public class RenderAstroMiner extends Render<EntityAstroMiner> {

    private static final float LSIZE = 0.12F;
    private static final float RETRACTIONSPEED = 0.02F;
    public static ResourceLocation scanTexture;

    static {
        scanTexture = new ResourceLocation(Reference.MOD_ID, "textures/misc/gradient.png");
    }

    private final NoiseModule wobbleX;
    private final NoiseModule wobbleY;
    private final NoiseModule wobbleZ;
    private final NoiseModule wobbleXX;
    private final NoiseModule wobbleYY;
    private final NoiseModule wobbleZZ;
    private float lastPartTime;
    private OBJModel.OBJBakedModel mainModel;
    private OBJModel.OBJBakedModel hoverPadMain;
    private OBJModel.OBJBakedModel hoverPadGlow;
    private OBJModel.OBJBakedModel mainModelInactive;
    private OBJModel.OBJBakedModel modellaser1;
    private OBJModel.OBJBakedModel modellaser3;
    private OBJModel.OBJBakedModel modellasergl;

    public RenderAstroMiner(RenderManager renderManager) {
        super(renderManager);
        this.shadowSize = 2F;

        Random rand = new Random();
        this.wobbleX = new Gradient(rand.nextLong(), 2, 1);
        this.wobbleX.ampl = 0.5F;
        this.wobbleX.freqX = 0.025F;

        this.wobbleY = new Gradient(rand.nextLong(), 2, 1);
        this.wobbleY.ampl = 0.6F;
        this.wobbleY.freqX = 0.025F;

        this.wobbleZ = new Gradient(rand.nextLong(), 2, 1);
        this.wobbleZ.ampl = 0.1F;
        this.wobbleZ.freqX = 0.025F;

        this.wobbleXX = new Gradient(rand.nextLong(), 2, 1);
        this.wobbleXX.ampl = 0.1F;
        this.wobbleXX.freqX = 0.8F;

        this.wobbleYY = new Gradient(rand.nextLong(), 2, 1);
        this.wobbleYY.ampl = 0.15F;
        this.wobbleYY.freqX = 0.8F;

        this.wobbleZZ = new Gradient(rand.nextLong(), 2, 1);
        this.wobbleZZ.ampl = 0.04F;
        this.wobbleZZ.freqX = 0.8F;
    }

    private void updateModels() {
        if (this.mainModel == null) {
            try {
                IModel model = OBJLoaderGC.instance.loadModel(new ResourceLocation(Reference.MOD_ID, "astro_miner_full.obj"));
                Function<ResourceLocation, TextureAtlasSprite> spriteFunction = location -> Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(location.toString());
                this.mainModel = (OBJModel.OBJBakedModel) model.bake(new OBJModel.OBJState(ImmutableList.of("Hull", "Lasers"), false), DefaultVertexFormats.ITEM, spriteFunction);
                this.hoverPadMain = (OBJModel.OBJBakedModel) model.bake(new OBJModel.OBJState(ImmutableList.of("HoverPad"), false), DefaultVertexFormats.ITEM, spriteFunction);
                this.hoverPadGlow = (OBJModel.OBJBakedModel) model.bake(new OBJModel.OBJState(ImmutableList.of("Glow"), false), DefaultVertexFormats.ITEM, spriteFunction);
                this.modellaser1 = (OBJModel.OBJBakedModel) model.bake(new OBJModel.OBJState(ImmutableList.of("Main_Laser_Front"), false), DefaultVertexFormats.ITEM, spriteFunction);
                this.modellaser3 = (OBJModel.OBJBakedModel) model.bake(new OBJModel.OBJState(ImmutableList.of("Main_Laser_Center"), false), DefaultVertexFormats.ITEM, spriteFunction);
                this.modellasergl = (OBJModel.OBJBakedModel) model.bake(new OBJModel.OBJState(ImmutableList.of("Main_Laser_Left_Guard"), false), DefaultVertexFormats.ITEM, spriteFunction);

                model = OBJLoaderGC.instance.loadModel(new ResourceLocation(Reference.MOD_ID, "astro_miner_full_off.obj"));
                this.mainModelInactive = (OBJModel.OBJBakedModel) model.bake(new OBJModel.OBJState(ImmutableList.of("Hull", "Lasers", "HoverPad"), false), DefaultVertexFormats.ITEM, spriteFunction);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void doRender(EntityAstroMiner astroMiner, double x, double y, double z, float f, float partialTickTime) {
        int ais = astroMiner.AIstate;
        boolean active = ais > EntityAstroMiner.AISTATE_ATBASE;
        float time = astroMiner.ticksExisted + partialTickTime;
        float sinOfTheTime = (MathHelper.sin(time / 4) + 1F) / 4F + 0.5F;
        float wx = active ? (float) (this.wobbleX.evalNoise(time) + this.wobbleXX.evalNoise(time)) : 0F;
        float wy = active ? (float) (this.wobbleY.evalNoise(time) + this.wobbleYY.evalNoise(time)) : 0F;
        float wz = active ? (float) (this.wobbleZ.evalNoise(time) + this.wobbleZZ.evalNoise(time)) : 0F;
        float partTime = partialTickTime - this.lastPartTime;
        this.lastPartTime = partialTickTime;

        while (partTime < 0) {
            partTime += 1F;
        }

        this.updateModels();
        this.bindEntityTexture(astroMiner);

        if (Minecraft.isAmbientOcclusionEnabled()) {
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
        } else {
            GlStateManager.shadeModel(GL11.GL_FLAT);
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();

        final float rotPitch = astroMiner.prevRotationPitch + (astroMiner.rotationPitch - astroMiner.prevRotationPitch) * partialTickTime;
        final float rotYaw = astroMiner.prevRotationYaw + (astroMiner.rotationYaw - astroMiner.prevRotationYaw) * partialTickTime;

        GlStateManager.translate((float) x, (float) y + 1.4F, (float) z);
        float partBlock = switch (astroMiner.facing) {
            case DOWN -> (float) (astroMiner.posY % 2D);
            case UP -> 1F - (float) (astroMiner.posY % 2D);
            case NORTH -> (float) (astroMiner.posZ % 2D);
            case SOUTH -> 1F - (float) (astroMiner.posZ % 2D);
            case WEST -> (float) (astroMiner.posX % 2D);
            case EAST -> 1F - (float) (astroMiner.posX % 2D);
        };

        partBlock /= 0.06F;

        GlStateManager.rotate(rotYaw + 180F, 0, 1, 0);

        if (rotPitch != 0F) {
            GlStateManager.translate(-0.65F, -0.65F, 0);
            GlStateManager.rotate(rotPitch / 4F, 1, 0, 0);
            GlStateManager.translate(0.65F, 0.65F, 0);
        }

        GlStateManager.translate(0F, -0.42F, 0.28F);
        GlStateManager.scale(0.0495F, 0.0495F, 0.0495F);
        GlStateManager.translate(wx, wy, wz);

        if (active) {
            ClientUtil.drawBakedModel(this.mainModel);
            this.renderLaserModel(astroMiner.retraction);

            float lightMapSaveX = OpenGlHelper.lastBrightnessX;
            float lightMapSaveY = OpenGlHelper.lastBrightnessY;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
            GlStateManager.disableLighting();
            GlStateManager.color(sinOfTheTime, sinOfTheTime, sinOfTheTime, 1.0F);
            ClientUtil.drawBakedModel(this.hoverPadMain);

            GlStateManager.disableCull();
            GlStateManager.disableAlpha();
            GlStateManager.depthMask(false);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.enableBlend();
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GlStateManager.color(sinOfTheTime, sinOfTheTime, sinOfTheTime, 0.6F);
            ClientUtil.drawBakedModel(this.hoverPadGlow);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

            if (ais < EntityAstroMiner.AISTATE_DOCKING) {
                // This is the scanning lasers:
                FMLClientHandler.instance().getClient().renderEngine.bindTexture(scanTexture);
                final Tessellator tess = Tessellator.getInstance();
                GlStateManager.color(0, 0.6F, 1.0F, 0.2F);
                BufferBuilder worldRenderer = tess.getBuffer();
                float scanProgress = (MathHelper.cos(partBlock * 0.012F * 6.283F)) * 0.747F;
                float scanAngle = 0.69866F - scanProgress * scanProgress;
                float scanEndX = 38.77F * MathHelper.sin(scanAngle);
                float scanEndY = 32F;
                float scanEndZ = 38.77F * MathHelper.cos(scanAngle);
                scanEndZ += 20F;
                worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                worldRenderer.pos(15.6F, -0.6F, -20F).tex(0D, 0D).endVertex();
                worldRenderer.pos(15.6F + scanEndX, scanEndY - 0.6F, -scanEndZ).tex(1D, 0D).endVertex();
                worldRenderer.pos(15.6F + scanEndX, -0.6F - scanEndY, -scanEndZ).tex(1D, 1D).endVertex();
                worldRenderer.pos(15.6F, -0.7F, -20F).tex(0D, 1D).endVertex();
                tess.draw();
                worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                worldRenderer.pos(-15.6F, -0.6F, -20F).tex(0D, 0D).endVertex();
                worldRenderer.pos(-15.6F - scanEndX, scanEndY - 0.6F, -scanEndZ).tex(1D, 0D).endVertex();
                worldRenderer.pos(-15.6F - scanEndX, -0.6F - scanEndY, -scanEndZ).tex(1D, 1D).endVertex();
                worldRenderer.pos(-15.6F, -0.7F, -20F).tex(0D, 1D).endVertex();
                tess.draw();

                int removeCount = 0;
                int afterglowCount = 0;
                GlStateManager.popMatrix();
                GlStateManager.pushMatrix();
                GlStateManager.translate((float) (x - astroMiner.posX), (float) (y - astroMiner.posY), (float) (z - astroMiner.posZ));

                for (Integer blockTime : new ArrayList<>(astroMiner.laserTimes)) {
                    if (blockTime < astroMiner.ticksExisted - 19) {
                        removeCount++;
                    } else if (blockTime < astroMiner.ticksExisted - 3) {
                        afterglowCount++;
                    }
                }
                if (removeCount > 0) {
                    astroMiner.removeLaserBlocks(removeCount);
                }
                int count = 0;
                for (BlockVec3 blockLaser : new ArrayList<>(astroMiner.laserBlocks)) {
                    if (count < afterglowCount) {
                        int fade = astroMiner.ticksExisted - astroMiner.laserTimes.get(count) - 8;
                        if (fade < 0) {
                            fade = 0;
                        }
                        this.doAfterGlow(blockLaser, fade);
                    } else {
                        this.doLaser(astroMiner, blockLaser);
                    }
                    count++;
                }
                if (astroMiner.retraction > 0F) {
                    astroMiner.retraction -= RETRACTIONSPEED * partTime;
                    if (astroMiner.retraction < 0F) {
                        astroMiner.retraction = 0F;
                    }
                }
                GlStateManager.popMatrix();
            } else {
                if (astroMiner.retraction < 1F) {
                    astroMiner.retraction += RETRACTIONSPEED * partTime;
                    if (astroMiner.retraction > 1F) {
                        astroMiner.retraction = 1F;
                    }
                }
                GlStateManager.popMatrix();
            }
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.enableCull();
            GlStateManager.enableAlpha();
            GlStateManager.enableLighting();
            GlStateManager.depthMask(true);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightMapSaveX, lightMapSaveY);
        } else {
            this.bindEntityTexture(astroMiner);
            ClientUtil.drawBakedModel(this.mainModelInactive);
            this.renderLaserModel(astroMiner.retraction);
            if (astroMiner.retraction < 1F) {
                astroMiner.retraction += RETRACTIONSPEED * partTime;
                if (astroMiner.retraction > 1F) {
                    astroMiner.retraction = 1F;
                }
            }
            GlStateManager.popMatrix();
        }
    }

    private void doAfterGlow(BlockVec3 blockLaser, int level) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(blockLaser.x, blockLaser.y, blockLaser.z);
        final Tessellator tess = Tessellator.getInstance();
        BufferBuilder worldRenderer = tess.getBuffer();
        GlStateManager.color(1.0F, 0.7F, 0.7F, 0.016667F * (12 - level));
        float cA = -0.01F;
        float cB = 1.01F;
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cB, cA).tex(0D, 1D).endVertex();
        worldRenderer.pos(cB, cB, cA).tex(1D, 1D).endVertex();
        worldRenderer.pos(cB, cB, cB).tex(1D, 0D).endVertex();
        worldRenderer.pos(cA, cB, cB).tex(0D, 0D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cA, cA).tex(0D, 0D).endVertex();
        worldRenderer.pos(cA, cA, cB).tex(0D, 1D).endVertex();
        worldRenderer.pos(cB, cA, cB).tex(1D, 1D).endVertex();
        worldRenderer.pos(cB, cA, cA).tex(1D, 0D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cA, cA).tex(1D, 0D).endVertex();
        worldRenderer.pos(cA, cB, cA).tex(0D, 0D).endVertex();
        worldRenderer.pos(cA, cB, cB).tex(0D, 1D).endVertex();
        worldRenderer.pos(cA, cA, cB).tex(1D, 1D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cB, cA, cA).tex(1D, 1D).endVertex();
        worldRenderer.pos(cB, cA, cB).tex(1D, 0D).endVertex();
        worldRenderer.pos(cB, cB, cB).tex(0D, 0D).endVertex();
        worldRenderer.pos(cB, cB, cA).tex(0D, 1D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cA, cA).tex(1D, 0D).endVertex();
        worldRenderer.pos(1F, cA, cA).tex(0D, 0D).endVertex();
        worldRenderer.pos(1F, 1F, cA).tex(0D, 1D).endVertex();
        worldRenderer.pos(cA, 1F, cA).tex(1D, 1D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(1F, cA, 1F).tex(1D, 1D).endVertex();
        worldRenderer.pos(cA, cA, 1F).tex(1D, 0D).endVertex();
        worldRenderer.pos(cA, 1F, 1F).tex(0D, 0D).endVertex();
        worldRenderer.pos(1F, 1F, 1F).tex(0D, 1D).endVertex();
        tess.draw();
        GlStateManager.popMatrix();
    }

    private void doLaser(EntityAstroMiner entity, BlockVec3 blockLaser) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(blockLaser.x, blockLaser.y, blockLaser.z);
        final Tessellator tess = Tessellator.getInstance();
        BufferBuilder worldRenderer = tess.getBuffer();
        GlStateManager.color(1.0F, 0.7F, 0.7F, 0.2F);
        float cA = -0.01F;
        float cB = 1.01F;
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cB, cA).tex(0D, 1D).endVertex();
        worldRenderer.pos(cB, cB, cA).tex(1D, 1D).endVertex();
        worldRenderer.pos(cB, cB, cB).tex(1D, 0D).endVertex();
        worldRenderer.pos(cA, cB, cB).tex(0D, 0D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cA, cA).tex(0D, 0D).endVertex();
        worldRenderer.pos(cA, cA, cB).tex(0D, 1D).endVertex();
        worldRenderer.pos(cB, cA, cB).tex(1D, 1D).endVertex();
        worldRenderer.pos(cB, cA, cA).tex(1D, 0D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cA, cA).tex(1D, 0D).endVertex();
        worldRenderer.pos(cA, cB, cA).tex(0D, 0D).endVertex();
        worldRenderer.pos(cA, cB, cB).tex(0D, 1D).endVertex();
        worldRenderer.pos(cA, cA, cB).tex(1D, 1D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cB, cA, cA).tex(1D, 1D).endVertex();
        worldRenderer.pos(cB, cA, cB).tex(1D, 0D).endVertex();
        worldRenderer.pos(cB, cB, cB).tex(0D, 0D).endVertex();
        worldRenderer.pos(cB, cB, cA).tex(0D, 1D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(cA, cA, cA).tex(1D, 0D).endVertex();
        worldRenderer.pos(1F, cA, cA).tex(0D, 0D).endVertex();
        worldRenderer.pos(1F, 1F, cA).tex(0D, 1D).endVertex();
        worldRenderer.pos(cA, 1F, cA).tex(1D, 1D).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(1F, cA, 1F).tex(1D, 1D).endVertex();
        worldRenderer.pos(cA, cA, 1F).tex(1D, 0D).endVertex();
        worldRenderer.pos(cA, 1F, 1F).tex(0D, 0D).endVertex();
        worldRenderer.pos(1F, 1F, 1F).tex(0D, 1D).endVertex();
        tess.draw();

        GlStateManager.color(1.0F, 0.79F, 0.79F, 0.17F);
        float bb = 1.7F;
        float cc = 0.4F;
        float radiansYaw = entity.rotationYaw / Constants.RADIANS_TO_DEGREES;
        float radiansPitch = entity.rotationPitch / Constants.RADIANS_TO_DEGREES / 4F;
        float mainLaserX = bb * MathHelper.sin(radiansYaw) * MathHelper.cos(radiansPitch);
        float mainLaserY = cc + bb * MathHelper.sin(radiansPitch);
        float mainLaserZ = bb * MathHelper.cos(radiansYaw) * MathHelper.cos(radiansPitch);

        mainLaserX = (float) (mainLaserX + (entity.posX - blockLaser.x));
        mainLaserY = (float) (mainLaserY + (entity.posY - blockLaser.y));
        mainLaserZ = (float) (mainLaserZ + (entity.posZ - blockLaser.z));

        float xD = mainLaserX - 0.5F;
        float yD = mainLaserY - 0.5F;
        float zD = mainLaserZ - 0.5F;
        float xx, yy, zz;

        if (entity.facing.getIndex() > EnumFacing.SOUTH.getIndex()) {
            xx = xD < 0 ? cA : cB;
            this.drawLaserX(mainLaserX, mainLaserY, mainLaserZ, xx, 0.5F, 0.5F);
        } else if (entity.facing.getIndex() <= EnumFacing.UP.getIndex()) {
            yy = yD < 0 ? cA : cB;
            this.drawLaserY(mainLaserX, mainLaserY, mainLaserZ, 0.5F, yy, 0.5F);
        } else {
            zz = zD < 0 ? cA : cB;
            this.drawLaserZ(mainLaserX, mainLaserY, mainLaserZ, 0.5F, 0.5F, zz);
        }

        GlStateManager.popMatrix();
    }

    private void drawLaserX(float x1, float y1, float z1, float x2, float y2, float z2) {
        final Tessellator tess = Tessellator.getInstance();
        BufferBuilder worldRenderer = tess.getBuffer();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1, y1 - 0.01F, z1 - 0.01F).endVertex();
        worldRenderer.pos(x2, y2 - LSIZE, z2 - LSIZE).endVertex();
        worldRenderer.pos(x2, y2 + LSIZE, z2 - LSIZE).endVertex();
        worldRenderer.pos(x1, y1 + 0.01F, z1 - 0.01F).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1, y1 - 0.01F, z1 + 0.01F).endVertex();
        worldRenderer.pos(x2, y2 - LSIZE, z2 + LSIZE).endVertex();
        worldRenderer.pos(x2, y2 + LSIZE, z2 + LSIZE).endVertex();
        worldRenderer.pos(x1, y1 + 0.01F, z1 + 0.01F).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1, y1 - 0.01F, z1 - 0.01F).endVertex();
        worldRenderer.pos(x2, y2 - LSIZE, z2 - LSIZE).endVertex();
        worldRenderer.pos(x2, y2 - LSIZE, z2 + LSIZE).endVertex();
        worldRenderer.pos(x1, y1 - 0.01F, z1 + 0.01F).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1, y1 + 0.01F, z1 + 0.01F).endVertex();
        worldRenderer.pos(x2, y2 + LSIZE, z2 + LSIZE).endVertex();
        worldRenderer.pos(x2, y2 + LSIZE, z2 - LSIZE).endVertex();
        worldRenderer.pos(x1, y1 + 0.01F, z1 - 0.01F).endVertex();
        tess.draw();
    }

    private void drawLaserY(float x1, float y1, float z1, float x2, float y2, float z2) {
        final Tessellator tess = Tessellator.getInstance();
        BufferBuilder worldRenderer = tess.getBuffer();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1 - 0.01F, y1, z1 - 0.01F).endVertex();
        worldRenderer.pos(x2 - LSIZE, y2, z2 - LSIZE).endVertex();
        worldRenderer.pos(x2 + LSIZE, y2, z2 - LSIZE).endVertex();
        worldRenderer.pos(x1 + 0.01F, y1, z1 - 0.01F).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1 - 0.01F, y1, z1 + 0.01F).endVertex();
        worldRenderer.pos(x2 - LSIZE, y2, z2 + LSIZE).endVertex();
        worldRenderer.pos(x2 + LSIZE, y2, z2 + LSIZE).endVertex();
        worldRenderer.pos(x1 + 0.01F, y1, z1 + 0.01F).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1 - 0.01F, y1, z1 - 0.01F).endVertex();
        worldRenderer.pos(x2 - LSIZE, y2, z2 - LSIZE).endVertex();
        worldRenderer.pos(x2 - LSIZE, y2, z2 + LSIZE).endVertex();
        worldRenderer.pos(x1 - 0.01F, y1, z1 + 0.01F).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1 + 0.01F, y1, z1 + 0.01F).endVertex();
        worldRenderer.pos(x2 + LSIZE, y2, z2 + LSIZE).endVertex();
        worldRenderer.pos(x2 + LSIZE, y2, z2 - LSIZE).endVertex();
        worldRenderer.pos(x1 + 0.01F, y1, z1 - 0.01F).endVertex();
        tess.draw();
    }

    private void drawLaserZ(float x1, float y1, float z1, float x2, float y2, float z2) {
        final Tessellator tess = Tessellator.getInstance();
        BufferBuilder worldRenderer = tess.getBuffer();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1 - 0.01F, y1 - 0.01F, z1).endVertex();
        worldRenderer.pos(x2 - LSIZE, y2 - LSIZE, z2).endVertex();
        worldRenderer.pos(x2 - LSIZE, y2 + LSIZE, z2).endVertex();
        worldRenderer.pos(x1 - 0.01F, y1 + 0.01F, z1).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1 + 0.01F, y1 - 0.01F, z1).endVertex();
        worldRenderer.pos(x2 + LSIZE, y2 - LSIZE, z2).endVertex();
        worldRenderer.pos(x2 + LSIZE, y2 + LSIZE, z2).endVertex();
        worldRenderer.pos(x1 + 0.01F, y1 + 0.01F, z1).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1 - 0.01F, y1 - 0.01F, z1).endVertex();
        worldRenderer.pos(x2 - LSIZE, y2 - LSIZE, z2).endVertex();
        worldRenderer.pos(x2 + LSIZE, y2 - LSIZE, z2).endVertex();
        worldRenderer.pos(x1 + 0.01F, y1 - 0.01F, z1).endVertex();
        tess.draw();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldRenderer.pos(x1, y1 + 0.01F, z1 + 0.01F).endVertex();
        worldRenderer.pos(x2, y2 + LSIZE, z2 + LSIZE).endVertex();
        worldRenderer.pos(x2, y2 + LSIZE, z2 - LSIZE).endVertex();
        worldRenderer.pos(x1, y1 + 0.01F, z1 - 0.01F).endVertex();
        tess.draw();
    }

    private void renderLaserModel(float retraction) {
        float laserretraction = retraction / 0.8F;
        if (laserretraction > 1F) {
            laserretraction = 1F;
        }
        float guardmovement = (retraction - 0.6F) / 0.4F * 1.875F;
        if (guardmovement < 0F) {
            guardmovement = 0F;
        }
        GlStateManager.pushMatrix();
        float zadjust = laserretraction * 5F;
        float yadjust = zadjust;

        if (yadjust > 0.938F) {
            yadjust = 0.938F;
            zadjust = (zadjust - yadjust) * 2.5F + yadjust;
        }
        GlStateManager.translate(0F, yadjust, zadjust);
        ClientUtil.drawBakedModel(this.modellaser1);
        if (yadjust == 0.938F) {
            // Do not move laser center into body
            GlStateManager.translate(0F, 0F, -zadjust + 0.938F);
        }
        ClientUtil.drawBakedModel(this.modellaser3);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(guardmovement, 0F, 0F);
        ClientUtil.drawBakedModel(this.modellasergl);
        GlStateManager.translate(-2 * guardmovement + 8.75F, 0F, 0F);
        ClientUtil.drawBakedModel(this.modellasergl);
        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityAstroMiner entity) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }

    @Override
    public boolean shouldRender(EntityAstroMiner miner, ICamera camera, double camX, double camY, double camZ) {
        return miner.isInRangeToRender3d(camX, camY, camZ);
    }
}
