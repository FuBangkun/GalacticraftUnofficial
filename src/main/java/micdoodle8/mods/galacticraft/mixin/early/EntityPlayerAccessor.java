package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityPlayer.class)
public interface EntityPlayerAccessor {
    @Accessor("flyToggleTimer")
    void setFlyToggleTimer(int flyToggleTimer);

    @Accessor("sleeping")
    void setSleeping(boolean sleeping);

    @Accessor("sleepTimer")
    void setSleepTimer(int sleepTimer);

    @Accessor("sleepTimer")
    int getSleepTimer();
}
