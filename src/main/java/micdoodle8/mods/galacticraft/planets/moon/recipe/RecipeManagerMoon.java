package micdoodle8.mods.galacticraft.planets.moon.recipe;

import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.RecipeUtil;
import micdoodle8.mods.galacticraft.planets.moon.MoonItems;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.OreDictionary;

import java.util.HashMap;

public class RecipeManagerMoon {
    public static void loadCompatibilityRecipes() {
    }

    public static void addUniversalRecipes() {
        FurnaceRecipes.instance().addSmelting(MoonItems.meteoricIronRaw, new ItemStack(MoonItems.itemBasicMoon), 1.0F);
        CompressorRecipes.addShapelessRecipe(new ItemStack(MoonItems.itemBasicMoon, 1, 1), new ItemStack(MoonItems.itemBasicMoon, 1, 0));
        FurnaceRecipes.instance().addSmeltingRecipe(new ItemStack(MoonItems.meteorChunk, 1, 0), new ItemStack(MoonItems.meteorChunk, 1, 1), 0.1F);

        HashMap<Integer, ItemStack> input = new HashMap<>();
        input.put(1, new ItemStack(GCItems.partNoseCone));
        input.put(2, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(3, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(4, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(5, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(6, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(7, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(8, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(9, new ItemStack(GCItems.heavyPlatingTier1));
        input.put(10, new ItemStack(GCItems.partFins));
        input.put(11, new ItemStack(GCItems.partFins));
        input.put(12, new ItemStack(GCItems.rocketEngine));
        input.put(13, new ItemStack(GCItems.partFins));
        input.put(14, new ItemStack(GCItems.partFins));
        input.put(15, ItemStack.EMPTY);
        input.put(16, ItemStack.EMPTY);
        input.put(17, ItemStack.EMPTY);
        RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 0), input);

        NonNullList<ItemStack> woodChests = OreDictionary.getOres("chestWood");
        HashMap<Integer, ItemStack> input2;

        for (ItemStack woodChest : woodChests) {
            input2 = new HashMap<>(input);
            input2.put(15, woodChest);
            input2.put(16, ItemStack.EMPTY);
            input2.put(17, ItemStack.EMPTY);
            RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 1), input2);

            input2 = new HashMap<>(input);
            input2.put(15, ItemStack.EMPTY);
            input2.put(16, woodChest);
            input2.put(17, ItemStack.EMPTY);
            RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 1), input2);

            input2 = new HashMap<>(input);
            input2.put(15, ItemStack.EMPTY);
            input2.put(16, ItemStack.EMPTY);
            input2.put(17, woodChest);
            RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 1), input2);

            input2 = new HashMap<>(input);
            input2.put(15, woodChest);
            input2.put(16, woodChest);
            input2.put(17, ItemStack.EMPTY);
            RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 2), input2);

            input2 = new HashMap<>(input);
            input2.put(15, woodChest);
            input2.put(16, ItemStack.EMPTY);
            input2.put(17, woodChest);
            RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 2), input2);

            input2 = new HashMap<>(input);
            input2.put(15, ItemStack.EMPTY);
            input2.put(16, woodChest);
            input2.put(17, woodChest);
            RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 2), input2);

            input2 = new HashMap<>(input);
            input2.put(15, woodChest);
            input2.put(16, woodChest);
            input2.put(17, woodChest);
            RecipeUtil.addRocketBenchRecipe(new ItemStack(MoonItems.rocketTier1, 1, 3), input2);
        }
    }
}
