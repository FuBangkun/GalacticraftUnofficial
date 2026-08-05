/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import ic2.api.network.INetworkManager;
import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConductor;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkConnection;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.energy.tile.TileCableIC2Sealed;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAluminumWire;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.tile.TileEntityNull;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCText;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class BlockEnclosed extends Block implements IPartialSealableBlock, ITileEntityProvider, IShiftDescription, ISortableBlock {
    public static final PropertyEnum<EnumEnclosedBlockType> TYPE = PropertyEnum.create("type", EnumEnclosedBlockType.class);
    public static Item[] pipeItemsBC = new Item[6];
    public static Block blockPipeBC = null;
    public static Method onBlockNeighbourChangeIC2a = null;
    public static Method onBlockNeighbourChangeIC2b = null;
    private static Class icCableContainerClass;
    private static Class icWireRegClass;
    private static Field icWireRegInstance;
    private static Method icContainerGetMethod;
    private static Constructor icTileCableConstuctor;

    public BlockEnclosed(String assetName) {
        super(Material.CLAY);
        this.setResistance(0.2F);
        this.setHardness(0.4f);
        this.setSoundType(SoundType.STONE);
        this.setTranslationKey(assetName);
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }

    public static void initialiseBC() {
        try {
            if (CompatibilityManager.classBCTransport != null) {
                for (int i = 0; i < 6; i++) {
                    String pipeName = EnumEnclosedBlockType.values()[i + 7].getBCPipeType();
                    pipeItemsBC[i] = (Item) CompatibilityManager.classBCTransport.getField(pipeName).get(null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(@Nonnull CreativeTabs tab, NonNullList<ItemStack> list) {
        list.add(new ItemStack(this, 1, EnumEnclosedBlockType.ALUMINUM_WIRE.getMetadata()));
        list.add(new ItemStack(this, 1, EnumEnclosedBlockType.ALUMINUM_WIRE_HEAVY.getMetadata()));
        list.add(new ItemStack(this, 1, EnumEnclosedBlockType.OXYGEN_PIPE.getMetadata()));

        if (CompatibilityManager.isTELoaded() || GCBlocks.registeringSorted) {
            // par3List.add(new ItemStack(par1, 1, 0));
        }

        if (CompatibilityManager.isIc2Loaded() || GCBlocks.registeringSorted) {
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.IC2_COPPER_CABLE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.IC2_GOLD_CABLE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.IC2_HV_CABLE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.IC2_GLASS_FIBRE_CABLE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.IC2_LV_CABLE.getMetadata()));
        }

        if (CompatibilityManager.isBCraftTransportLoaded() || GCBlocks.registeringSorted) {
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.BC_ITEM_COBBLESTONEPIPE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.BC_ITEM_STONEPIPE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.BC_FLUIDS_COBBLESTONEPIPE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.BC_FLUIDS_STONEPIPE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.BC_POWER_STONEPIPE.getMetadata()));
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.BC_POWER_GOLDPIPE.getMetadata()));
        }

        if (CompatibilityManager.isAppEngLoaded() || GCBlocks.registeringSorted) {
            list.add(new ItemStack(this, 1, EnumEnclosedBlockType.ME_CABLE.getMetadata()));
        }
    }

    @Override
    public int damageDropped(IBlockState state) {
        return state.getBlock().getMetaFromState(state);
    }

    @Override
    public void neighborChanged(IBlockState state, World worldIn, @Nonnull BlockPos pos, @Nonnull Block blockIn, @Nonnull BlockPos fromPos) {
//        int metadata = state.getBlock().getMetaFromState(state);
        EnumEnclosedBlockType type = state.getValue(TYPE);
        final TileEntity tileEntity = worldIn.getTileEntity(pos);

        if (type == EnumEnclosedBlockType.TE_CONDUIT) {
            super.neighborChanged(state, worldIn, pos, blockIn, fromPos);
        } else if (type == EnumEnclosedBlockType.OXYGEN_PIPE) {
            super.neighborChanged(state, worldIn, pos, blockIn, fromPos);

            if (tileEntity instanceof INetworkConnection) {
                ((INetworkConnection) tileEntity).refresh();
            }
        } else if (type.getMetadata() <= 6) {
            super.neighborChanged(state, worldIn, pos, blockIn, fromPos);
            if (CompatibilityManager.isIc2Loaded() && tileEntity != null) {
                try {
                    if (onBlockNeighbourChangeIC2a != null) {
                        onBlockNeighbourChangeIC2a.invoke(tileEntity, blockIn);
                    } else if (onBlockNeighbourChangeIC2b != null) {
                        onBlockNeighbourChangeIC2b.invoke(tileEntity, blockIn, pos);
                    }
                } catch (Exception ignore) {
                }
            }
        } else if (type.getMetadata() <= 12) {
            if (CompatibilityManager.isBCraftTransportLoaded()) {
                if (blockPipeBC != null) {
                    try {
                        blockPipeBC.neighborChanged(state, worldIn, pos, blockIn, fromPos);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return;
                }
            }

            super.neighborChanged(state, worldIn, pos, blockIn, fromPos);
        } else if (type.getMetadata() <= EnumEnclosedBlockType.ME_CABLE.getMetadata()) {
            super.neighborChanged(state, worldIn, pos, blockIn, fromPos);
            if (CompatibilityManager.isAppEngLoaded()) {
//                worldIn.notifyBlockUpdate(pos); TODO
            }
        } else if (type.getMetadata() <= EnumEnclosedBlockType.ALUMINUM_WIRE.getMetadata()) {
            super.neighborChanged(state, worldIn, pos, blockIn, fromPos);
            if (tileEntity instanceof IConductor) {
                ((IConductor) tileEntity).refresh();
            }
        } else if (type.getMetadata() <= EnumEnclosedBlockType.ALUMINUM_WIRE_HEAVY.getMetadata()) {
            super.neighborChanged(state, worldIn, pos, blockIn, fromPos);
            if (tileEntity instanceof IConductor) {
                ((IConductor) tileEntity).refresh();
            }
        }
    }

    @Override
    public TileEntity createNewTileEntity(@Nonnull World world, int metadata) {
        if (metadata == EnumEnclosedBlockType.TE_CONDUIT.getMetadata()) {
            // TODO
        } else if (metadata == EnumEnclosedBlockType.OXYGEN_PIPE.getMetadata()) {
            return new TileEntityFluidPipe();
        } else if (metadata <= 6) {
            if (CompatibilityManager.isIc2Loaded()) {
                try {
                    EnumEnclosedBlockType enclosedType = EnumEnclosedBlockType.byMetadata(metadata);
                    if (CompatibilityManager.isIc2ClassicLoaded()) {
                        if (icCableContainerClass == null) {
                            icCableContainerClass = Class.forName("ic2.core.block.wiring.cables.CableContainer");

                            icWireRegClass = Class.forName("ic2.core.block.wiring.cables.WireRegistry");
                            icWireRegInstance = icWireRegClass.getDeclaredField("instance");
                            icContainerGetMethod = icWireRegClass.getMethod("getContainerFromMeta", int.class);

                            icTileCableConstuctor = CompatibilityManager.classIc2ClassicTileCable.getConstructor(icCableContainerClass);
                        }

                        Object wireRegInstance = icWireRegInstance.get(null);
                        Object container = icContainerGetMethod.invoke(wireRegInstance, enclosedType.icClassicMeta);

                        return (TileEntity) icTileCableConstuctor.newInstance(container);
                    } else {
                        // IndustrialCraft 2 uses enums for types
                        Enum[] enums = (Enum[]) CompatibilityManager.classIC2cableType.getEnumConstants();
                        Enum foundEnum = null;
                        for (Enum e : enums) {
                            if (e.name().equals(enclosedType.getIc2Enum())) {
                                foundEnum = e;
                                break;
                            }
                        }

                        return new TileCableIC2Sealed().setupInsulation(foundEnum, enclosedType.getIc2Insulation());
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        } else if (metadata <= 12) {
            if (CompatibilityManager.isBCraftTransportLoaded()) {
                try {
                    return (TileEntity) CompatibilityManager.classBCTransportPipeTile.getConstructor().newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else if (metadata <= EnumEnclosedBlockType.ME_CABLE.getMetadata()) {
            if (CompatibilityManager.isAppEngLoaded()) {
                try {
                    Class<?> cableBusClass = Class.forName("appeng.tile.networking.TileCableBus");
                    return (TileEntity) cableBusClass.getConstructor().newInstance();
                } catch (Exception e) {
                    Galacticraft.LOGGER.catching(e);
                }
            }
        } else if (metadata <= EnumEnclosedBlockType.ALUMINUM_WIRE.getMetadata()) {
            return new TileEntityAluminumWire(1);
        } else if (metadata <= EnumEnclosedBlockType.ALUMINUM_WIRE_HEAVY.getMetadata()) {
            return new TileEntityAluminumWire(2);
        }

        return new TileEntityNull();
    }

    @Override
    public boolean isSealed(World world, BlockPos pos, EnumFacing direction) {
        return true;
    }

    @Override
    public String getShiftDescription(int meta) {
        return GCText.translate(this.getTranslationKey() + ".description");
    }

    @Override
    public boolean showDescription(int meta) {
        return true;
    }

    @Override
    public void onBlockPlacedBy(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull EntityLivingBase placer, ItemStack stack) {
        int metadata = stack.getItemDamage();
        if (metadata >= EnumEnclosedBlockType.BC_ITEM_STONEPIPE.getMetadata() && metadata <= EnumEnclosedBlockType.BC_POWER_GOLDPIPE.getMetadata()) {
            try {
                TileEntity tile = worldIn.getTileEntity(pos);
                if (CompatibilityManager.classBCTransportPipeTile.isInstance(tile)) {
                    Method m = CompatibilityManager.classBCTransportPipeTile.getMethod("onPlacedBy", EntityLivingBase.class, ItemStack.class);
                    m.invoke(tile, placer, new ItemStack(pipeItemsBC[metadata - 7]));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (!worldIn.isRemote && metadata <= EnumEnclosedBlockType.IC2_LV_CABLE.getMetadata() && metadata != EnumEnclosedBlockType.OXYGEN_PIPE.getMetadata()
                && metadata != EnumEnclosedBlockType.TE_CONDUIT.getMetadata() && CompatibilityManager.isIc2Loaded()) {
            TileEntity te = worldIn.getTileEntity(pos);
            if (te != null) {
                try {
                    Object network = CompatibilityManager.fieldIC2networkManager.get(null);
                    if (CompatibilityManager.isIc2ClassicLoaded()) {
                        Method get = network.getClass().getMethod("get");
                        Object manager = get.invoke(network);
                        Method sendMethod = CompatibilityManager.classIc2ClassicNetworkManager.getMethod("sendInitialData", EntityPlayerMP.class, TileEntity.class);
                        sendMethod.invoke(manager, placer, te);
                    } else {
                        INetworkManager manager;
                        Method get = network.getClass().getMethod("get", boolean.class);
                        manager = (INetworkManager) get.invoke(network, true);
                        if (manager != null) {
                            manager.sendInitialData(te);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        EnumEnclosedBlockType type = EnumEnclosedBlockType.byMetadata(meta);
        return this.getDefaultState().withProperty(TYPE, type);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(TYPE).getMetadata();
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.TRANSMITTER;
    }

    @Override
    @Nonnull
    public ItemStack getPickBlock(@Nonnull IBlockState state, @Nonnull RayTraceResult target, @Nonnull World world, @Nonnull BlockPos pos, @Nonnull EntityPlayer player) {
        return new ItemStack(Item.getItemFromBlock(this), 1, this.getMetaFromState(state));
    }

    public enum EnumEnclosedBlockType implements IBlockEnum {

        IC2_HV_CABLE(0, "iron", 2, 7, "enclosed_hv_cable"),
        OXYGEN_PIPE(1, "enclosed_fluid_pipe"),
        IC2_COPPER_CABLE(2, "copper", 1, 1, "enclosed_copper_cable"),
        IC2_GOLD_CABLE(3, "gold", 2, 4, "enclosed_gold_cable"),
        TE_CONDUIT(4, "enclosed_te_conduit"),
        IC2_GLASS_FIBRE_CABLE(5, "glass", 0, 9, "enclosed_glass_fibre_cable"),
        IC2_LV_CABLE(6, "tin", 1, 10, "enclosed_lv_cable"),
        BC_ITEM_STONEPIPE(7, "pipeItemStone", "enclosed_pipe_items_stone"),
        BC_ITEM_COBBLESTONEPIPE(8, "pipeItemCobble", "enclosed_pipe_items_cobblestone"),
        BC_FLUIDS_STONEPIPE(9, "pipeFluidStone", "enclosed_pipe_fluids_stone"),
        BC_FLUIDS_COBBLESTONEPIPE(10, "pipeFluidCobble", "enclosed_pipe_fluids_cobblestone"),
        BC_POWER_STONEPIPE(11, "pipePowerStone", "enclosed_pipe_power_stone"),
        BC_POWER_GOLDPIPE(12, "pipePowerGold", "enclosed_pipe_power_gold"),
        ME_CABLE(13, "enclosed_me_cable"),
        ALUMINUM_WIRE(14, "enclosed_aluminum_wire"),
        ALUMINUM_WIRE_HEAVY(15, "enclosed_heavy_aluminum_wire");

        private final static EnumEnclosedBlockType[] VALUES = values();

        private final int meta;
        private final String name;
        @Getter
        private final String ic2Enum;
        @Getter
        private final int ic2Insulation;
        private final int icClassicMeta;
        private final String bcPipeType;

        EnumEnclosedBlockType(int meta, String bcPipeType, String name) {
            this(meta, null, -1, -1, bcPipeType, name);
        }

        EnumEnclosedBlockType(int meta, String name) {
            this(meta, null, -1, -1, null, name);
        }

        EnumEnclosedBlockType(int meta, String ic2Enum, int ic2Insulation, int icClassicMeta, String name) {
            this(meta, ic2Enum, ic2Insulation, icClassicMeta, null, name);
        }

        EnumEnclosedBlockType(int meta, String ic2Enum, int ic2Insulation, int icClassicMeta, String bcPipeType, String name) {
            this.meta = meta;
            this.ic2Enum = ic2Enum;
            this.ic2Insulation = ic2Insulation;
            this.icClassicMeta = icClassicMeta;
            this.bcPipeType = bcPipeType;
            this.name = name;
        }

        @Override
        public int getMetadata() {
            return this.meta;
        }

        public static EnumEnclosedBlockType byMetadata(int meta) {
            return VALUES[meta % VALUES.length];
        }

        public String getBCPipeType() {
            return bcPipeType;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }
}
