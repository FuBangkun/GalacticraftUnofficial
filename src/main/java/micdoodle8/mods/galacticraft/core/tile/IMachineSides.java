/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import lombok.Getter;
import micdoodle8.mods.galacticraft.api.tile.ITileClientUpdates;
import micdoodle8.mods.galacticraft.core.tile.IMachineSidesProperties.MachineSidesModel;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;
import java.util.List;

/**
 * Used as a common interface for any TileEntity with configurable power, pipe, etc. sides.
 */
public interface IMachineSides extends ITileClientUpdates {

    /**
     * Call this from a Block's getActualState() method
     */
    static IBlockState addPropertyForTile(IBlockState state, TileEntity tile, IMachineSidesProperties renderType, PropertyEnum<MachineSidesModel> key) {
        MachineSidesModel model = (tile instanceof IMachineSides tileSides)
                ? tileSides.buildBlockStateProperty()
                : renderType.getDefault();
        return state.withProperty(key, model);
    }

    EnumFacing byIndex();

    default EnumFacing getElectricInputDirection() { return null; }
    default EnumFacing getElectricOutputDirection() { return null; }
    default EnumFacing getPipeInputDirection() { return null; }
    default EnumFacing getPipeOutputDirection() { return null; }
    default EnumFacing getCustomDirection() { return null; }

    default boolean setSide(MachineSide sideToSet, Face newSide) {
        if (this.getConfigurationType() == IMachineSidesProperties.NOT_CONFIGURABLE) {
            return false;
        }

        for (MachineSidePack msp : this.getAllMachineSides()) {
            if (msp.test(sideToSet)) {
                msp.set(newSide);
                return true;
            }
        }
        return false;
    }

    default boolean setSide(int index, Face newSide) {
        if (this.getConfigurationType() == IMachineSidesProperties.NOT_CONFIGURABLE) {
            return false;
        }

        MachineSidePack[] msps = this.getAllMachineSides();
        if (index >= 0 && index < msps.length) {
            msps[index].set(newSide);
            return true;
        }
        return false;
    }

    default Face getSide(int index) {
        MachineSidePack[] msps = this.getAllMachineSides();
        return (index >= 0 && index < msps.length) ? msps[index].get() : Face.NOT_CONFIGURABLE;
    }

    default Face getSide(MachineSide sideToGet) {
        for (MachineSidePack msp : this.getAllMachineSides()) {
            if (msp.test(sideToGet)) {
                return msp.get();
            }
        }
        return Face.NOT_CONFIGURABLE;
    }

    default Face getAllowedSide(int index) {
        Face test = this.getSide(index);
        for (Face face : this.allowableFaces()) {
            if (face == test) {
                return test;
            }
        }
        return this.listDefaultFaces()[index];
    }

    default boolean isValidForSide(MachineSide sideToSet, Face newSide) {
        for (MachineSidePack msp : this.getAllMachineSides()) {
            if (msp.test(sideToSet)) {
                return Arrays.asList(this.allowableFaces()).contains(newSide);
            }
        }
        return false;
    }

    private MachineSide textureTypeForFace(Face targetFace, MachineSide defaultFallback) {
        for (MachineSidePack msp : this.getAllMachineSides()) {
            if (msp.get() == targetFace) {
                return msp.getRenderType();
            }
        }
        return defaultFallback;
    }

    default MachineSide textureTypeLeft()  { return textureTypeForFace(Face.LEFT, MachineSide.PLAIN); }
    default MachineSide textureTypeRight() { return textureTypeForFace(Face.RIGHT, MachineSide.PLAIN); }
    default MachineSide textureTypeRear()  { return textureTypeForFace(Face.REAR, MachineSide.PLAIN); }
    default MachineSide textureTypeTop()   { return textureTypeForFace(Face.TOP, MachineSide.TOP); }
    default MachineSide textureTypeBase()  { return textureTypeForFace(Face.BOTTOM, MachineSide.BASE); }

    default MachineSidesModel buildBlockStateProperty() {
        int length = listConfigurableSides().length;
        return (length == 1)
                ? IMachineSidesProperties.getModelForOneFace(this.getAllowedSide(0)).validFor(getConfigurationType())
                : IMachineSidesProperties.getModelForTwoFaces(this.getAllowedSide(0), this.getAllowedSide(1)).validFor(getConfigurationType());
    }

    /**
     * For testing purposes - Sneak Wrench to activate this
     */
    default void nextSideConfiguration(TileEntity te) {
        if (this.getConfigurationType() == IMachineSidesProperties.NOT_CONFIGURABLE) {
            return;
        }

        int length = listConfigurableSides().length;
        switch (length) {
            case 1 -> this.setSide(0, this.getSide(0).next());
            case 2 -> {
                Face leadingSide = this.getSide(0);
                if (this.getSide(1) != leadingSide.next()) {
                    this.setSide(1, leadingSide.prior());
                    this.setSide(0, leadingSide.next());
                } else {
                    this.setSide(1, leadingSide.prior());
                }
            }
            default -> {}
        }

        if (te instanceof TileEntity tile) {
            var world = tile.getWorld();
            var pos = tile.getPos();
            if (world.isRemote) {
                world.markBlockRangeForRenderUpdate(pos, pos);
            } else {
                this.updateAllInDimension();
            }
        }
    }

