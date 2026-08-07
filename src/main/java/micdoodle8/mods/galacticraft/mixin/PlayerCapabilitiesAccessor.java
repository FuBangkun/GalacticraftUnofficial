package micdoodle8.mods.galacticraft.mixin;

import net.minecraft.entity.player.PlayerCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerCapabilities.class)
public interface PlayerCapabilitiesAccessor {
    @Accessor("walkSpeed")
    void setWalkSpeed(float walkSpeed);
}
