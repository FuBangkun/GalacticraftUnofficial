/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.api.item.IItemOxygenSupply;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCServerUtil;
import micdoodle8.mods.galacticraft.core.util.GCNetworkUtil;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.List;

public class ItemCanisterLiquidOxygen extends ItemCanisterGeneric implements IItemOxygenSupply, ISortableItem {
    private static final HashMap<ItemStack, Integer> craftingvalues = new HashMap<>();

    public ItemCanisterLiquidOxygen(String assetName) {
        super(assetName);
        this.setAllowedFluid("liquidoxygen");
    }

    public static void saveDamage(ItemStack itemstack, int damage) {
        ItemCanisterLiquidOxygen.craftingvalues.put(itemstack, damage);
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        if (ItemCanisterGeneric.EMPTY - itemStack.getItemDamage() == 0) {
            return "item.empty_gas_canister";
        }

        if (itemStack.getItemDamage() == 1) {
            return "item.canister.lox.full";
        }

        return "item.canister.lox.partial";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack par1ItemStack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (ItemCanisterGeneric.EMPTY - par1ItemStack.getItemDamage() > 0) {
            tooltip.add(GCText.translate("item.canister.lox.name") + ": " + (ItemCanisterGeneric.EMPTY - par1ItemStack.getItemDamage()));
        }
    }

    @Override
    public ItemStack getContainerItem(ItemStack itemstack) {
        Integer saved = ItemCanisterLiquidOxygen.craftingvalues.get(itemstack);
        if (saved != null) {
            if (saved < ItemCanisterGeneric.EMPTY) {
                ItemCanisterLiquidOxygen.craftingvalues.remove(itemstack);
                itemstack.setItemDamage(saved);
                return itemstack.copy();
            }
            return new ItemStack(this.getContainerItem(), 1, ItemCanisterGeneric.EMPTY);
        }
        if (GCServerUtil.getEffectiveSide() == Side.CLIENT) {
            return itemstack.copy();
        }
        return super.getContainerItem(itemstack);
    }

    @Override
    public int discharge(ItemStack itemStack, int amount) {
        int damage = itemStack.getItemDamage();
        int used = Math.min((int) (amount * Constants.LOX_GAS_RATIO), ItemCanisterGeneric.EMPTY - damage);
        this.setNewDamage(itemStack, damage + used);
        return (int) Math.floor(used / Constants.LOX_GAS_RATIO);
    }

    @Override
    public int getOxygenStored(ItemStack par1ItemStack) {
        return ItemCanisterGeneric.EMPTY - par1ItemStack.getItemDamage();
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return EnumSortCategoryItem.CANISTER;
    }
}
