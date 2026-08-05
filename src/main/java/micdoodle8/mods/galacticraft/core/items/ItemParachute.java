/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;

import static net.minecraft.item.EnumDyeColor.*;

public class ItemParachute extends Item implements ISortableItem, IClickableItem, GCRarity {

    public ItemParachute(String assetName) {
        super();
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setMaxStackSize(1);
        this.setTranslationKey(assetName);
    }

    public static EnumDyeColor getDyeEnumFromParachuteDamage(int damage) {
        return switch (damage) {
            case 1 -> BLACK;
            case 13 -> RED;
            case 7 -> GREEN;
            case 4 -> BROWN;
            case 5 -> BLUE;
            case 12 -> PURPLE;
            case 14 -> CYAN;
            case 8 -> SILVER;
            case 6 -> GRAY;
            case 11 -> PINK;
            case 3 -> LIME;
            case 15 -> YELLOW;
            case 2 -> LIGHT_BLUE;
            case 9 -> MAGENTA;
            case 10 -> ORANGE;
            default -> WHITE;
        };

    }

    public static int getParachuteDamageValueFromDyeEnum(EnumDyeColor color) {
        return switch (color) {
            case BLACK -> 1;
            case RED -> 13;
            case GREEN -> 7;
            case BROWN -> 4;
            case BLUE -> 5;
            case PURPLE -> 12;
            case CYAN -> 14;
            case SILVER -> 8;
            case GRAY -> 6;
            case PINK -> 11;
            case LIME -> 3;
            case YELLOW -> 15;
            case LIGHT_BLUE -> 2;
            case MAGENTA -> 9;
            case ORANGE -> 10;
            case WHITE -> 0;
        };
    }

    public static int getParachuteDamageValueFromDye(int meta) {
        return getParachuteDamageValueFromDyeEnum(EnumDyeColor.byDyeDamage(meta));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return Galacticraft.galacticraftItemsTab;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (int i = 0; i < IItemEnum.all(EnumParaChute.class).length; i++) {
                list.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return "item." + IItemEnum.byMetadata(EnumParaChute.class, itemStack.getItemDamage()).getName();
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return EnumSortCategoryItem.GEAR;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer player, EnumHand hand) {
        ItemStack itemStack = player.getHeldItem(hand);

        if (player instanceof EntityPlayerMP) {
            if (itemStack.getItem() instanceof IClickableItem) {
                itemStack = ((IClickableItem) itemStack.getItem()).onItemRightClick(itemStack, worldIn, player);
            }

            if (itemStack.isEmpty()) {
                return new ActionResult<>(EnumActionResult.SUCCESS, itemStack);
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, itemStack);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World worldIn, EntityPlayer player) {
        GCPlayerStats stats = GCPlayerStats.get(player);
        ItemStack gear = stats.getExtendedInventory().getStackInSlot(4);

        if (gear.isEmpty()) {
            stats.getExtendedInventory().setInventorySlotContents(4, itemStack.copy());
            itemStack = ItemStack.EMPTY;
        }

        return itemStack;
    }

    public enum EnumParaChute implements IItemEnum {

        PARACHUTE_WHITE,      // 0
        PARACHUTE_BLACK,      // 1
        PARACHUTE_BLUE,       // 2
        PARACHUTE_LIME,       // 3
        PARACHUTE_BROWN,      // 4
        PARACHUTE_DARKBLUE,   // 5
        PARACHUTE_DARKGRAY,   // 6
        PARACHUTE_DARKGREEN,  // 7
        PARACHUTE_GRAY,       // 8
        PARACHUTE_MAGENTA,    // 9
        PARACHUTE_ORANGE,     // 10
        PARACHUTE_PINK,       // 11
        PARACHUTE_PURPLE,     // 12
        PARACHUTE_RED,        // 13
        PARACHUTE_TEAL,       // 14
        PARACHUTE_YELLOW      // 15
    }
}
