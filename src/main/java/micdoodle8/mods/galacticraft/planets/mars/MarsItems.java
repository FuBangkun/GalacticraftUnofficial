/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.planets.IPlanetsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.*;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

public class MarsItems implements IPlanetsItems {
    public static final MarsItems INSTANCE = new MarsItems();

    public static Item marsItemBasic;
    public static Item deshPickaxe;
    public static Item deshAxe;
    public static Item deshHoe;
    public static Item deshSpade;
    public static Item deshSword;
    public static Item deshHelmet;
    public static Item deshChestplate;
    public static Item deshLeggings;
    public static Item deshBoots;
    public static Item rocketMars;
    public static Item rocketCargo;
    public static Item schematic;
    public static Item carbonFragments;

    public static ArmorMaterial ARMORDESH = EnumHelper.addArmorMaterial("DESH", "", 42, new int[]{4, 7, 9, 4}, 12, SoundEvents.ITEM_ARMOR_EQUIP_IRON, 3.0F);
    public static ToolMaterial TOOLDESH = EnumHelper.addToolMaterial("DESH", 3, 1024, 5.0F, 2.5F, 10);

    @Override
    public void initItems() {
        marsItemBasic = new ItemBasicMars("item_basic_mars");
        deshPickaxe = new ItemPickaxeMars(TOOLDESH).setTranslationKey("desh_pick");
        deshAxe = new ItemAxeMars(TOOLDESH).setTranslationKey("desh_axe");
        deshHoe = new ItemHoeMars(TOOLDESH).setTranslationKey("desh_hoe");
        deshSpade = new ItemSpadeMars(TOOLDESH).setTranslationKey("desh_spade");
        deshSword = new ItemSwordMars(TOOLDESH).setTranslationKey("desh_sword");
        deshHelmet = new ItemArmorMars(ARMORDESH, 7, EntityEquipmentSlot.HEAD).setTranslationKey("desh_helmet");
        deshChestplate = new ItemArmorMars(ARMORDESH, 7, EntityEquipmentSlot.CHEST).setTranslationKey("desh_chestplate");
        deshLeggings = new ItemArmorMars(ARMORDESH, 7, EntityEquipmentSlot.LEGS).setTranslationKey("desh_leggings");
        deshBoots = new ItemArmorMars(ARMORDESH, 7, EntityEquipmentSlot.FEET).setTranslationKey("desh_boots");
        rocketMars = new ItemTier2Rocket().setTranslationKey("rocket_t2");
        rocketCargo = new ItemCargoRocket().setTranslationKey("rocket_cargo");
        schematic = new ItemSchematicTier2().setTranslationKey("schematic_mars");
        carbonFragments = new ItemCarbonFragments().setTranslationKey("carbon_fragments");
    }

    @Override
    public void registerHarvestLevels() {
        deshPickaxe.setHarvestLevel("pickaxe", 4);
        deshAxe.setHarvestLevel("axe", 4);
        deshSpade.setHarvestLevel("shovel", 4);
    }

    @Override
    public void registerItems() {
        registerItem(carbonFragments);
        registerItem(marsItemBasic);
        registerItem(deshPickaxe);
        registerItem(deshAxe);
        registerItem(deshHoe);
        registerItem(deshSpade);
        registerItem(deshSword);
        registerItem(deshHelmet);
        registerItem(deshChestplate);
        registerItem(deshLeggings);
        registerItem(deshBoots);
        registerItem(rocketMars);
        registerItem(rocketCargo);
        registerItem(schematic);
    }
}