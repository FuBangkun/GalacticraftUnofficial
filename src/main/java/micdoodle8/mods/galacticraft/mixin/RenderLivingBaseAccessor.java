package micdoodle8.mods.galacticraft.mixin;

import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(RenderLivingBase.class)
public interface RenderLivingBaseAccessor {
    @Accessor("layerRenderers")
    List<LayerRenderer<?>> getLayerRenderers();
}
