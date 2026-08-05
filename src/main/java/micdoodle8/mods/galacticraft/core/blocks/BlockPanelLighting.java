/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import jakarta.annotation.Nonnull;
import lombok.Getter;
import micdoodle8.mods.galacticraft.api.item.IPaintable;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPanelLight;
import micdoodle8.mods.galacticraft.core.util.*;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.util.GCText;

public class BlockPanelLighting extends BlockAdvancedTile implements ISortableBlock, IShiftDescription, IPaintable {
    public static final PropertyEnum<PanelType> TYPE = PropertyEnum.create("type", PanelType.class);
    public static final PropertyObject<IBlockState> BASE_STATE = new PropertyObject<>("held_state", IBlockState.class);
    public static final int PANELTYPES_LENGTH = PanelType.values().length;
    private static final IBlockState[] superState = new IBlockState[PANELTYPES_LENGTH]; // -
    public static int color = 0xf0f0e0;

    public BlockPanelLighting(String assetName) {
        super(Material.IRON);
        this.setHardness(1.0F);
        this.setSoundType(SoundType.METAL);
        this.setTranslationKey(assetName);
        this.setDefaultState(this.blockState.getBaseState());
        this.setCreativeTab(Galacticraft.galacticraftBlocksTab);
    }
    // only
    // used
    // clientSide

    @SideOnly(value = Side.CLIENT)
    public static void updateClient(int type, IBlockState state) {
        if (type >= PANELTYPES_LENGTH) {
            type = 0;
        }
        superState[type] = state;
    }

    @SideOnly(value = Side.CLIENT)
    public static void updateClient(List<Object> data) {
        IBlockState state;
        for (int i = 0; i < PANELTYPES_LENGTH; i++) {
            state = TileEntityPanelLight.readBlockState((String) data.get(i + i + 1), (Integer) data.get(i + i + 2));
            if (state.getBlock() == Blocks.AIR) {
                state = null;
            }
            superState[i] = state;
        }
        color = (Integer) data.get(2 * PANELTYPES_LENGTH + 1);
    }

    public static void getNetworkedData(Object[] result, IBlockState[] panel_lighting) {
        // IF CHANGING THIS, MAKE SURE TO CHANGE DEFINITION OF
        // PacketSimple.C_UPDATE_STATS
        Block block;
        IBlockState bs;
        for (int i = 0; i < PANELTYPES_LENGTH; i++) {
            bs = panel_lighting[i];
            if (bs == null) {
                bs = Blocks.AIR.getDefaultState();
            }
            block = bs.getBlock();
            result[i + i + 1] = Block.REGISTRY.getNameForObject(block).toString();
            result[i + i + 2] = block.getMetaFromState(bs);
        }
    }

    @Override
    @Nonnull
    protected BlockStateContainer createBlockState() {
        return new ExtendedBlockState(this, new IProperty[]
                {TYPE}, new IUnlistedProperty[]
                {BASE_STATE});
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (int i = 0; i < PANELTYPES_LENGTH; i++) {
            list.add(new ItemStack(this, 1, i));
        }
    }

    @Override
    public int damageDropped(@Nonnull IBlockState state) {
        return this.getMetaFromState(state);
    }

    @Override
    @Nonnull
    public List<ItemStack> getDrops(@Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull IBlockState state, int fortune) {
        ArrayList<ItemStack> result = new ArrayList<>();
        result.add(new ItemStack(this.getItemDropped(state, null, fortune), 1, this.getMetaFromState(state)));
        return result;
    }

    @Override
    @Nonnull
    public IBlockState getStateForPlacement(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull EnumFacing facing, float hitX, float hitY, float hitZ, int damage, @Nonnull EntityLivingBase placer) {
        return this.getStateFromMeta(damage);
    }

    @Override
    public void onBlockPlacedBy(@Nonnull World worldIn, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull EntityLivingBase placer, ItemStack stack) {
        int damage = stack.getItemDamage();
        if (damage >= PANELTYPES_LENGTH) {
            damage = 0;
        }
        TileEntity tile = worldIn.getTileEntity(pos);
        if (tile instanceof TileEntityPanelLight && placer instanceof EntityPlayer) {
            state.getBlock();
            ((TileEntityPanelLight) tile).initialise(damage, EnumFacing.getDirectionFromEntityLiving(pos, placer), (EntityPlayer) placer, worldIn.isRemote,
                    superState[damage]);
        }
    }

