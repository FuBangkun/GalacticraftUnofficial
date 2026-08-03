package micdoodle8.mods.galacticraft.mixin.early;

import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(NetHandlerPlayServer.class)
public interface NetHandlerPlayServerAccessor {
    @Accessor("floatingTickCount")
    void setFloatingTickCount(int floatingTickCount);
}
