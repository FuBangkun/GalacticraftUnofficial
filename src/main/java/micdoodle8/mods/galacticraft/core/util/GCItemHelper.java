package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Item / player misc helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 */
public class GCItemHelper {

    public static ItemStack getMatchingItemEitherHand(EntityPlayer player, Item item) {
        ItemStack stack = player.inventory.getStackInSlot(player.inventory.currentItem);
        if (stack != null && stack.getItem() == item) {
            return stack;
        }
        stack = player.inventory.offHandInventory.getFirst();
        if (stack != null && stack.getItem() == item) {
            return stack;
        }
        return null;
    }

    public static void spawnItem(World world, BlockPos pos, ItemStack stack) {
        float var = 0.7F;
        while (!stack.isEmpty()) {
            double dx = world.rand.nextFloat() * var + (1.0F - var) * 0.5D;
            double dy = world.rand.nextFloat() * var + (1.0F - var) * 0.5D;
            double dz = world.rand.nextFloat() * var + (1.0F - var) * 0.5D;
            EntityItem entityitem = new EntityItem(world, pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz, stack.splitStack(world.rand.nextInt(21) + 10));

            entityitem.setPickupDelay(10);

            world.spawnEntity(entityitem);
        }
    }
}
