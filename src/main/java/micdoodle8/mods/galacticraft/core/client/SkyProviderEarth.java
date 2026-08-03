/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;
import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import micdoodle8.mods.galacticraft.mixin.early.EntityRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

import java.util.Random;

public class SkyProviderEarth extends IRenderHandler {
    private static final ResourceLocation MOON_TEXTURE = new ResourceLocation("textures/environment/moon_phases.png");
    private static final ResourceLocation SUN_TEXTURE = new ResourceLocation("textures/environment/sun.png");

    private static final boolean OPTIFINE_PRESENT;

    static {
        boolean optifine;
        try {
            optifine = Launch.classLoader.getClassBytes("CustomColors") != null;
        } catch (Exception _) {
            optifine = false;
        }
        OPTIFINE_PRESENT = optifine;
    }

    private final ResourceLocation planetToRender = new ResourceLocation(Reference.MOD_ID, "textures/gui/celestialbodies/earth.png");
    private final Minecraft minecraft = FMLClientHandler.instance().getClient();
    private final int starGLCallList = GLAllocation.generateDisplayLists(7);
    private final int glSkyList;
    private final int glSkyList2;

    public SkyProviderEarth() {
        GL11.glPushMatrix();
        var tessellator = Tessellator.getInstance();
        var worldrenderer = tessellator.getBuffer();
        var rand = new Random(10842L);

        for (int listOffset = 0; listOffset < 5; listOffset++) {
            GL11.glNewList(this.starGLCallList + listOffset, GL11.GL_COMPILE);
            this.renderStars(worldrenderer, rand);
            tessellator.draw();
            GL11.glEndList();
        }
        GL11.glPopMatrix();

        this.glSkyList = this.starGLCallList + 5;
        GL11.glNewList(this.glSkyList, GL11.GL_COMPILE);
        final byte step = 5;
        final int range = 256 / step + 2;
        float height = 16.0F;

        for (int j = -step * range; j <= step * range; j += step) {
            for (int l = -step * range; l <= step * range; l += step) {
                worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
                worldrenderer.pos(j, height, l).endVertex();
                worldrenderer.pos(j + step, height, l).endVertex();
                worldrenderer.pos(j + step, height, l + step).endVertex();
                worldrenderer.pos(j, height, l + step).endVertex();
                tessellator.draw();
            }
        }
        GL11.glEndList();

        this.glSkyList2 = this.starGLCallList + 6;
        GL11.glNewList(this.glSkyList2, GL11.GL_COMPILE);
        height = -16.0F;
        worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);

        for (int k = -step * range; k <= step * range; k += step) {
            for (int i1 = -step * range; i1 <= step * range; i1 += step) {
                worldrenderer.pos(k + step, height, i1).endVertex();
                worldrenderer.pos(k, height, i1).endVertex();
                worldrenderer.pos(k, height, i1 + step).endVertex();
                worldrenderer.pos(k + step, height, i1 + step).endVertex();
            }
        }

