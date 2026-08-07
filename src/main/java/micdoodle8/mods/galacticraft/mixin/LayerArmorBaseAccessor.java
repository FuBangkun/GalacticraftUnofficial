package micdoodle8.mods.galacticraft.mixin;

import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LayerArmorBase.class)
public interface LayerArmorBaseAccessor {
    @Accessor("renderer")
    void setRenderer(RenderLivingBase<?> renderer);
}
