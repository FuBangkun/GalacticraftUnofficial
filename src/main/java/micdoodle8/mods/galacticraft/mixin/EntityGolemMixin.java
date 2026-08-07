package micdoodle8.mods.galacticraft.mixin;

import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import net.minecraft.entity.monster.EntityGolem;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityGolem.class)
@Implements(@Interface(iface = IEntityBreathable.class, prefix = "gc$"))
public abstract class EntityGolemMixin {
    public boolean gc$canBreath() {
        return true;
    }
}
