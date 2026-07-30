/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;

/**
 * An advanced block class that is to be extended for wrenching capabilities.
 */
public abstract class BlockTileGC extends BlockAdvanced implements ITileEntityProvider {
    public BlockTileGC(Material material) {
        super(material);
        this.hasTileEntity = true;
    }

    /**
     * Ejects contained items into the world, and notifies neighbors of an update.
     */
    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        if (worldIn.getTileEntity(pos) instanceof IInventory inventory) {
            InventoryHelper.dropInventoryItems(worldIn, pos, inventory);
        }
        super.breakBlock(worldIn, pos, state);
    }

    /**
     * Called when the block receives a BlockEvent.
     */
    @Override
    public boolean eventReceived(@Nonnull IBlockState state, @Nonnull World worldIn, @Nonnull BlockPos pos, int eventID, int eventParam) {
        super.eventReceived(state, worldIn, pos, eventID, eventParam);

        return Optional.ofNullable(worldIn.getTileEntity(pos)).map(tile -> tile.receiveClientEvent(eventID, eventParam)).orElse(false);
    }

    /**
     * Returns the TileEntity used by this block.
     * Note: Subclasses overriding createTileEntity(World, IBlockState) should use metadata-sensitive variants.
     */
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return null;
    }
}