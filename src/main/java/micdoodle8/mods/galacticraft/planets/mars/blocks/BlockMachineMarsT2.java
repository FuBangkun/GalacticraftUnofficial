/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.planets.PlanetsGuiIds;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityElectrolyzer;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityGasLiquefier;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityMethaneSynthesizer;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;
import java.util.function.Supplier;

public class BlockMachineMarsT2 extends BlockMachineBase {
    public static final PropertyEnum<EnumMachineType> TYPE = PropertyEnum.create("type", EnumMachineType.class);

    // Constant empty array to prevent unnecessary heap allocations during particle rendering
    private static final Object[] EMPTY_OBJECT_ARRAY = new Object[0];

    public BlockMachineMarsT2(String assetName) {
        super(assetName);
    }

    @Override
    protected void initialiseTypes() {
        this.types = EnumMachineType.VALUES;
        this.typeBase = EnumMachineType.VALUES[0];
    }

    /**
     * Called when the block is right-clicked by the player
     */
    @Override
    public boolean onMachineActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {
        playerIn.openGui(Galacticraft.instance, PlanetsGuiIds.MACHINE_MARS, worldIn, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        int metadata = this.getMetaFromState(state) & BlockMachineBase.METADATA_MASK;
        return new ItemStack(this, 1, metadata);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(@Nonnull IBlockState stateIn, World worldIn, @Nonnull BlockPos pos, @Nonnull Random rand) {
        final TileEntity te = worldIn.getTileEntity(pos);

        // Pattern matching for instanceof simplifies type check and casting
        if (te instanceof TileEntityGasLiquefier tileEntity && tileEntity.processTicks > 0) {
            final float x = pos.getX() + 0.5F;
            final float y = pos.getY() + 0.8F + 0.05F * rand.nextInt(3);
            final float z = pos.getZ() + 0.5F;

            for (float i = -0.41F + 0.16F * rand.nextFloat(); i < 0.5F; i += 0.167F) {
                if (rand.nextInt(3) == 0) {
                    Galacticraft.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x + i, y, z - 0.41F), new Vector3(0.0D, -0.015D, -0.0015D), EMPTY_OBJECT_ARRAY);
                }
                if (rand.nextInt(3) == 0) {
                    Galacticraft.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x + i, y, z + 0.537F), new Vector3(0.0D, -0.015D, 0.0015D), EMPTY_OBJECT_ARRAY);
                }
                if (rand.nextInt(3) == 0) {
                    Galacticraft.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x - 0.41F, y, z + i), new Vector3(-0.0015D, -0.015D, 0.0D), EMPTY_OBJECT_ARRAY);
                }
                if (rand.nextInt(3) == 0) {
                    Galacticraft.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x + 0.537F, y, z + i), new Vector3(0.0015D, -0.015D, 0.0D), EMPTY_OBJECT_ARRAY);
                }
            }
        }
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
        GAS_LIQUEFIER(0, "gas_liquefier", TileEntityGasLiquefier::new, "tile.gas_liquefier.description", "tile.mars_machine.4"),
        METHANE_SYNTHESIZER(4, "methane_synthesizer", TileEntityMethaneSynthesizer::new, "tile.methane_synthesizer.description", "tile.mars_machine.5"),
        ELECTROLYZER(8, "electrolyzer", TileEntityElectrolyzer::new, "tile.electrolyzer.description", "tile.mars_machine.6");

        // Cached array constant following Java standard conventions
        public static final EnumMachineType[] VALUES = values();

        private final int meta;
        private final String name;
        private final Supplier<TileEntity> tileSupplier; // Standard JDK Supplier interface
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
                case 0 -> GAS_LIQUEFIER;
                case 1 -> METHANE_SYNTHESIZER;
                case 2 -> ELECTROLYZER;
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