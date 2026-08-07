package micdoodle8.mods.galacticraft.mixin;

import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityRenderer.class)
public interface EntityRendererAccessor {
    @Accessor("cameraZoom")
    double getCameraZoom();

    @Accessor("cameraYaw")
    double getCameraYaw();

    @Accessor("cameraPitch")
    double getCameraPitch();

    @Accessor("rendererUpdateCount")
    int getRendererUpdateCount();

    @Invoker("orientCamera")
    void invokeOrientCamera(float partialTicks);
}
