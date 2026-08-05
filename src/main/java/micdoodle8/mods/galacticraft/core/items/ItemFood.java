/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.List;

public class ItemFood extends net.minecraft.item.ItemFood implements ISortableItem, GCRarity {

    public ItemFood(String assetName) {
        super(2, 0.3F, false);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setTranslationKey(assetName);
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return Galacticraft.galacticraftItemsTab;
    }

    @Override
    @Nonnull
    public String getTranslationKey(@Nonnull ItemStack itemStack) {
        return "item.canned_food";
    }

    @Override
    public void getSubItems(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (int i = 0; i < IItemEnum.all(EnumItemFood.class).length; i++) {
                list.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack par1ItemStack, @Nullable World worldIn, @Nonnull List<String> tooltip, @Nonnull ITooltipFlag flagIn) {
        int meta = par1ItemStack.getItemDamage();
        if (meta >= 0 && meta < IItemEnum.all(EnumItemFood.class).length) {
            tooltip.add(EnumColor.BRIGHT_GREEN + GCText.translate("item.canned_food." + IItemEnum.byMetadata(EnumItemFood.class, meta).getName() + ".name"));
        }
    }

    @Override
    public int getHealAmount(ItemStack par1ItemStack) {
        return switch (par1ItemStack.getItemDamage()) {
            case 0, 1, 22 -> 8;               // apple, carrot, mutton
            case 2, 8, 9, 12, 15 -> 4;        // melon, fish, salmon, cookie, chicken
            case 3, 24 -> 2;                  // potato, beetroot
            case 4, 6, 13, 19, 25 -> 6;       // mushroom_stew, porkchop, beef, rabbit, beetroot_soup
            case 5, 10, 17, 20, 21 -> 10;     // bread, cooked_fish, baked_potato, cooked_rabbit, rabbit_stew
            case 7, 14, 18 -> 16;             // cooked_porkchop, cooked_beef, pumpkin_pie
            case 11, 16, 23 -> 12;            // cooked_salmon, cooked_chicken, cooked_mutton
            default -> 0;
        };
    }

    @Override
    public float getSaturationModifier(ItemStack par1ItemStack) {
        return switch (par1ItemStack.getItemDamage()) {
            case 0, 2, 3, 6, 8, 9, 12, 13, 22, 24 ->
                    0.3F;        // apple, melon, potato, porkchop, fish, salmon, cookie, beef, mutton, beetroot
            case 1, 4, 5, 10, 15, 17, 18, 19, 20, 21, 25 ->
                    0.6F; // carrot, mushroom_stew, bread, cooked_fish, chicken, baked_potato, pumpkin_pie, rabbit, cooked_rabbit, rabbit_stew, beetroot_soup
            case 7, 11, 14, 16, 23 ->
                    0.8F;                       // cooked_porkchop, cooked_salmon, cooked_beef, cooked_chicken, cooked_mutton
            default -> 0.0F;
        };
    }

    @Override
    @Nonnull
    public ItemStack onItemUseFinish(@Nonnull ItemStack stack, @Nonnull World worldIn, @Nonnull EntityLivingBase entityLiving) {
        if (entityLiving instanceof EntityPlayer player) {
            player.getFoodStats().addStats(this, stack);

            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(GCItems.canister, 1, 0));
        }

        worldIn.playSound(null, entityLiving.posX, entityLiving.posY, entityLiving.posZ, SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.PLAYERS, 0.5F, worldIn.rand.nextFloat() * 0.1F + 0.9F);

        stack.shrink(1);
        return stack;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return EnumSortCategoryItem.GENERAL;
    }

    public enum EnumItemFood implements IItemEnum {

        FOOD_APPLE,               // 0
        FOOD_CARROT,              // 1
        FOOD_MELON,               // 2
        FOOD_POTATO,              // 3
        FOOD_MUSHROOM_STEW,       // 4
        FOOD_BREAD,               // 5
        FOOD_PORKCHOP,            // 6
        FOOD_COOKED_PORKCHOP,     // 7
        FOOD_FISH,                // 8
        FOOD_SALMON,              // 9
        FOOD_COOKED_FISH,         // 10
        FOOD_COOKED_SALMON,       // 11
        FOOD_COOKIE,              // 12
        FOOD_BEEF,                // 13
        FOOD_COOKED_BEEF,         // 14
        FOOD_CHICKEN,             // 15
        FOOD_COOKED_CHICKEN,      // 16
        FOOD_BAKED_POTATO,        // 17
        FOOD_PUMPKIN_PIE,         // 18
        FOOD_RABBIT,              // 19
        FOOD_COOKED_RABBIT,       // 20
        FOOD_RABBIT_STEW,         // 21
        FOOD_MUTTON,              // 22
        FOOD_COOKED_MUTTON,       // 23
        FOOD_BEETROOT,            // 24
        FOOD_BEETROOT_SOUP        // 25
    }
}
