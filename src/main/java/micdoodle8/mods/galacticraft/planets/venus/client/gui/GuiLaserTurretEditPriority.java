/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.gui;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementSpinner;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.GCText;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

public class GuiLaserTurretEditPriority extends GuiScreen implements GuiElementSpinner.ISpinnerCallback {
    private static final ResourceLocation BACKGROUND_TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/gui/laser_turret_edit.png");

    private final TileEntityLaserTurret laserTurret;

    private int ySize;
    private int xSize;
    private GuiElementSpinner priorityClosest;
    private GuiElementSpinner priorityLowestHealth;
    private GuiElementSpinner priorityHighestHealth;

    public GuiLaserTurretEditPriority(TileEntityLaserTurret turret) {
        this.laserTurret = turret;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        super.initGui();

        this.ySize = 95;
        this.xSize = 222;
        int yTop = (this.height - this.ySize) / 2;
        int textColor = ColorUtil.to32BitColor(255, 220, 220, 220);

        this.priorityClosest = new GuiElementSpinner(0, this, this.width / 2 - 95, yTop + 21, textColor);
        this.priorityLowestHealth = new GuiElementSpinner(1, this, this.width / 2 - 95, yTop + 43, textColor);
        this.priorityHighestHealth = new GuiElementSpinner(2, this, this.width / 2 - 95, yTop + 65, textColor);

        this.buttonList.add(this.priorityClosest);
        this.buttonList.add(this.priorityLowestHealth);
        this.buttonList.add(this.priorityHighestHealth);
    }

    @Override
    protected void keyTyped(char keyChar, int keyID) throws IOException {
        if (keyID == Keyboard.KEY_ESCAPE) {
            Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                    PacketSimpleVenus.EnumSimplePacketVenus.S_OPEN_LASER_TURRET_GUI,
                    GCDimensionUtil.getDimensionID(this.laserTurret.getWorld()),
                    new Object[]{this.laserTurret.getPos()}
            ));
        } else {
            super.keyTyped(keyChar, keyID);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(GuiLaserTurretEditPriority.BACKGROUND_TEXTURE);

        final int xTop = (this.width - this.xSize) / 2;
        final int yTop = (this.height - this.ySize) / 2;

        this.drawTexturedModalRect(xTop, yTop, 0, 0, this.xSize, this.ySize - 10);
        this.drawTexturedModalRect(xTop, yTop + this.ySize - 10, 0, 144 - 10, this.xSize, 10);

        super.drawScreen(mouseX, mouseY, partialTicks);

        int textColor = ColorUtil.to32BitColor(255, 75, 75, 75);
        int textYOffset = 10 - this.mc.fontRenderer.FONT_HEIGHT / 2;

        this.fontRenderer.drawString(GCText.translate("gui.message.priority_low.name"), xTop + 6, yTop + 8, textColor);
        this.fontRenderer.drawString(GCText.translate("gui.message.priority_closest.name"), this.priorityClosest.x + 35, this.priorityClosest.y + textYOffset, textColor);
        this.fontRenderer.drawString(GCText.translate("gui.message.priority_health_low.name"), this.priorityLowestHealth.x + 35, this.priorityLowestHealth.y + textYOffset, textColor);
        this.fontRenderer.drawString(GCText.translate("gui.message.priority_health_high.name"), this.priorityHighestHealth.x + 35, this.priorityHighestHealth.y + textYOffset, textColor);
    }

    @Override
    public void onIntruderInteraction() {
    }

    @Override
    public void onSelectionChanged(GuiElementSpinner spinner, int newVal) {
        for (GuiButton button : this.buttonList) {
            if (button instanceof GuiElementSpinner otherSpinner && otherSpinner.value == newVal) {
                otherSpinner.value = spinner.value;
            }
        }

        if (newVal < 0) {
            newVal++;
            spinner.value++;
        }

        this.laserTurret.priorityClosest = (spinner == this.priorityClosest) ? newVal : this.priorityClosest.value;
        this.laserTurret.priorityLowestHealth = (spinner == this.priorityLowestHealth) ? newVal : this.priorityLowestHealth.value;
        this.laserTurret.priorityHighestHealth = (spinner == this.priorityHighestHealth) ? newVal : this.priorityHighestHealth.value;

        int dimId = GCDimensionUtil.getDimensionID(this.mc.world);

        Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI, dimId, new Object[]{3, this.laserTurret.getPos(), this.laserTurret.priorityClosest}));
        Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI, dimId, new Object[]{4, this.laserTurret.getPos(), this.laserTurret.priorityLowestHealth}));
        Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI, dimId, new Object[]{5, this.laserTurret.getPos(), this.laserTurret.priorityHighestHealth}));
    }

    @Override
    public boolean canPlayerEdit(GuiElementSpinner spinner, EntityPlayer player) {
        return player.getUniqueID().equals(this.laserTurret.getOwnerUUID());
    }

    @Override
    public int getInitialValue(GuiElementSpinner spinner) {
        if (spinner == this.priorityClosest) {
            return this.laserTurret.priorityClosest;
        } else if (spinner == this.priorityLowestHealth) {
            return this.laserTurret.priorityLowestHealth;
        } else if (spinner == this.priorityHighestHealth) {
            return this.laserTurret.priorityHighestHealth;
        }
        return 0;
    }
}
