/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.block;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.IBlockEnum;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Generic base class for planet stone/ore metadata blocks.
 * Each subclass declares a nested {@code enum EnumBlockBasic implements IBlockEnum}
 * and a static {@code BASIC_TYPE} property, matching the existing code style.
 */
public abstract class BlockBasicBase extends Block
    implements IDetectableResource, ITerraformableBlock, ISortableBlock, IBlockEnumProvider {

    protected BlockBasicBase(String assetName, Material material) {
        super(material);
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    /** @return the block subtype property. Each subclass must declare a unique static {@link PropertyEnum}. */
    public abstract PropertyEnum<? extends IBlockEnum> getPropertyType();

    /** @return the default subtype used when no state is specified. */
    protected abstract IBlockEnum getDefaultType();

    // =========================================================================
    // Hooks — subclasses override these (prefix "hook" avoids name clash with interface methods)
    // =========================================================================

    /** @return the item dropped for the given subtype. Default: the block itself. */
    protected Item hookGetItemDropped(IBlockState state) {
        return Item.getItemFromBlock(this);
    }

    /** @return the metadata dropped for the given subtype. Default: the type's metadata. */
    protected int hookDamageDropped(IBlockState state) {
        return state.getValue(getPropertyType()).getMetadata();
    }

    /** @return the block hardness for the given subtype. Default: the block's base hardness. */
    protected float hookGetBlockHardness(IBlockState state) {
        return blockHardness;
    }

    /** @return the explosion resistance for the given subtype. Default: base resistance / 5. */
    protected float hookGetExplosionResistance(IBlockState state) {
        return blockResistance / 5.0F;
    }

    /** @return the experience dropped for the given subtype. Default: 0. */
    protected int hookGetExpDrop(IBlockState state) {
        return 0;
    }

    /** @return whether this subtype is valuable (sensor goggles). Default: false. */
    protected boolean hookIsValueable(IBlockState state) {
        return false;
    }

    /** @return whether this subtype is terraformable. Default: false. */
    protected boolean hookIsTerraformable(IBlockState state) {
        return false;
    }

    /** @return the sort category for the given metadata. Default: GENERAL. */
    protected EnumSortCategoryBlock hookGetCategory(int meta) {
        return EnumSortCategoryBlock.GENERAL;
    }

    // =========================================================================
    // Generic implementations — delegates to the hooks above
    // =========================================================================

    @SuppressWarnings("unchecked")
    private <T extends Enum<T> & IBlockEnum> PropertyEnum<T> property() {
        return (PropertyEnum<T>) getPropertyType();
    }

    @Override
    @Nonnull
    public Item getItemDropped(IBlockState state, @Nonnull Random rand, int fortune) {
        return hookGetItemDropped(state);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return hookDamageDropped(state);
    }

    @Override
    public float getBlockHardness(@Nonnull IBlockState blockState, @Nonnull World worldIn, @Nonnull BlockPos pos) {
        return hookGetBlockHardness(blockState);
    }

    @Override
    public float getExplosionResistance(World world, @Nonnull BlockPos pos, net.minecraft.entity.Entity exploder,
                                        @Nonnull net.minecraft.world.Explosion explosion) {
        return hookGetExplosionResistance(world.getBlockState(pos));
    }

    @Override
    public int getExpDrop(IBlockState state, @Nonnull net.minecraft.world.IBlockAccess world, @Nonnull BlockPos pos, int fortune) {
        return hookGetExpDrop(state);
    }

    @Override
    public boolean isValueable(IBlockState state) {
        return hookIsValueable(state);
    }

    @Override
    public boolean isTerraformable(World world, BlockPos pos) {
        return hookIsTerraformable(world.getBlockState(pos));
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return hookGetCategory(meta);
    }

    // =========================================================================
    // Standard metadata <-> state mapping
    // =========================================================================

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(property(),
            IBlockEnum.byMetadata(getPropertyType().getValueClass(), meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(getPropertyType()).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, property());
    }

    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (IBlockEnum type : IBlockEnum.all(getPropertyType().getValueClass())) {
            list.add(new ItemStack(this, 1, type.getMetadata()));
        }
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target,
                                  @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        return new ItemStack(Item.getItemFromBlock(this), 1, this.getMetaFromState(state));
    }

    // =========================================================================
    // IBlockEnumProvider implementation
    // =========================================================================

    @Override
    public IBlockEnum byMetadata(int meta) {
        return IBlockEnum.byMetadata(getPropertyType().getValueClass(), meta);
    }
}