    @Override
    public boolean onUseWrench(World world, BlockPos pos, EntityPlayer entityPlayer, EnumHand hand, ItemStack heldItem, EnumFacing side, float hitX, float hitY, float hitZ) {
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEntityPanelLight tilegood)) {
            return false;
        }
        IBlockState bs = world.getBlockState(pos);
        if (!(bs.getBlock() instanceof BlockPanelLighting)) {
            return false;
        }
        PanelType type = bs.getValue(BlockPanelLighting.TYPE);
        int metadata = tilegood.meta;
        if (metadata < 8 && (type == PanelType.LINEAR || type == PanelType.SF) || metadata < 24 && type == PanelType.SFDIAG) {
            tilegood.meta += 8;
            return true;
        }

        int metaDir = ((metadata & 7) + 1) % 6;
        // DOWN->UP->NORTH->*EAST*->*SOUTH*->WEST
        // 0->1 1->2 2->5 3->4 4->0 5->3
        if (metaDir == 3) // after north
        {
            metaDir = 5;
        } else if (metaDir == 0) {
            metaDir = 3;
        } else if (metaDir == 5) {
            metaDir = 0;
        }

        tilegood.meta = metaDir;
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityPanelLight();
    }

    @Override
    public String getShiftDescription(int meta) {
        return GCText.translate("tile.panel_lighting.description");
    }

    @Override
    public boolean showDescription(int meta) {
        return true;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta) {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public boolean canRenderInLayer(@Nonnull IBlockState state, @Nonnull BlockRenderLayer layer) {
        return true;
    }

    @Override
    @Nonnull
    public EnumBlockRenderType getRenderType(@Nonnull IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    @Nonnull
    public IBlockState getStateFromMeta(int meta) {
        if (meta >= PANELTYPES_LENGTH) {
            meta = 0;
        }
        return this.getDefaultState().withProperty(TYPE, PanelType.values()[meta]);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BlockPanelLighting.TYPE).ordinal();
    }

    @Override
    @Nonnull
    public IBlockState getExtendedState(@Nonnull IBlockState state, IBlockAccess world, @Nonnull BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityPanelLight) {
            state = ((IExtendedBlockState) state).withProperty(BASE_STATE, ((TileEntityPanelLight) tile).getBaseBlock());
        }

        return state;
    }

    @Override
    public int getLightValue(IBlockState bs, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) {
        if (!(bs.getBlock() instanceof BlockPanelLighting)) {
            return 0;
        }
        if (world instanceof World && RedstoneUtil.isBlockReceivingRedstone((World) world, pos)) {
            return 0;
        }
        return bs.getValue(BlockPanelLighting.TYPE).getLight();
    }

    @Override
    public void neighborChanged(@Nonnull IBlockState state, World worldIn, @Nonnull BlockPos pos, @Nonnull Block blockIn, @Nonnull BlockPos fromPos) {
        worldIn.checkLightFor(EnumSkyBlock.BLOCK, pos);
    }

    @Override
    public int setColor(int color, EntityPlayer p, Side side) {
        if (side == Side.CLIENT) {
            BlockPanelLighting.color = ColorUtil.lighten(ColorUtil.lightenFully(color, 255), 0.1F);
        } else {
            GCPlayerStats stats = GCPlayerStats.get(p);
            stats.setPanelLightingColor(color);
        }
        return 1;
    }

    public enum PanelType implements IBlockEnum {

        SQUARE(0, "panel_lighting", 11),
        SPOTS(1, "panel_lighting_1", 7),
        LINEAR(2, "panel_lighting_2", 9),
        SF(3, "panel_lighting_3", 2),
        SFDIAG(4, "panel_lighting_4", 2);

        private final int meta;
        private final String name;
        @Getter
        private final int light;

        PanelType(int meta, String name, int lightValue) {
            this.meta = meta;
            this.name = name;
            this.light = lightValue;
        }

        @Override
        public int getMetadata() {
            return this.meta;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }
}
