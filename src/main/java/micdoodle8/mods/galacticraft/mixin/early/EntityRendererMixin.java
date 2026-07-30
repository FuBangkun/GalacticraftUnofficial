package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.world.IWeatherProvider;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.SkyProviderEarth;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import micdoodle8.mods.galacticraft.planets.moon.dimension.WorldProviderMoon;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Unique private final Random gc$Random = new Random();

    @Final @Shadow private Minecraft mc;
    @Shadow private int rendererUpdateCount;
    @Unique private int gc$RainSoundCounter = 0;

    @Redirect(method = "updateLightmap(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getSunBrightness(F)F"))
    private float gc$updateLightmap(World world, float partialTicks) {
        if (world.provider instanceof WorldProviderMoon) {
            var f1 = world.getCelestialAngle(1.0F);
            var brightness = MathHelper.clamp(MathHelper.cos(f1 * Constants.twoPI) * 2.0F + 0.2F, 0.0F, 1.0F);
            return brightness * 0.8F;
        }
        return world.getSunBrightness(1.0F);
    }

    @Redirect(method = "updateFogColor(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getFogColor(F)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d redirectFogColor(World world, float partialTicks) {
        return GCMixinBridge.getFogColorHook(world);
    }

    @Redirect(method = "updateFogColor(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getSkyColor(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d redirectSkyColor(World world, Entity entityIn, float partialTicks) {
        var player = this.mc.player;
        if (world.provider.getSkyRenderer() instanceof SkyProviderEarth || (player != null && player.posY > Constants.EARTH_CLOUD_HEIGHT && player.getRidingEntity() instanceof EntitySpaceshipBase)) {
            var f1 = world.getCelestialAngle(1.0F);
            var f2 = MathHelper.clamp(MathHelper.cos(f1 * Constants.twoPI) * 2.0F + 0.5F, 0.0F, 1.0F);

            var i = MathHelper.floor(player.posX);
            var j = MathHelper.floor(player.posY);
            var k = MathHelper.floor(player.posZ);
            var pos = new BlockPos(i, j, k);
            var l = ForgeHooksClient.getSkyBlendColour(world, pos);

            var factor = f2 / 255.0F;
            var f4 = (l >> 16 & 255) * factor;
            var f5 = (l >> 8 & 255) * factor;
            var f6 = (l & 255) * factor;

            if (player.posY <= Constants.EARTH_SKYPROVIDER_STARTHEIGHT) {
                var vec = world.getSkyColor(entityIn, 1.0F);
                var blend = (player.posY - Constants.EARTH_CLOUD_HEIGHT) / (Constants.EARTH_SKYPROVIDER_STARTHEIGHT - Constants.EARTH_CLOUD_HEIGHT);
                var ablend = 1.0D - blend;
                return new Vec3d(f4 * blend + vec.x * ablend, f5 * blend + vec.y * ablend, f6 * blend + vec.z * ablend);
            } else {
                var blend = Math.min(1.0D, (player.posY - Constants.EARTH_SKYPROVIDER_STARTHEIGHT) / 300.0D);
                var ablend = 1.0D - blend;
                blend /= 255.0D;
                return new Vec3d(f4 * ablend + blend * 31.0D, f5 * ablend + blend * 8.0D, f6 * ablend + blend * 99.0D);
            }
        }
        return world.getSkyColor(entityIn, 1.0F);
    }

    @Inject(method = "addRainParticles()V", at = @At("HEAD"), cancellable = true)
    private void gc$addRainParticles(CallbackInfo ci) {
        var world = this.mc.world;
        if (world != null && world.provider instanceof IWeatherProvider moddedProvider) {
            var f = world.getRainStrength(1.0F);
            if (!this.mc.gameSettings.fancyGraphics) {
                f /= 2.0F;
            }
            if (f > 0.0F) {
                this.gc$Random.setSeed((long) this.rendererUpdateCount * 312987231L);

                var entity = this.mc.getRenderViewEntity();
                var blockpos = new BlockPos(entity);
                double x, y, z, xx = 0.0D, yy = 0.0D, zz = 0.0D;
                var j = 0;
                var k = (int) (100.0F * f * f);

                if (this.mc.gameSettings.particleSetting == 1) {
                    k >>= 1;
                } else if (this.mc.gameSettings.particleSetting == 2) {
                    k = 0;
                }

                for (var l = 0; l < k; ++l) {
                    var blockpos1 = world.getPrecipitationHeight(blockpos.add(this.gc$Random.nextInt(10) - this.gc$Random.nextInt(10), 0, this.gc$Random.nextInt(10) - this.gc$Random.nextInt(10)));
                    if (blockpos1.getY() <= blockpos.getY() + 10 && blockpos1.getY() >= blockpos.getY() - 10) {
                        var xd = this.gc$Random.nextDouble();
                        var zd = this.gc$Random.nextDouble();
                        var blockpos2 = blockpos1.down();
                        var iblockstate = world.getBlockState(blockpos2);
                        var axisalignedbb = iblockstate.getBoundingBox(world, blockpos2);

                        if (iblockstate.getMaterial() != Material.LAVA && iblockstate.getBlock() != Blocks.MAGMA) {
                            if (iblockstate.getMaterial() != Material.AIR) {
                                ++j;
                                x = blockpos2.getX() + xd;
                                y = blockpos2.getY() + 0.1D + axisalignedbb.maxY;
                                z = blockpos2.getZ() + zd;
                                if (this.gc$Random.nextInt(j) == 0) {
                                    xx = x;
                                    yy = y - 1.0D;
                                    zz = z;
                                }
                                this.mc.effectRenderer.addEffect(moddedProvider.getParticle(world, x, y, z));
                            }
                        } else {
                            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, blockpos1.getX() + xd, blockpos1.getY() + 0.1D - axisalignedbb.minY, blockpos1.getZ() + zd, 0.0D, 0.0D, 0.0D);
                        }
                    }
                }

                if (moddedProvider.getSoundInterval(f) > 0) {
                    if (j > 0 && this.gc$Random.nextInt(moddedProvider.getSoundInterval(f)) < this.gc$RainSoundCounter++) {
                        this.gc$RainSoundCounter = 0;
                        moddedProvider.weatherSounds(j, this.mc, world, blockpos, xx, yy, zz, this.gc$Random);
                    }
                } else if (j > 0 && 0 < this.gc$RainSoundCounter++) {
                    this.gc$RainSoundCounter = 0;
                    moddedProvider.weatherSounds(j, this.mc, world, blockpos, xx, yy, zz, this.gc$Random);
                }
            }
            ci.cancel();
        }
    }

    @ModifyVariable(method = "orientCamera(F)V", at = @At(value = "STORE", ordinal = 0), name = "d3")
    private double modifyCameraZoom(double d3) {
        if (ConfigManagerCore.client.disableVehicleCameraChanges) {
            return d3;
        }
        var player = this.mc.player;
        if (player != null && player.getRidingEntity() instanceof ICameraZoomEntity cameraEntity) {
            return cameraEntity.getCameraZoom();
        }
        return d3;
    }

    @Inject(method = "orientCamera(F)V", at = @At("TAIL"))
    private void injectOrientCamera(float partialTicks, CallbackInfo ci) {
        var player = this.mc.player;
        if (player == null) {
            return;
        }

        var stats = GCPlayerStatsClient.get(player);
        var viewEntity = this.mc.getRenderViewEntity();

        if (player.getRidingEntity() instanceof ICameraZoomEntity zoomEntity && this.mc.gameSettings.thirdPersonView == 0) {
            var entity = player.getRidingEntity();
            var offset = zoomEntity.getRotateOffset();
            if (offset > -10.0F) {
                offset += ClientProxyCore.PLAYER_Y_OFFSET;
                GlStateManager.translate(0, -offset, 0);
                var anglePitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
                var angleYaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
                GlStateManager.rotate(-anglePitch, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(angleYaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.translate(0, offset, 0);
            }
        }

        if (viewEntity instanceof EntityLivingBase livingView && viewEntity.world.provider instanceof IZeroGDimension && !livingView.isPlayerSleeping()) {
            var pitch = viewEntity.prevRotationPitch + (viewEntity.rotationPitch - viewEntity.prevRotationPitch) * partialTicks;
            var yaw = viewEntity.prevRotationYaw + (viewEntity.rotationYaw - viewEntity.prevRotationYaw) * partialTicks + 180.0F;
            var eyeHeightChange = viewEntity.width / 2.0F;

            GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-pitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(0.0F, 0.0F, 0.1F);

            var gDir = stats.getGdir();
            GlStateManager.rotate(180.0F * gDir.getThetaX(), 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(180.0F * gDir.getThetaZ(), 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(pitch * gDir.getPitchGravityX(), 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(pitch * gDir.getPitchGravityY(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(yaw * gDir.getYawGravityX(), 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(yaw * gDir.getYawGravityY(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(yaw * gDir.getYawGravityZ(), 0.0F, 0.0F, 1.0F);

            GlStateManager.translate(eyeHeightChange * gDir.getEyeVecX(), eyeHeightChange * gDir.getEyeVecY(), eyeHeightChange * gDir.getEyeVecZ());

            if (stats.getGravityTurnRate() < 1.0F) {
                var turnRate = stats.getGravityTurnRatePrev() + (stats.getGravityTurnRate() - stats.getGravityTurnRatePrev()) * partialTicks;
                GlStateManager.rotate(90.0F * turnRate, stats.getGravityTurnVecX(), stats.getGravityTurnVecY(), stats.getGravityTurnVecZ());
            }
        }
    }
}