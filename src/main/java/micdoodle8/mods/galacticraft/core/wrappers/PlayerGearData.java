/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import java.util.Arrays;
import java.util.Objects;

public class PlayerGearData {
    private final EntityPlayer player;
    private final int[] thermalPadding;

    private int mask;
    private int gear;
    private int leftTank;
    private int rightTank;
    private ResourceLocation parachute;
    private int frequencyModule;
    private int shieldController;

    public PlayerGearData(EntityPlayer player) {
        this.player = Objects.requireNonNull(player, "Player cannot be null");
        this.mask = GCPlayerHandler.GEAR_NOT_PRESENT;
        this.gear = GCPlayerHandler.GEAR_NOT_PRESENT;
        this.leftTank = GCPlayerHandler.GEAR_NOT_PRESENT;
        this.rightTank = GCPlayerHandler.GEAR_NOT_PRESENT;
        this.frequencyModule = GCPlayerHandler.GEAR_NOT_PRESENT;
        this.shieldController = GCPlayerHandler.GEAR_NOT_PRESENT;

        this.thermalPadding = new int[4];
        Arrays.fill(this.thermalPadding, GCPlayerHandler.GEAR_NOT_PRESENT);
    }

    /**
     * 全量构造函数（网络同步解包使用）
     */
    public PlayerGearData(EntityPlayer player, int mask, int gear, int leftTank, int rightTank, int frequencyModule, int[] thermalPadding) {
        this.player = Objects.requireNonNull(player, "Player cannot be null");
        this.mask = mask;
        this.gear = gear;
        this.leftTank = leftTank;
        this.rightTank = rightTank;
        this.frequencyModule = frequencyModule;
        this.shieldController = GCPlayerHandler.GEAR_NOT_PRESENT;

        if (thermalPadding != null && thermalPadding.length == 4) {
            this.thermalPadding = thermalPadding.clone();
        } else {
            this.thermalPadding = new int[4];
            Arrays.fill(this.thermalPadding, GCPlayerHandler.GEAR_NOT_PRESENT);
        }
    }

    public EntityPlayer getPlayer() {
        return this.player;
    }

    public int getMask() {
        return this.mask;
    }

    public void setMask(int mask) {
        this.mask = mask;
    }

    public int getGear() {
        return this.gear;
    }

    public void setGear(int gear) {
        this.gear = gear;
    }

    public int getLeftTank() {
        return this.leftTank;
    }

    public void setLeftTank(int leftTank) {
        this.leftTank = leftTank;
    }

    public int getRightTank() {
        return this.rightTank;
    }

    public void setRightTank(int rightTank) {
        this.rightTank = rightTank;
    }

    public ResourceLocation getParachute() {
        return this.parachute;
    }

    public void setParachute(ResourceLocation parachute) {
        this.parachute = parachute;
    }

    public int getFrequencyModule() {
        return this.frequencyModule;
    }

    public void setFrequencyModule(int frequencyModule) {
        this.frequencyModule = frequencyModule;
    }

    public int getShieldController() {
        return this.shieldController;
    }

    public void setShieldController(int shieldController) {
        this.shieldController = shieldController;
    }

    public int getThermalPadding(int slot) {
        if (slot >= 0 && slot < this.thermalPadding.length) {
            return this.thermalPadding[slot];
        }
        return -1;
    }

    public void setThermalPadding(int slot, int thermalPadding) {
        if (slot >= 0 && slot < this.thermalPadding.length) {
            this.thermalPadding[slot] = thermalPadding;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof PlayerGearData other) {
            String name1 = PlayerUtil.getName(this.player);
            String name2 = PlayerUtil.getName(other.player);
            return Objects.equals(name1, name2);
        }
        return false;
    }

    @Override
    public int hashCode() {
        String name = PlayerUtil.getName(this.player);
        return name != null ? name.hashCode() : 0;
    }
}