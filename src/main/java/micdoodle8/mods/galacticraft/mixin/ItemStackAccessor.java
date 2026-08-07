package micdoodle8.mods.galacticraft.mixin;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemStack.class)
public interface ItemStackAccessor {
    @Accessor("item")
    @Mutable
    void setItem(Item item);

    @Invoker("forgeInit")
    void invokeForgeInit();
}
