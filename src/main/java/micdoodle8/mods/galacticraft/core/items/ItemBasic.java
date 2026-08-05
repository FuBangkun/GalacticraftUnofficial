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
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class ItemBasic extends Item implements ISortableItem, GCRarity {
    public ItemBasic(String assetName) {
        super();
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
    public String getTranslationKey(ItemStack itemStack) {
        return this.getTranslationKey() + "." + IItemEnum.byMetadata(EnumItemBasic.class, itemStack.getItemDamage()).getName();
    }

    @Override
    public void getSubItems(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (int i = 0; i < IItemEnum.all(EnumItemBasic.class).length; i++) {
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
        if (par1ItemStack.getItemDamage() == EnumItemBasic.FREQUENCY_MODULE.ordinal()) {
            tooltip.add(EnumColor.AQUA + GCText.translate("gui.frequency_module.desc.0"));
            tooltip.add(EnumColor.AQUA + GCText.translate("gui.frequency_module.desc.1"));
        }
    }

    @Override
    @Nonnull
    public ActionResult<ItemStack> onItemRightClick(@Nonnull World worldIn, EntityPlayer playerIn, @Nonnull EnumHand hand) {
        ItemStack itemStackIn = playerIn.getHeldItem(hand);
        if (itemStackIn.getItemDamage() == EnumItemBasic.FREQUENCY_MODULE.ordinal()) {
            if (playerIn instanceof EntityPlayerMP) {
                GCPlayerStats stats = GCPlayerStats.get(playerIn);
                ItemStack gear = stats.getExtendedInventory().getStackInSlot(5);

                if (gear.isEmpty() && itemStackIn.getTagCompound() == null) {
                    stats.getExtendedInventory().setInventorySlotContents(5, itemStackIn.copy());
                    itemStackIn = ItemStack.EMPTY;
                }
            }
        }

        return new ActionResult<>(EnumActionResult.FAIL, itemStackIn);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack itemStack, @Nonnull EntityPlayer player, @Nonnull Entity entity) {
        if (itemStack.getItemDamage() != EnumItemBasic.FREQUENCY_MODULE.ordinal()) {
            return false;
        }

        // Frequency module
        if (!player.world.isRemote && !(entity instanceof EntityPlayer)) {
            if (itemStack.getTagCompound() == null) {
                itemStack.setTagCompound(new NBTTagCompound());
            }

            itemStack.getTagCompound().setLong("linkedUUIDMost", entity.getUniqueID().getMostSignificantBits());
            itemStack.getTagCompound().setLong("linkedUUIDLeast", entity.getUniqueID().getLeastSignificantBits());

            player.sendMessage(new TextComponentString(GCText.translate("gui.tracking.message")));
            return true;
        }
        return false;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return switch (meta) {
            case 3, 4, 5 -> EnumSortCategoryItem.INGOT;
            case 6, 7, 8, 9, 10, 11 -> EnumSortCategoryItem.PLATE;
            case 15 -> EnumSortCategoryItem.GEAR;
            default -> EnumSortCategoryItem.GENERAL;
        };
    }

    @Override
    public float getSmeltingExperience(ItemStack item) {
        return switch (item.getItemDamage()) {
            case 6, 7, 8, 9, 10, 11 -> 1F;
            default -> -1F;
        };
    }

    public enum EnumItemBasic implements IItemEnum {
        SOLAR_PANEL_SINGLE,
        SOLAR_PANEL_FULL,
        RAW_SILICON,
        INGOT_COPPER,
        INGOT_TIN,
        INGOT_ALUMINUM,
        PLATE_COPPER,
        PLATE_TIN,
        PLATE_ALUMINUM,
        PLATE_STEEL,
        PLATE_BRONZE,
        PLATE_IRON,
        WAFER_SOLAR_BLUE,
        WAFER_BASIC,
        WAFER_ADVANCED,
        FREQUENCY_MODULE,
        AMBIENT_THERMAL_CONTROLLER
    }
}