    MachineSide[] listConfigurableSides();

    Face[] listDefaultFaces();

    default Face[] allowableFaces() {
        return this.getConfigurationType().allowableFaces();
    }

    IMachineSidesProperties getConfigurationType();

    default void initialiseSides() {
        int length = listConfigurableSides().length;
        this.setupMachineSides(length);
        MachineSidePack[] msps = this.getAllMachineSides();
        for (int i = 0; i < length; i++) {
            msps[i] = new MachineSidePack(listConfigurableSides()[i], listDefaultFaces()[i]);
        }
    }

    MachineSidePack[] getAllMachineSides();

    void setupMachineSides(int length);

    default void addMachineSidesToNBT(NBTTagCompound compound) {
        NBTTagList tagList = new NBTTagList();
        for (MachineSidePack msp : this.getAllMachineSides()) {
            NBTTagCompound tag = new NBTTagCompound();
            msp.writeToNBT(tag);
            tagList.appendTag(tag);
        }
        compound.setTag("macsides", tagList);
    }

    default void readMachineSidesFromNBT(NBTTagCompound compound) {
        NBTTagList tagList = compound.getTagList("macsides", 10);
        MachineSidePack[] msps = this.getAllMachineSides();
        if (tagList.tagCount() == msps.length) {
            for (int i = 0; i < tagList.tagCount(); ++i) {
                msps[i].readFromNBT(tagList.getCompoundTagAt(i));
            }
        }
    }

    @Override
    default void buildDataPacket(int[] data) {
        MachineSidePack[] msps = this.getAllMachineSides();
        for (int i = 0; i < msps.length; ++i) {
            data[i] = msps[i].get().ordinal();
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    default void updateClient(List<Object> data) {
        MachineSidePack[] msps = this.getAllMachineSides();
        for (int i = 0; i < msps.length; ++i) {
            if (data.get(i + 1) instanceof Integer faceOrdinal) {
                msps[i].set(faceOrdinal);
            }
        }
        if (this instanceof TileEntity tileEntity && tileEntity.getWorld() != null) {
            BlockPos pos = tileEntity.getPos();
            tileEntity.getWorld().markBlockRangeForRenderUpdate(pos, pos);
        }
    }

    /**
     * The different sides which a MachineSide (e.g. electric input) can be set
     * to. These are relative to the front of the machine (looking at the
     * machine from the normal front).
     */
    enum Face {
        LEFT("l", 2, 1),
        RIGHT("r", 0, 2),
        REAR("b", 1, 0),
        TOP("u", 4, 4),
        BOTTOM("d", 3, 3),
        NOT_SET("n", 5, 5),
        NOT_CONFIGURABLE("fail", 6, 6);

        public static final Face[] HORIZONTALS = { LEFT, REAR, RIGHT };
        public static final Face[] ALL_AVAILABLE = { LEFT, REAR, RIGHT, TOP, BOTTOM };
        public static final Face[] VALUES = values();

        @Getter
        private final String name;
        private final int next;
        private final int prior;

        Face(String newName, int theNext, int thePrior) {
            this.name = newName;
            this.next = theNext;
            this.prior = thePrior;
        }

        public Face next() {
            return VALUES[this.next];
        }

        public Face prior() {
            return VALUES[this.prior];
        }
    }

    enum MachineSide {
        FRONT, REARDECO, PLAIN, TOP, BASE, ELECTRIC_IN, ELECTRIC_OUT, PIPE_IN, PIPE_OUT, CUSTOM
    }

    /**
     * A container object for Machine Sides settings This should be implemented
     * in an array by each TileEntity
     *
     */
    class MachineSidePack {
        private final MachineSide theSide;
        private Face currentFace;

        public MachineSidePack(MachineSide type, Face defaultFace) {
            assert type != null : "MachineSide cannot be null";
            this.theSide = type;
            this.set(defaultFace);
        }

        public void writeToNBT(NBTTagCompound tag) {
            tag.setInteger("ts", this.theSide.ordinal());
            tag.setInteger("cf", this.currentFace.ordinal());
        }

        public void readFromNBT(NBTTagCompound tag) {
            if (tag.hasKey("ts") && tag.hasKey("cf")) {
                int ts = tag.getInteger("ts");
                int cf = tag.getInteger("cf");
                if (ts == this.theSide.ordinal() && cf >= 0 && cf < Face.VALUES.length) {
                    this.currentFace = Face.VALUES[cf];
                }
            }
        }

        public void set(Face face) {
            this.currentFace = (face == null) ? Face.NOT_SET : face;
        }

        public void set(int index) {
            if (index >= 0 && index < Face.VALUES.length) {
                this.currentFace = Face.VALUES[index];
            }
        }

        public Face get() {
            return this.currentFace;
        }

        public MachineSide getRenderType() {
            return this.theSide;
        }

        public boolean test(MachineSide type) {
            return this.theSide == type;
        }
    }
}