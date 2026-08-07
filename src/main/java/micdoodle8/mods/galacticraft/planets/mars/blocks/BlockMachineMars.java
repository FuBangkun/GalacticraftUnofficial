/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import micdoodle8.mods.galacticraft.core.util.WorldUtilMisc;
import micdoodle8.mods.galacticraft.core.world.IChunkLoader;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityTerraformer;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Type;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;
import java.util.function.Supplier;

public class BlockMachineMars extends BlockMachineBase implements IPartialSealableBlock {
    public static final PropertyEnum<EnumMachineType> TYPE = PropertyEnum.create("type", EnumMachineType.class);

    public BlockMachineMars(String assetName) {
        super(assetName);
        this.setHardness(1.8F);
    }

    @Override
    protected void initialiseTypes() {
        this.types = EnumMachineType.VALUES;
        this.typeBase = EnumMachineType.VALUES[0];
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        final TileEntity tile = worldIn.getTileEntity(pos);
        if (tile instanceof IMultiBlock multiBlock) {
            multiBlock.onDestroy(tile);
        }
        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public void onBlockPlacedBy(World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state, EntityLivingBase placer, @Nonnull ItemStack stack) {
        super.onBlockPlacedBy(worldIn, pos, state, placer, stack);

        switch (state.getValue(TYPE)) {
            case CRYOGENIC_CHAMBER -> BlockMulti.onPlacement(worldIn, pos, placer, this);
            case LAUNCH_CONTROLLER -> {
                WorldUtilMisc.markAdjacentPadForUpdate(worldIn, pos);
                TileEntity tile = worldIn.getTileEntity(pos);
                if (tile instanceof IChunkLoader chunkLoader && !worldIn.isRemote
                    && ConfigManagerMars.general.launchControllerChunkLoad && placer instanceof EntityPlayer) {
                    chunkLoader.setOwnerName(placer.getName());
                    chunkLoader.onTicketLoaded(
                        ForgeChunkManager.requestTicket(Galacticraft.instance, tile.getWorld(), Type.NORMAL), true);
                } else if (tile instanceof TileEntityLaunchController controller && placer instanceof EntityPlayer) {
                    controller.setOwnerName(placer.getName());
                }
            }
            default -> { /* no-op */ }
        }
    }

    @Override
    public boolean onMachineActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                      EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {
        if (state.getValue(TYPE) == EnumMachineType.CRYOGENIC_CHAMBER) {
            ((IMultiBlock) worldIn.getTileEntity(pos)).onActivated(playerIn);
        } else {
            playerIn.openGui(Galacticraft.instance, PlanetsGuiIds.MACHINE_MARS, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public boolean isOpaqueCube(@Nonnull IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(@Nonnull IBlockState state) {
        return false;
    }

    @Override
    @Nonnull
    public BlockFaceShape getBlockFaceShape(@Nonnull IBlockAccess worldIn, IBlockState state, @Nonnull BlockPos pos, @Nonnull EnumFacing face) {
        return state.getValue(TYPE) == EnumMachineType.CRYOGENIC_CHAMBER
            ? BlockFaceShape.UNDEFINED : BlockFaceShape.SOLID;
    }

    @Override
    public boolean removedByPlayer(@Nonnull IBlockState state, @Nonnull World world, @Nonnull BlockPos pos,
                                   @Nonnull EntityPlayer player, boolean willHarvest) {
        if (state.getValue(TYPE) == EnumMachineType.LAUNCH_CONTROLLER) {
            WorldUtilMisc.markAdjacentPadForUpdate(world, pos);
        }
        return super.removedByPlayer(state, world, pos, player, willHarvest);
    }

    public ItemStack getTerraformer() {
        return new ItemStack(this, 1, EnumMachineType.TERRAFORMER.getMetadata());
    }

    public ItemStack getChamber() {
        return new ItemStack(this, 1, EnumMachineType.CRYOGENIC_CHAMBER.getMetadata());
    }

    public ItemStack getLaunchController() {
        return new ItemStack(this, 1, EnumMachineType.LAUNCH_CONTROLLER.getMetadata());
    }

    // --- Cryogenic chamber acts as a bed ---

    @Override
    public boolean isBed(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, Entity player) {
        return state.getValue(TYPE) == EnumMachineType.CRYOGENIC_CHAMBER;
    }

    @Override
    public BlockPos getBedSpawnPosition(@Nonnull IBlockState state, @Nonnull IBlockAccess world, BlockPos pos, EntityPlayer player) {
        return pos.up();
    }

    @Override
    public void setBedOccupied(IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player, boolean occupied) {
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityCryogenicChamber chamber) {
            chamber.isOccupied = occupied;
        }
    }

    @Override
    @Nonnull
    public EnumFacing getBedDirection(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) {
        return state.getValue(FACING);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(@Nonnull IBlockState blockState, @Nonnull IBlockAccess blockAccess,
                                        @Nonnull BlockPos pos, @Nonnull EnumFacing side) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, @Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull Random rand) {
        if (state.getValue(TYPE) == EnumMachineType.CRYOGENIC_CHAMBER) {
            GalacticraftPlanets.spawnParticle("cryoFreeze",
                new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY(), pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, 0.05 + rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze",
                new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY(), pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, 0.05 + rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze",
                new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY(), pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, 0.05 + rand.nextDouble() * 0.01, 0.0));

            GalacticraftPlanets.spawnParticle("cryoFreeze",
                new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY() + 2.9F, pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, -0.05 - rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze",
                new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY() + 2.9F, pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, -0.05 - rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze",
                new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY() + 2.9F, pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, -0.05 - rand.nextDouble() * 0.01, 0.0));
        }
    }

    @Override
    public boolean isSealed(World world, BlockPos pos, EnumFacing direction) {
        return world.getBlockState(pos).getValue(TYPE) != EnumMachineType.CRYOGENIC_CHAMBER;
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing enumfacing = EnumFacing.byHorizontalIndex(meta % 4);
        EnumMachineType type = (EnumMachineType) typeBase.fromMetadata(meta);
        return this.getDefaultState().withProperty(FACING, enumfacing).withProperty(TYPE, type);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() + state.getValue(TYPE).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, TYPE);
    }

    public enum EnumMachineType implements EnumMachineBase<EnumMachineType>, IStringSerializable {

        TERRAFORMER(0, "terraformer", TileEntityTerraformer::new, "tile.terraformer.description", "tile.mars_machine.0"),
        CRYOGENIC_CHAMBER(4, "cryogenic_chamber", TileEntityCryogenicChamber::new, "tile.cryo_chamber.description", "tile.mars_machine.1"),
        LAUNCH_CONTROLLER(8, "launch_controller", TileEntityLaunchController::new, "tile.launch_controller.description", "tile.mars_machine.2");

        public static final EnumMachineType[] VALUES = values();

        private final int meta;
        private final String name;
        private final Supplier<TileEntity> tileSupplier;
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineType(int meta, String name, Supplier<TileEntity> tileSupplier, String key, String blockName) {
            this.meta = meta;
            this.name = name;
            this.tileSupplier = tileSupplier;
            this.shiftDescriptionKey = key;
            this.blockName = blockName;
        }

        @Override
        public int getMetadata() {
            return this.meta;
        }

        @Override
        public EnumMachineType fromMetadata(int meta) {
            return switch ((meta / 4) % VALUES.length) {
                case 0 -> TERRAFORMER;
                case 1 -> CRYOGENIC_CHAMBER;
                case 2 -> LAUNCH_CONTROLLER;
                default -> VALUES[0];
            };
        }

        @Override
        @Nonnull
        public String getName() {
            return this.name;
        }

        @Override
        public TileEntity tileConstructor() {
            return this.tileSupplier.get();
        }

        @Override
        public String getShiftDescriptionKey() {
            return this.shiftDescriptionKey;
        }

        @Override
        public String getTranslationKey() {
            return this.blockName;
        }
    }
}
