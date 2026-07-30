package micdoodle8.mods.galacticraft.mixin.early;

import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ForgeHooksClient.class, remap = false)
public abstract class ForgeHooksClientMixin {
    @Inject(method = "orientBedCamera", at = @At("HEAD"))
    private static void gc$orientBedCamera(IBlockAccess world, BlockPos pos, IBlockState state, Entity entity, CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new EventHandlerGC.OrientCameraEvent());
    }
}