        tessellator.draw();
        GL11.glEndList();
    }

    @Override
    public void render(float partialTicks, WorldClient world, Minecraft mc) {
        if (!ClientProxyCore.earthTextureRequestSent) {
            Galacticraft.packetPipeline.sendToServer(new PacketSimple(
                    PacketSimple.EnumSimplePacket.S_REQUEST_OVERWORLD_IMAGE,
                    GCDimensionUtil.getDimensionID(mc.world),
                    new Object[]{}
            ));
            ClientProxyCore.earthTextureRequestSent = true;
        }

        double zoom = 0.0;
        double yaw = 0.0;
        double pitch = 0.0;

        if (!OPTIFINE_PRESENT) {
            try {
                var accessor = (EntityRendererAccessor) mc.entityRenderer;

                zoom = accessor.getCameraZoom();
                yaw = accessor.getCameraYaw();
                pitch = accessor.getCameraPitch();

                GL11.glMatrixMode(GL11.GL_PROJECTION);
                GL11.glLoadIdentity();

                if (zoom != 1.0D) {
                    GL11.glTranslatef((float) yaw, (float) (-pitch), 0.0F);
                    GL11.glScaled(zoom, zoom, 1.0D);
                }

                Project.gluPerspective(mc.gameSettings.fovSetting, (float) mc.displayWidth / (float) mc.displayHeight, 0.05F, 1400.0F);
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glLoadIdentity();

                accessor.invokeOrientCamera(partialTicks);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        float theta = MathHelper.sqrt(((float) (mc.player.posY) - Constants.EARTH_SKYPROVIDER_STARTHEIGHT) / 1000.0F);

        final float skyColorAlpha = Math.clamp(1.0F - theta * 4.0F, 0.0F, 1.0F);

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GlStateManager.disableRescaleNormal();

        Vec3d rawSkyColor = this.minecraft.world.getSkyColor(this.minecraft.getRenderViewEntity(), partialTicks);
        float red = (float) rawSkyColor.x * skyColorAlpha;
        float green = (float) rawSkyColor.y * skyColorAlpha;
        float blue = (float) rawSkyColor.z * skyColorAlpha;

        if (this.minecraft.gameSettings.anaglyph) {
            float redAnaglyph = (red * 30.0F + green * 59.0F + blue * 11.0F) / 100.0F;
            float greenAnaglyph = (red * 30.0F + green * 70.0F) / 100.0F;
            float blueAnaglyph = (red * 30.0F + blue * 70.0F) / 100.0F;
            red = redAnaglyph;
            green = greenAnaglyph;
            blue = blueAnaglyph;
        }

        GL11.glColor3f(red, green, blue);
        var tessellator = Tessellator.getInstance();
        var worldRenderer = tessellator.getBuffer();

        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_FOG);
        GL11.glColor3f(red, green, blue);

        if (mc.player.posY < 214) {
            GL11.glCallList(this.glSkyList);
        }

        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderHelper.disableStandardItemLighting();

        float[] sunriseSunsetColors = this.minecraft.world.provider.calcSunriseSunsetColors(
                this.minecraft.world.getCelestialAngle(partialTicks), partialTicks
        );

        if (sunriseSunsetColors != null) {
            float sunsetModInv = Math.clamp(1.0F - theta * 50.0F, 0.0F, 1.0F);

            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glShadeModel(GL11.GL_SMOOTH);
            GL11.glPushMatrix();
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(MathHelper.sin(this.minecraft.world.getCelestialAngleRadians(partialTicks)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);

            float rSunset = sunriseSunsetColors[0] * sunsetModInv;
            float gSunset = sunriseSunsetColors[1] * sunsetModInv;
            float bSunset = sunriseSunsetColors[2] * sunsetModInv;

            if (this.minecraft.gameSettings.anaglyph) {
                float rAnaglyph = (rSunset * 30.0F + gSunset * 59.0F + bSunset * 11.0F) / 100.0F;
                float gAnaglyph = (rSunset * 30.0F + gSunset * 70.0F) / 100.0F;
                float bAnaglyph = (rSunset * 30.0F + bSunset * 70.0F) / 100.0F;
                rSunset = rAnaglyph;
                gSunset = gAnaglyph;
                bSunset = bAnaglyph;
            }

            worldRenderer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
            worldRenderer.pos(0.0D, 100.0D, 0.0D)
                    .color(rSunset * sunsetModInv, gSunset * sunsetModInv, bSunset * sunsetModInv, sunriseSunsetColors[3])
                    .endVertex();

            final int phiSteps = 16;
            for (int stepIdx = 0; stepIdx <= phiSteps; ++stepIdx) {
                float angle = stepIdx * Constants.twoPI / phiSteps;
                float xOffset = MathHelper.sin(angle);
                float yOffset = MathHelper.cos(angle);
                worldRenderer.pos(xOffset * 120.0F, yOffset * 120.0F, -yOffset * 40.0F * sunriseSunsetColors[3])
                        .color(sunriseSunsetColors[0] * sunsetModInv, sunriseSunsetColors[1] * sunsetModInv, sunriseSunsetColors[2] * sunsetModInv, 0.0F)
                        .endVertex();
            }

            tessellator.draw();
            GL11.glPopMatrix();
            GL11.glShadeModel(GL11.GL_FLAT);
        }

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        GL11.glPushMatrix();
        float rainFactor = 1.0F - this.minecraft.world.getRainStrength(partialTicks);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, rainFactor);
        GL11.glTranslatef(0.0F, 0.0F, 0.0F);
        GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(this.minecraft.world.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);

        double playerPosY = this.minecraft.player.posY;

        // Stars
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        Vec3d fogColor = GCMixinBridge.getFogColorHook(this.minecraft.world);
        float threshold = Math.max(0.1F, (float) fogColor.length() - 0.1F);
        float starBrightness = Math.min(0.9F, MathHelper.sqrt(((float) playerPosY - Constants.EARTH_SKYPROVIDER_STARTHEIGHT) / 1000.0F) * 3);

        if (starBrightness > threshold) {
            GL11.glColor4f(starBrightness, starBrightness, starBrightness, 1.0F);
            GL11.glCallList(this.starGLCallList);
        }

        for (int listIdx = 2; listIdx <= 4; listIdx++) {
            GL11.glCallList(this.starGLCallList + listIdx);
        }

        // Sun
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        float sunRadius = 30.0F;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.renderEngine.bindTexture(SUN_TEXTURE);
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(-sunRadius, 100.0D, -sunRadius).tex(0.0D, 0.0D).endVertex();
        worldRenderer.pos(sunRadius, 100.0D, -sunRadius).tex(1.0D, 0.0D).endVertex();
        worldRenderer.pos(sunRadius, 100.0D, sunRadius).tex(1.0D, 1.0D).endVertex();
        worldRenderer.pos(-sunRadius, 100.0D, sunRadius).tex(0.0D, 1.0D).endVertex();
        tessellator.draw();

        // Moon
        float moonRadius = 40.0F;
        this.minecraft.renderEngine.bindTexture(MOON_TEXTURE);
        float moonPhase = this.minecraft.world.getMoonPhase();
        int moonPhaseCol = (int) (moonPhase % 4);
        int moonPhaseRow = (int) (moonPhase / 4 % 2);
        float u1 = moonPhaseCol / 4.0F;
        float v1 = moonPhaseRow / 2.0F;
        float u2 = (moonPhaseCol + 1) / 4.0F;
        float v2 = (moonPhaseRow + 1) / 2.0F;

        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        worldRenderer.pos(-moonRadius, -100.0D, moonRadius).tex(u2, v2).endVertex();
        worldRenderer.pos(moonRadius, -100.0D, moonRadius).tex(u1, v2).endVertex();
        worldRenderer.pos(moonRadius, -100.0D, -moonRadius).tex(u1, v1).endVertex();
        worldRenderer.pos(-moonRadius, -100.0D, -moonRadius).tex(u2, v1).endVertex();
        tessellator.draw();

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_FOG);
        GL11.glPopMatrix();

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor3f(0.0F, 0.0F, 0.0F);

        double heightAboveGround = playerPosY - 64;

        if (heightAboveGround > this.minecraft.gameSettings.renderDistanceChunks * 16) {
            theta *= 400.0F;
            float earthAlpha = Math.clamp(theta / 100.0F - 0.2F, 0.0F, 0.5F);

            GL11.glPushMatrix();
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_FOG);

            float earthScale = Math.max(850.0F * (0.25F - theta / 10000.0F), 0.2F);
            GL11.glScalef(earthScale, 1.0F, earthScale);
            GL11.glTranslatef(0.0F, -(float) mc.player.posY, 0.0F);

            this.minecraft.renderEngine.bindTexture(this.planetToRender);

            float quadSize = 1.0F;
            GL11.glColor4f(earthAlpha, earthAlpha, earthAlpha, 1.0F);
            worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);

            double zoomMin = 0.0D;
            double zoomMax = 1.0D - zoomMin;
            worldRenderer.pos(-quadSize, 0, quadSize).tex(zoomMin, zoomMax).endVertex();
            worldRenderer.pos(quadSize, 0, quadSize).tex(zoomMax, zoomMax).endVertex();
            worldRenderer.pos(quadSize, 0, -quadSize).tex(zoomMax, zoomMin).endVertex();
            worldRenderer.pos(-quadSize, 0, -quadSize).tex(zoomMin, zoomMin).endVertex();
            tessellator.draw();

            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glPopMatrix();
        }

        GL11.glColor3f(0.0F, 0.0F, 0.0F);
        GlStateManager.enableRescaleNormal();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(true);

        if (!OPTIFINE_PRESENT) {
            try {
                if (mc.entityRenderer instanceof EntityRendererAccessor accessor) {
                    GL11.glMatrixMode(GL11.GL_PROJECTION);
                    GL11.glLoadIdentity();

                    if (zoom != 1.0D) {
                        GL11.glTranslatef((float) yaw, (float) (-pitch), 0.0F);
                        GL11.glScaled(zoom, zoom, 1.0D);
                    }

                    Project.gluPerspective(
                            mc.gameSettings.fovSetting,
                            (float) mc.displayWidth / (float) mc.displayHeight,
                            0.05F,
                            this.minecraft.gameSettings.renderDistanceChunks * 16 * 2.0F
                    );
                    GL11.glMatrixMode(GL11.GL_MODELVIEW);
                    GL11.glLoadIdentity();

                    accessor.invokeOrientCamera(partialTicks);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private void renderStars(BufferBuilder worldRenderer, Random rand) {
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);

        boolean moreStars = ConfigManagerCore.client.moreStars;
        int starCount = moreStars ? 4000 : 1200;

        for (int i = 0; i < starCount; ++i) {
            double x = rand.nextFloat() * 2.0F - 1.0F;
            double y = rand.nextFloat() * 2.0F - 1.0F;
            double z = rand.nextFloat() * 2.0F - 1.0F;
            double size = 0.15F + rand.nextFloat() * 0.1F;
            double r = x * x + y * y + z * z;

            if (r < 1.0D && r > 0.01D) {
                r = 1.0D / Math.sqrt(r);
                x *= r;
                y *= r;
                z *= r;

                double starDistance = moreStars ? rand.nextDouble() * 100.0D + 150.0D : 100.0D;
                double xx = x * starDistance;
                double zz = z * starDistance;

                if (Math.abs(xx) < 29.0D && Math.abs(zz) < 29.0D) {
                    continue;
                }

                double yy = y * starDistance;
                double theta = Math.atan2(x, z);
                double sinth = Math.sin(theta);
                double costh = Math.cos(theta);
                double phi = Math.atan2(Math.sqrt(x * x + z * z), y);
                double sinphi = Math.sin(phi);
                double cosphi = Math.cos(phi);
                double rho = rand.nextDouble() * Math.PI * 2.0D;
                double sinrho = Math.sin(rho);
                double cosrho = Math.cos(rho);

                for (int j = 0; j < 4; ++j) {
                    double a = 0.0D;
                    double b = ((j & 2) - 1) * size;
                    double c = ((j + 1 & 2) - 1) * size;
                    double d = b * cosrho - c * sinrho;
                    double e = c * cosrho + b * sinrho;
                    double dy = d * sinphi + a * cosphi;
                    double ff = a * sinphi - d * cosphi;
                    double dx = ff * sinth - e * costh;
                    double dz = e * sinth + ff * costh;
                    worldRenderer.pos(xx + dx, yy + dy, zz + dz).endVertex();
                }
            }
        }
    }
}