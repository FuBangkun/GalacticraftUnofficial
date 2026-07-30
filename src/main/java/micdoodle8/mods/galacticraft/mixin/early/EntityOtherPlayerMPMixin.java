package micdoodle8.mods.galacticraft.mixin.early;

import com.mojang.authlib.GameProfile;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.client.EventHandlerClient;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityOtherPlayerMP.class)
public abstract class EntityOtherPlayerMPMixin extends AbstractClientPlayer {
    public EntityOtherPlayerMPMixin(World worldIn, GameProfile playerProfile) {
        super(worldIn, playerProfile);
    }

    @Override
    public ResourceLocation getLocationCape() {
        if (this.getRidingEntity() instanceof EntitySpaceshipBase) {
            // Don't draw any cape if riding a rocket (the cape renders outside the rocket model!)
            return null;
        }

        return super.getLocationCape();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender() {
        double h = this.posY + this.getEyeHeight();
        if (h > 255D) {
            h = 255D;
        }
        BlockPos blockpos = new BlockPos(this.posX, h, this.posZ);
        return this.world.isBlockLoaded(blockpos) ? this.world.getCombinedLight(blockpos, 0) : 0;
    }

    @Override
    public boolean isSneaking() {
        if (EventHandlerClient.sneakRenderOverride && !(this.world.provider instanceof IZeroGDimension)) {
            if (this.onGround) {
                if (this.inventory.getCurrentItem().getItem() instanceof IHoldableItem holdableItem && !(this.getRidingEntity() instanceof ICameraZoomEntity)) {
                    if (holdableItem.shouldCrouch(this)) {
                        return true;
                    }
                }
            }
        }
        return super.isSneaking();
    }
}
