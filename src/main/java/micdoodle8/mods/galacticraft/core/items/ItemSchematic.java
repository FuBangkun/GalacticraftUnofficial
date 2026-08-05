/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import jakarta.annotation.Nullable;
import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicItem;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.EntityHangingSchematic;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemHangingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class ItemSchematic extends ItemHangingEntity implements ISchematicItem, ISortableItem, GCRarity {

    public enum EnumSchematicType implements IItemEnum {
        SCHEMATIC_BUGGY,
        SCHEMATIC_ROCKET_T2,
        SCHEMATIC_ROCKET_T3,
        SCHEMATIC_ROCKET_CARGO,
        SCHEMATIC_ASTRO_MINER
    }

    public ItemSchematic(String assetName) {
        super(EntityHangingSchematic.class);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setMaxStackSize(1);
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftItemsTab);
    }

    public static void registerSchematicItems() {
        for (EnumSchematicType type : EnumSchematicType.values()) {
            SchematicRegistry.registerSchematicItem(new ItemStack(GCItems.schematic, 1, type.getMetadata()));
        }
    }

    @SideOnly(value = Side.CLIENT)
    public static void registerTextures() {
        for (EnumSchematicType type : EnumSchematicType.values()) {
            SchematicRegistry.registerTexture(new ResourceLocation(Reference.MOD_ID, "textures/items/" + type.getName() + ".png"));
        }
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> list) {
        if (tab == Galacticraft.galacticraftItemsTab || tab == CreativeTabs.SEARCH) {
            for (EnumSchematicType type : EnumSchematicType.values()) {
                list.add(new ItemStack(this, 1, type.getMetadata()));
            }
        }
    }

    @Override
    public int getMetadata(int par1) {
        return par1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack par1ItemStack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        EnumSchematicType type = IItemEnum.byMetadata(EnumSchematicType.class, par1ItemStack.getItemDamage());
        tooltip.add(GCText.translate("schematic." + type.getName() + ".name"));
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta) {
        return EnumSortCategoryItem.SCHEMATIC;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer playerIn, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = playerIn.getHeldItem(hand);
        BlockPos blockpos = pos.offset(facing);

        if (facing != EnumFacing.DOWN && facing != EnumFacing.UP && playerIn.canPlayerEdit(blockpos, facing, stack)) {
            EntityHangingSchematic entityhanging = this.createEntity(worldIn, blockpos, facing, stack.getItemDamage());

            if (entityhanging.onValidSurface()) {
                if (!worldIn.isRemote) {
                    entityhanging.playPlaceSound();
                    worldIn.spawnEntity(entityhanging);
                    entityhanging.sendToClient(worldIn, blockpos);
                }

                stack.shrink(1);
            }

            return EnumActionResult.SUCCESS;
        } else {
            return EnumActionResult.FAIL;
        }
    }

    private EntityHangingSchematic createEntity(World worldIn, BlockPos pos, EnumFacing clickedSide, int index) {
        return new EntityHangingSchematic(worldIn, pos, clickedSide, index);
    }
}
