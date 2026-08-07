package micdoodle8.mods.galacticraft.mixin;

import net.minecraft.client.audio.PositionedSound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PositionedSound.class)
public interface PositionedSoundAccessor {
    @Accessor("volume")
    float getVolume();

    @Accessor("pitch")
    float getPitch();
}
