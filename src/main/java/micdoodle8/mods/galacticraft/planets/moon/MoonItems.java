package micdoodle8.mods.galacticraft.planets.moon;

import micdoodle8.mods.galacticraft.planets.moon.items.ItemTier1Rocket;
import micdoodle8.mods.galacticraft.planets.IPlanetsItems;
import micdoodle8.mods.galacticraft.planets.moon.items.ItemMeteorChunk;
import micdoodle8.mods.galacticraft.planets.moon.items.ItemMeteoricIron;
import micdoodle8.mods.galacticraft.planets.moon.items.ItemMoon;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class MoonItems implements IPlanetsItems {
    public static final MoonItems INSTANCE = new MoonItems();

    public static Item itemBasicMoon;
    public static Item meteoricIronRaw;
    public static Item meteorChunk;
    public static Item rocketTier1;

    @Override
    public void initItems() {
        itemBasicMoon = new ItemMoon("item_basic_moon");
        meteoricIronRaw = new ItemMeteoricIron("meteoric_iron_raw");
        meteorChunk = new ItemMeteorChunk("meteor_chunk");
        rocketTier1 = new ItemTier1Rocket("rocket_t1");
    }

    @Override
    public void registerItems() {
        registerItem(itemBasicMoon);
        registerItem(meteoricIronRaw);
        registerItem(meteorChunk);
        registerItem(rocketTier1);
    }

    @Override
    public void oreDictRegistrations() {
        OreDictionary.registerOre("compressedMeteoricIron", new ItemStack(itemBasicMoon, 1, 1));
        OreDictionary.registerOre("ingotMeteoricIron", new ItemStack(itemBasicMoon, 1, 0));
    }
}
