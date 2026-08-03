package micdoodle8.mods.galacticraft.mixin.early;

import com.mojang.authlib.GameProfile;
import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.event.ZeroGravityEvent;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.EventHandlerClient;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.MovementInput;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@SuppressWarnings("DataFlowIssue")
@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMixin extends AbstractClientPlayer {
    @Shadow public int sprintingTicksLeft;
    @Shadow public float prevTimeInPortal;
    @Shadow public float timeInPortal;
    @Shadow public MovementInput movementInput;
    @Shadow protected int sprintToggleTimer;
    @Shadow protected Minecraft mc;

    @Unique private boolean gc$lastIsFlying;
    @Unique private boolean gc$sneakLast;
    @Unique private int gc$lastLandingTicks;

    public EntityPlayerSPMixin(World worldIn, GameProfile playerProfile) {
        super(worldIn, playerProfile);
    }

    @Shadow
    protected abstract boolean isCurrentViewEntity();

    @Unique
    private EntityPlayerSP gc$this() {
        return (EntityPlayerSP) (Object) this;
    }

    @Override
    public void wakeUpPlayer(boolean immediately, boolean updateWorldFlag, boolean setSpawn) {
        if (!ClientProxyCore.playerClientHandler.wakeUpPlayer(gc$this(), immediately, updateWorldFlag, setSpawn)) {
            super.wakeUpPlayer(immediately, updateWorldFlag, setSpawn);
        }
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return ClientProxyCore.playerClientHandler.isEntityInsideOpaqueBlock(gc$this(), super.isEntityInsideOpaqueBlock());
    }

    @Inject(method = "onLivingUpdate", at = @At("HEAD"), cancellable = true)
    private void gc$onLivingUpdate(CallbackInfo ci) {
        if (this.getRidingEntity() instanceof EntitySpaceshipBase) {
            ((EntityPlayerAccessor) this).setFlyToggleTimer(0);
        }

        ClientProxyCore.playerClientHandler.onLivingUpdatePre(gc$this());

        try {
            if (this.world.provider instanceof IZeroGDimension) {
                this.gc$tickZeroGravityMovement();
                ClientProxyCore.playerClientHandler.onLivingUpdatePost(gc$this());
                ci.cancel();
            }
        } catch (RuntimeException e) {
            Galacticraft.LOGGER.error("A mod has crashed while Minecraft was doing a normal player tick update...", e);
            throw e;
        }
    }

    @Inject(method = "onLivingUpdate", at = @At("RETURN"))
    private void gc$onLivingUpdatePost(CallbackInfo ci) {
        if (this.capabilities.isFlying && this.getRidingEntity() instanceof EntitySpaceshipBase) {
            this.capabilities.isFlying = false;
            this.sendPlayerAbilities();
        }

        if (!(this.world.provider instanceof IZeroGDimension)) {
            ClientProxyCore.playerClientHandler.onLivingUpdatePost(gc$this());
        }
    }

    @Unique
    private void gc$tickZeroGravityMovement() {
        if (this.sprintingTicksLeft > 0) {
            --this.sprintingTicksLeft;
            if (this.sprintingTicksLeft == 0) {
                this.setSprinting(false);
            }
        }

        if (this.sprintToggleTimer > 0) {
            --this.sprintToggleTimer;
        }

        this.prevTimeInPortal = this.timeInPortal;

        if (this.inPortal) {
            if (this.mc.currentScreen != null && !this.mc.currentScreen.doesGuiPauseGame()) {
                this.mc.displayGuiScreen(null);
            }

            if (this.timeInPortal == 0.0F) {
                this.mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.BLOCK_PORTAL_TRIGGER, this.rand.nextFloat() * 0.4F + 0.8F));
            }

            this.timeInPortal = Math.min(1.0F, this.timeInPortal + 0.0125F);
            this.inPortal = false;
        } else if (this.isPotionActive(MobEffects.NAUSEA) && this.getActivePotionEffect(MobEffects.NAUSEA).getDuration() > 60) {
            this.timeInPortal = Math.min(1.0F, this.timeInPortal + 0.006666667F);
        } else {
            if (this.timeInPortal > 0.0F) {
                this.timeInPortal = Math.max(0.0F, this.timeInPortal - 0.05F);
            }
        }

        if (this.timeUntilPortal > 0) {
            --this.timeUntilPortal;
        }

        var flag1 = this.movementInput.sneak;
        var sprintlevel = 0.8F;
        var flag2 = this.movementInput.moveForward >= sprintlevel;
        this.movementInput.updatePlayerMoveState();

        if (this.isHandActive() && !this.isRiding()) {
            this.movementInput.moveStrafe *= 0.2F;
            this.movementInput.moveForward *= 0.2F;
            this.sprintToggleTimer = 0;
        }

        var stats = GCPlayerStatsClient.get(gc$this());
        if (stats.getLandingTicks() > 0) {
            this.movementInput.moveStrafe *= 0.5F;
            this.movementInput.moveForward *= 0.5F;
        }

        this.pushOutOfBlocks(this.posX - this.width * 0.35D, this.getEntityBoundingBox().minY + 0.5D, this.posZ + this.width * 0.35D);
        this.pushOutOfBlocks(this.posX - this.width * 0.35D, this.getEntityBoundingBox().minY + 0.5D, this.posZ - this.width * 0.35D);
        this.pushOutOfBlocks(this.posX + this.width * 0.35D, this.getEntityBoundingBox().minY + 0.5D, this.posZ - this.width * 0.35D);
        this.pushOutOfBlocks(this.posX + this.width * 0.35D, this.getEntityBoundingBox().minY + 0.5D, this.posZ + this.width * 0.35D);
        var flag4 = this.getFoodStats().getFoodLevel() > 6.0F || this.capabilities.allowFlying;

        if (this.onGround && !flag1 && !flag2 && this.movementInput.moveForward >= 0.8F && !this.isSprinting() && flag4 && !this.isHandActive() && !this.isPotionActive(MobEffects.BLINDNESS)) {
            if (this.sprintToggleTimer <= 0 && !this.mc.gameSettings.keyBindSprint.isKeyDown()) {
                this.sprintToggleTimer = 7;
            } else {
                this.setSprinting(true);
            }
        }

        if (!this.isSprinting() && this.movementInput.moveForward >= sprintlevel && flag4 && !this.isHandActive() && !this.isPotionActive(MobEffects.BLINDNESS) && this.mc.gameSettings.keyBindSprint.isKeyDown()) {
            this.setSprinting(true);
        }

        if (this.isSprinting() && (this.movementInput.moveForward < sprintlevel || this.collidedHorizontally || !flag4)) {
            this.setSprinting(false);
        }

        if (this.capabilities.isFlying && this.isCurrentViewEntity()) {
            if (this.movementInput.sneak) {
                this.motionY -= this.capabilities.getFlySpeed() * 3.0F;
            }

            if (this.movementInput.jump) {
                this.motionY += this.capabilities.getFlySpeed() * 3.0F;
            }
        }

        if (this.world.getDifficulty() == EnumDifficulty.PEACEFUL && this.world.getGameRules().getBoolean("naturalRegeneration")) {
            if (this.getHealth() < this.getMaxHealth() && this.ticksExisted % 20 == 0) {
                this.heal(1.0F);
            }

            if (this.foodStats.needFood() && this.ticksExisted % 10 == 0) {
                this.foodStats.setFoodLevel(this.foodStats.getFoodLevel() + 1);
            }
        }

        this.inventory.decrementAnimations();
        this.prevCameraYaw = this.cameraYaw;

        if (this.newPosRotationIncrements > 0) {
            var d0 = this.posX + (this.interpTargetX - this.posX) / this.newPosRotationIncrements;
            var d1 = this.posY + (this.interpTargetY - this.posY) / this.newPosRotationIncrements;
            var d2 = this.posZ + (this.interpTargetZ - this.posZ) / this.newPosRotationIncrements;
            var d3 = MathHelper.wrapDegrees(this.interpTargetYaw - this.rotationYaw);
            this.rotationYaw = (float) (this.rotationYaw + d3 / this.newPosRotationIncrements);
            this.rotationPitch = (float) (this.rotationPitch + (this.interpTargetPitch - this.rotationPitch) / this.newPosRotationIncrements);
            --this.newPosRotationIncrements;
            this.setPosition(d0, d1, d2);
            this.setRotation(this.rotationYaw, this.rotationPitch);
        } else if (!this.isServerWorld()) {
            this.motionX *= 0.98D;
            this.motionY *= 0.98D;
            this.motionZ *= 0.98D;
        }

        if (Math.abs(this.motionX) < 0.005D) {
            this.motionX = 0.0D;
        }

        if (Math.abs(this.motionY) < 0.005D) {
            this.motionY = 0.0D;
        }

        if (Math.abs(this.motionZ) < 0.005D) {
            this.motionZ = 0.0D;
        }

        this.world.profiler.startSection("ai");

        if (this.isMovementBlocked()) {
            this.isJumping = false;
            this.moveStrafing = 0.0F;
            this.moveForward = 0.0F;
            this.randomYawVelocity = 0.0F;
        } else {
            this.updateEntityActionState();
        }

        this.world.profiler.endSection();
        this.world.profiler.startSection("travel");
        this.moveStrafing *= 0.98F;
        this.moveForward *= 0.98F;
        this.randomYawVelocity *= 0.9F;

        var aABB = this.getEntityBoundingBox();
        if ((aABB.minY % 1.0D) == 0.5D) {
            this.setEntityBoundingBox(aABB.offset(0.0D, 0.00001D, 0.0D));
        }

        this.travel(this.moveStrafing, this.moveVertical, this.moveForward);
        this.world.profiler.endSection();
        this.world.profiler.startSection("push");

        if (!this.world.isRemote) {
            this.collideWithNearbyEntities();
        }

        this.world.profiler.endSection();

        var f = MathHelper.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
        var f1 = (float) (Math.atan(-this.motionY * 0.20000000298023224D) * 15.0D);

        if (f > 0.1F) {
            f = 0.1F;
        }

        if (!this.onGround || this.getHealth() <= 0.0F) {
            f = 0.0F;
        }

        if (this.onGround || this.getHealth() <= 0.0F) {
            f1 = 0.0F;
        }

        this.cameraYaw += (f - this.cameraYaw) * 0.4F;
        this.cameraPitch += (f1 - this.cameraPitch) * 0.8F;

        if (this.getHealth() > 0.0F && !this.isSpectator()) {
            var axisalignedbb = (this.getRidingEntity() != null && !this.getRidingEntity().isDead)
                    ? this.getEntityBoundingBox().union(this.getRidingEntity().getEntityBoundingBox()).grow(1.0D, 0.0D, 1.0D)
                    : this.getEntityBoundingBox().grow(1.0D, 0.5D, 1.0D);

            List<Entity> list = this.world.getEntitiesWithinAABBExcludingEntity(this, axisalignedbb);

            for (var entity : list) {
                if (!entity.isDead) {
                    entity.onCollideWithPlayer(gc$this());
                }
            }
        }

        if (this.gc$lastIsFlying != this.capabilities.isFlying) {
            this.gc$lastIsFlying = this.capabilities.isFlying;
            this.sendPlayerAbilities();
        }
    }

    @Inject(method = "move", at = @At("TAIL"))
    private void move(@Nonnull MoverType type, double x, double y, double z, CallbackInfo ci) {
        ClientProxyCore.playerClientHandler.move(gc$this(), type, x, y, z);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void onUpdate(CallbackInfo ci) {
        ClientProxyCore.playerClientHandler.onUpdate(gc$this());
    }

    @Inject(method = "isSneaking", at = @At("HEAD"), cancellable = true)
    private void isSneaking(CallbackInfoReturnable<Boolean> cir) {
        if (this.world.provider instanceof IZeroGDimension) {
            var zeroGEvent = new ZeroGravityEvent.SneakOverride(this);
            MinecraftForge.EVENT_BUS.post(zeroGEvent);
            if (zeroGEvent.isCanceled()) {
                return;
            }

            var stats = GCPlayerStatsClient.get(this);
            if (stats.getLandingTicks() > 0) {
                if (this.gc$lastLandingTicks == 0) {
                    this.gc$lastLandingTicks = stats.getLandingTicks();
                }

                this.gc$sneakLast = stats.getLandingTicks() < this.gc$lastLandingTicks;
                cir.setReturnValue(this.gc$sneakLast);
                return;
            }
            this.gc$lastLandingTicks = 0;
            if (stats.getFreefallHandler().pjumpticks > 0) {
                this.gc$sneakLast = true;
                cir.setReturnValue(true);
                return;
            }
            if (EventHandlerClient.sneakRenderOverride) {
                if (this.movementInput != null && this.movementInput.sneak != this.gc$sneakLast) {
                    cir.setReturnValue(false);
                    return;
                }
                if (stats.isInFreefall() || stats.getFreefallHandler().onWall) {
                    this.gc$sneakLast = false;
                    cir.setReturnValue(false);
                    return;
                }
            }
            this.gc$sneakLast = this.movementInput != null && this.movementInput.sneak;
        } else {
            this.gc$sneakLast = false;
            if (EventHandlerClient.sneakRenderOverride && this.onGround) {
                var currentItem = this.inventory.getCurrentItem();
                if (!currentItem.isEmpty() && currentItem.getItem() instanceof IHoldableItem holdableItem && !(this.getRidingEntity() instanceof ICameraZoomEntity)) {
                    if (holdableItem.shouldCrouch(gc$this())) {
                        cir.setReturnValue(true);
                    }
                }
            }
        }
    }

    @Override
    public float getEyeHeight() {
        if (this.isPlayerSleeping()) {
            return 0.2F;
        }

        var ySize = 0.0F;
        if (this.world.provider instanceof IZeroGDimension) {
            var stats = GCPlayerStatsClient.get(gc$this());
            if (stats.getLandingTicks() > 0) {
                ySize = stats.getLandingYOffset()[stats.getLandingTicks()];
                if (this.movementInput.sneak && ySize < 0.08F) {
                    ySize = 0.08F;
                }
            } else if (stats.getFreefallHandler().pjumpticks > 0) {
                ySize = 0.01F * stats.getFreefallHandler().pjumpticks;
            } else if (this.isSneaking() && !stats.isInFreefall() && !stats.getFreefallHandler().onWall) {
                ySize = 0.08F;
            }
        } else if (this.isSneaking() && this.movementInput != null && this.movementInput.sneak) {
            ySize = 0.08F;
        }

        return eyeHeight - ySize;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getBedOrientationInDegrees() {
        return ClientProxyCore.playerClientHandler.getBedOrientationInDegrees(gc$this(), super.getBedOrientationInDegrees());
    }

    @Override
    public ResourceLocation getLocationCape() {
        if (this.getRidingEntity() instanceof EntitySpaceshipBase) {
            return null;
        }

        return super.getLocationCape();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender() {
        var offset = Math.min(this.posY + this.getEyeHeight(), 255.0D);
        var blockpos = new BlockPos(this.posX, offset, this.posZ);
        return this.world.isBlockLoaded(blockpos) ? this.world.getCombinedLight(blockpos, 0) : 0;
    }
}