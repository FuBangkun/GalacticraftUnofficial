/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.prefab.item.ItemBasicBase;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class ItemBasic extends ItemBasicBase {
    public ItemBasic(String assetName) {
        super(assetName);
    }

    @Override
    protected Class<? extends IItemEnum> getEnumClass() {
        return EnumItemBasic.class;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, @Nonnull List<String> tooltip, @Nonnull ITooltipFlag flagIn) {
        if (stack.getItemDamage() == EnumItemBasic.FREQUENCY_MODULE.ordinal()) {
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
    protected EnumSortCategoryItem hookGetCategory(ItemStack stack) {
        return switch (stack.getItemDamage()) {
            case 3, 4, 5 -> EnumSortCategoryItem.INGOT;
            case 6, 7, 8, 9, 10, 11 -> EnumSortCategoryItem.PLATE;
            case 15 -> EnumSortCategoryItem.GEAR;
            default -> EnumSortCategoryItem.GENERAL;
        };
    }

    @Override
    protected float hookGetSmeltingExperience(ItemStack stack) {
        return switch (stack.getItemDamage()) {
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
