package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.IWeatherProvider;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.SkyProviderOverworld;
import micdoodle8.mods.galacticraft.core.dimension.WorldProviderMoon;
import micdoodle8.mods.galacticraft.core.entities.player.EnumGravity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.mixin.GCMixinBridge;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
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
	@Unique
	private final Random gc$Random = new Random();
	@Final
	@Shadow
	private Minecraft mc;
	@Shadow
	private int rendererUpdateCount;
	@Shadow
	@Final
	private int[] lightmapColors;
	@Unique
	private int gc$RainSoundCounter = 0;

	@Redirect(method = "updateLightmap(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getSunBrightness(F)F"))
	private float redirectSunBrightness(World world, float partialTicks) {
		if (world.provider instanceof WorldProviderMoon) {
			float f1 = world.getCelestialAngle(1.0F);
			float f2 = 1.0F - (MathHelper.cos(f1 * Constants.twoPI) * 2.0F + 0.2F);
			f2 = MathHelper.clamp(f2, 0.0F, 1.0F);
			f2 = 1.0F - f2;
			return f2 * 0.8F;
		}
		return world.getSunBrightness(1.0F);
	}

	@Inject(method = "updateLightmap(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;updateDynamicTexture()V"))
	private void injectLightmapColors(float partialTicks, CallbackInfo ci) {
		World world = this.mc.world;
		if (world != null) {
			Vector3 worldColor = WorldUtil.getWorldColor(world);
			float rScale = (float) worldColor.x;
			float gScale = (float) worldColor.y;
			float bScale = (float) worldColor.z;

			if (rScale != 1.0F || gScale != 1.0F || bScale != 1.0F) {
				for (int i = 0; i < 256; i++) {
					int c = this.lightmapColors[i];
					int a = c & 0xFF000000;

					int r = (int) (((c >> 16) & 0xFF) * rScale);
					int g = (int) (((c >> 8) & 0xFF) * gScale);
					int b = (int) ((c & 0xFF) * bScale);

					r = MathHelper.clamp(r, 0, 255);
					g = MathHelper.clamp(g, 0, 255);
					b = MathHelper.clamp(b, 0, 255);

					this.lightmapColors[i] = a | (r << 16) | (g << 8) | b;
				}
			}
		}
	}

	@Redirect(method = "updateFogColor(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getFogColor(F)Lnet/minecraft/util/math/Vec3d;"))
	private Vec3d redirectFogColor(World world, float partialTicks) {
		return GCMixinBridge.getFogColorHook(world);
	}

	@Redirect(method = "updateFogColor(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getSkyColor(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/util/math/Vec3d;"))
	private Vec3d redirectSkyColor(World world, Entity renderViewEntity, float partialTicks) {
		EntityPlayerSP player = this.mc.player;
		if (world.provider.getSkyRenderer() instanceof SkyProviderOverworld || (player != null && player.posY > Constants.OVERWORLD_CLOUD_HEIGHT && player.getRidingEntity() instanceof EntitySpaceshipBase)) {
			float f1 = world.getCelestialAngle(1.0F);
			float f2 = MathHelper.cos(f1 * Constants.twoPI) * 2.0F + 0.5F;
			f2 = MathHelper.clamp(f2, 0.0F, 1.0F);

			int i = MathHelper.floor(player.posX);
			int j = MathHelper.floor(player.posY);
			int k = MathHelper.floor(player.posZ);
			BlockPos pos = new BlockPos(i, j, k);
			int l = ForgeHooksClient.getSkyBlendColour(world, pos);

			float f4 = (l >> 16 & 255) / 255.0F * f2;
			float f5 = (l >> 8 & 255) / 255.0F * f2;
			float f6 = (l & 255) / 255.0F * f2;

			if (player.posY <= Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT) {
				Vec3d vec = world.getSkyColor(renderViewEntity, 1.0F);
				double blend = (player.posY - Constants.OVERWORLD_CLOUD_HEIGHT) / (Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT - Constants.OVERWORLD_CLOUD_HEIGHT);
				double ablend = 1.0D - blend;
				return new Vec3d(f4 * blend + vec.x * ablend, f5 * blend + vec.y * ablend, f6 * blend + vec.z * ablend);
			} else {
				double blend = Math.min(1.0D, (player.posY - Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT) / 300.0D);
				double ablend = 1.0D - blend;
				blend /= 255.0D;
				return new Vec3d(f4 * ablend + blend * 31.0D, f5 * ablend + blend * 8.0D, f6 * ablend + blend * 99.0D);
			}
		}
		return world.getSkyColor(renderViewEntity, 1.0F);
	}

	@Inject(method = "addRainParticles()V", at = @At("HEAD"), cancellable = true)
	private void injectAddRainParticles(CallbackInfo ci) {
		WorldClient world = this.mc.world;
		if (world != null && world.provider instanceof IWeatherProvider) {
			float f = world.getRainStrength(1.0F);
			if (!this.mc.gameSettings.fancyGraphics) {
				f /= 2.0F;
			}
			if (f > 0.0F) {
				IWeatherProvider moddedProvider = (IWeatherProvider) world.provider;
				this.gc$Random.setSeed((long) this.rendererUpdateCount * 312987231L);

				Entity entity = this.mc.getRenderViewEntity();
				BlockPos blockpos = new BlockPos(entity);
				double x, y, z, xx = 0.0D, yy = 0.0D, zz = 0.0D;
				int j = 0;
				int k = (int) (100.0F * f * f);

				if (this.mc.gameSettings.particleSetting == 1) {
					k >>= 1;
				} else if (this.mc.gameSettings.particleSetting == 2) {
					k = 0;
				}

				for (int l = 0; l < k; ++l) {
					BlockPos blockpos1 = world.getPrecipitationHeight(blockpos.add(this.gc$Random.nextInt(10) - this.gc$Random.nextInt(10), 0, this.gc$Random.nextInt(10) - this.gc$Random.nextInt(10)));
					if (blockpos1.getY() <= blockpos.getY() + 10 && blockpos1.getY() >= blockpos.getY() - 10) {
						double xd = this.gc$Random.nextDouble();
						double zd = this.gc$Random.nextDouble();
						BlockPos blockpos2 = blockpos1.down();
						IBlockState iblockstate = world.getBlockState(blockpos2);
						AxisAlignedBB axisalignedbb = iblockstate.getBoundingBox(world, blockpos2);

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

	@ModifyVariable(method = "orientCamera(F)V", ordinal = 3, at = @At(value = "STORE", ordinal = 0))
	private double modifyCameraZoom(double originalD3) {
		if (ConfigManagerCore.client.disableVehicleCameraChanges) {
			return originalD3;
		}
		EntityPlayer player = this.mc.player;
		if (player != null && player.getRidingEntity() instanceof ICameraZoomEntity) {
			return ((ICameraZoomEntity) player.getRidingEntity()).getCameraZoom();
		}
		return originalD3;
	}

	@Inject(method = "orientCamera(F)V", at = @At("TAIL"))
	private void injectOrientCamera(float partialTicks, CallbackInfo ci) {
		EntityPlayerSP player = this.mc.player;
		if (player == null) {
			return;
		}

		GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
		Entity viewEntity = this.mc.getRenderViewEntity();

		if (player.getRidingEntity() instanceof ICameraZoomEntity && this.mc.gameSettings.thirdPersonView == 0) {
			Entity entity = player.getRidingEntity();
			float offset = ((ICameraZoomEntity) entity).getRotateOffset();
			if (offset > -10F) {
				offset += ClientProxyCore.PLAYER_Y_OFFSET;
				GlStateManager.translate(0, -offset, 0);
				float anglePitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
				float angleYaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
				GlStateManager.rotate(-anglePitch, 0.0F, 0.0F, 1.0F);
				GlStateManager.rotate(angleYaw, 0.0F, 1.0F, 0.0F);
				GlStateManager.translate(0, offset, 0);
			}
		}

		if (viewEntity instanceof EntityLivingBase && viewEntity.world.provider instanceof IZeroGDimension && !((EntityLivingBase) viewEntity).isPlayerSleeping()) {
			float pitch = viewEntity.prevRotationPitch + (viewEntity.rotationPitch - viewEntity.prevRotationPitch) * partialTicks;
			float yaw = viewEntity.prevRotationYaw + (viewEntity.rotationYaw - viewEntity.prevRotationYaw) * partialTicks + 180.0F;
			float eyeHeightChange = viewEntity.width / 2.0F;

			GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);
			GlStateManager.rotate(-pitch, 1.0F, 0.0F, 0.0F);
			GlStateManager.translate(0.0F, 0.0F, 0.1F);

			EnumGravity gDir = stats.getGdir();
			GlStateManager.rotate(180.0F * gDir.getThetaX(), 1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(180.0F * gDir.getThetaZ(), 0.0F, 0.0F, 1.0F);
			GlStateManager.rotate(pitch * gDir.getPitchGravityX(), 1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(pitch * gDir.getPitchGravityY(), 0.0F, 1.0F, 0.0F);
			GlStateManager.rotate(yaw * gDir.getYawGravityX(), 1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(yaw * gDir.getYawGravityY(), 0.0F, 1.0F, 0.0F);
			GlStateManager.rotate(yaw * gDir.getYawGravityZ(), 0.0F, 0.0F, 1.0F);

			GlStateManager.translate(eyeHeightChange * gDir.getEyeVecX(), eyeHeightChange * gDir.getEyeVecY(), eyeHeightChange * gDir.getEyeVecZ());

			if (stats.getGravityTurnRate() < 1.0F) {
				GlStateManager.rotate(90.0F * (stats.getGravityTurnRatePrev() + (stats.getGravityTurnRate() - stats.getGravityTurnRatePrev()) * partialTicks), stats.getGravityTurnVecX(), stats.getGravityTurnVecY(), stats.getGravityTurnVecZ());
			}
		}
	}
}