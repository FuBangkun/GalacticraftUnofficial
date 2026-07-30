/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.recipe;

import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.core.recipe.OreRecipeUpdatable;
import micdoodle8.mods.galacticraft.core.util.RecipeUtil;
import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class ShapelessOreRecipeGC extends net.minecraftforge.registries.IForgeRegistryEntry.Impl<IRecipe> implements IRecipeUpdatable {
    protected ItemStack output;
    @Getter
    protected ArrayList<Object> input = new ArrayList<>();

    public ShapelessOreRecipeGC(Block result, Object... recipe) {
        this(new ItemStack(result), recipe);
    }

    public ShapelessOreRecipeGC(Item result, Object... recipe) {
        this(new ItemStack(result), recipe);
    }

    public ShapelessOreRecipeGC(ItemStack result, Object... recipe) {
        output = result.copy();
        for (Object in : recipe) {
            switch (in) {
                case ItemStack itemStack -> input.add(itemStack.copy());
                case Item item -> input.add(new ItemStack(item));
                case Block block -> input.add(new ItemStack(block));
                case String s -> input.add(OreDictionary.getOres(s));
                case null, default -> {
                    StringBuilder ret = new StringBuilder("Invalid compressor shapeless ore recipe: ");
                    for (Object tmp : recipe) {
                        ret.append(tmp).append(", ");
                    }
                    ret.append(output);
                    throw new RuntimeException(ret.toString());
                }
            }
        }
    }

    private static boolean itemListContains(List<?> test, ItemStack stack) {
        return OreRecipeUpdatable.itemListContains(test, stack);
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= input.size();
    }

    @Override
    @Nonnull
    public ItemStack getRecipeOutput() {
        return output;
    }

    @Override
    @Nonnull
    public ItemStack getCraftingResult(@Nonnull InventoryCrafting var1) {
        return output.copy();
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean matches(InventoryCrafting var1, @Nonnull World world) {
        List<Object> required = new LinkedList<>(input);

        for (int x = 0; x < var1.getSizeInventory(); x++) {
            ItemStack slot = var1.getStackInSlot(x);

            if (!slot.isEmpty()) {
                boolean inRecipe = false;

                for (Object o : required) {
                    boolean match = false;

                    if (o instanceof ItemStack) {
                        match = OreDictionary.itemMatches((ItemStack) o, slot, false);
                    } else if (o instanceof List) {
                        Iterator<ItemStack> itr = ((List<ItemStack>) o).iterator();
                        while (itr.hasNext() && !match) {
                            match = OreDictionary.itemMatches(itr.next(), slot, false);
                        }
                    }

                    if (match) {
                        inRecipe = true;
                        required.remove(o);
                        break;
                    }
                }

                if (!inRecipe) {
                    return false;
                }
            }
        }

        return required.isEmpty();
    }

    @SuppressWarnings("unchecked")
    public boolean matches(List<ItemStack> var1) {
        List<Object> required = new LinkedList<>(input);

        for (ItemStack slot : var1) {
            if (slot != null) {
                boolean inRecipe = false;

                for (Object o : required) {
                    boolean match = false;

                    if (o instanceof ItemStack) {
                        match = OreDictionary.itemMatches((ItemStack) o, slot, false);
                    } else if (o instanceof List) {
                        Iterator<ItemStack> itr = ((List<ItemStack>) o).iterator();
                        while (itr.hasNext() && !match) {
                            match = OreDictionary.itemMatches(itr.next(), slot, false);
                        }
                    }

                    if (match) {
                        inRecipe = true;
                        required.remove(o);
                        break;
                    }
                }

                if (!inRecipe) {
                    return false;
                }
            }
        }

        return required.isEmpty();
    }

    @Override
    @Nonnull
    public NonNullList<ItemStack> getRemainingItems(@Nonnull InventoryCrafting inv) { // getRecipeLeftovers
        return ForgeHooks.defaultRecipeGetRemainingItems(inv);
    }

    @Override
    public void replaceInput(ItemStack inputA, List<ItemStack> inputB) {
        for (int i = 0; i < this.input.size(); i++) {
            Object test = this.input.get(i);
            if (test instanceof ItemStack && ItemStack.areItemsEqual(inputA, (ItemStack) test) && RecipeUtil.areItemStackTagsEqual(inputA, (ItemStack) test)) {
                this.input.set(i, inputB);
            } else if (test instanceof List<?> && itemListContains((List<?>) test, inputA)) {
                this.input.set(i, inputB);
            }
        }
    }

    @Override
    public void replaceInput(ItemStack inputB) {
        for (int i = 0; i < this.input.size(); i++) {
            Object test = this.input.get(i);
            if (test instanceof List<?> && itemListContains((List<?>) test, inputB)) {
                this.input.set(i, inputB);
            }
        }
    }
}
