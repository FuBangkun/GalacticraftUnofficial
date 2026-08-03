/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.gui;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementCheckbox;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCText;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerLaserTurret;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.FMLClientHandler;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

public class GuiLaserTurret extends GuiContainerGC implements GuiElementCheckbox.ICheckBoxCallback {
    private static final ResourceLocation BACKGROUND_TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/gui/laser_turret.png");

    private final TileEntityLaserTurret laserTurret;
    private final GuiElementInfoRegion electricInfoRegion = new GuiElementInfoRegion((this.width - this.xSize) / 2 + 107, (this.height - this.ySize) / 2 + 101, 56, 9, new ArrayList<>(), this.width, this.height, this);

    private GuiElementCheckbox blacklistMode;
    private GuiElementCheckbox targetMeteors;
    private GuiButton buttonEditList;
    private GuiButton buttonEditPriority;
    private GuiButton buttonEnable;
    private int cannotEditTimer;

    public GuiLaserTurret(InventoryPlayer playerInventory, TileEntityLaserTurret turret) {
        super(new ContainerLaserTurret(playerInventory, turret));
        this.laserTurret = turret;
        this.ySize = 219;
        this.xSize = 176;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (!this.mc.player.getUniqueID().equals(this.laserTurret.getOwnerUUID())) {
            this.cannotEditTimer = 50;
            return;
        }

        switch (button.id) {
            case 0 -> {
                Galacticraft.packetPipeline.sendToServer(new PacketSimple(
                        EnumSimplePacket.S_UPDATE_DISABLEABLE_BUTTON,
                        GCDimensionUtil.getDimensionID(this.mc.world),
                        new Object[]{this.laserTurret.getPos(), 0}
                ));
                this.laserTurret.setDisabled(0, !this.laserTurret.getDisabled(0));
                this.initGui();
            }
            case 3 -> FMLClientHandler.instance().getClient().displayGuiScreen(new GuiLaserTurretEditList(this.laserTurret));
            case 4 -> FMLClientHandler.instance().getClient().displayGuiScreen(new GuiLaserTurretEditPriority(this.laserTurret));
            default -> {}
        }
    }

    @Override
    public void initGui() {
        final int xTop = (this.width - this.xSize) / 2;
        final int yTop = (this.height - this.ySize) / 2;

        this.buttonList.clear();
        super.initGui();

        List<String> electricityDesc = List.of(
                GCText.translate("gui.energy_storage.desc.0"),
                EnumColor.YELLOW + GCText.translate("gui.energy_storage.desc.1") + ((int) Math.floor(this.laserTurret.getEnergyStoredGC()) + " / " + (int) Math.floor(this.laserTurret.getMaxEnergyStoredGC()))
        );

        this.electricInfoRegion.tooltipStrings = new ArrayList<>(electricityDesc);
        this.electricInfoRegion.xPosition = xTop + 112;
        this.electricInfoRegion.yPosition = yTop + 106;
        this.electricInfoRegion.parentWidth = this.width;
        this.electricInfoRegion.parentHeight = this.height;
        this.infoRegions.add(this.electricInfoRegion);

        List<String> batterySlotDesc = List.of(
                GCText.translate("gui.battery_slot.desc.0"),
                GCText.translate("gui.battery_slot.desc.1")
        );
        this.infoRegions.add(new GuiElementInfoRegion(xTop + 81, yTop + 92, 18, 18, batterySlotDesc, this.width, this.height, this));

        String enableString = !this.laserTurret.getDisabled(0) ?
                GCText.translate("gui.button.disable.name") :
                GCText.translate("gui.button.enable.name");

        int textColor = ColorUtil.to32BitColor(255, 75, 75, 75);

        this.buttonEnable = new GuiButton(0, xTop + 7, this.height / 2 - 9, 72, 20, enableString);
        this.blacklistMode = new GuiElementCheckbox(1, this, this.width / 2 - 81, yTop + 26, GCText.translate("gui.message.blacklist_mode.name"), textColor);
        this.targetMeteors = new GuiElementCheckbox(2, this, this.width / 2 - 81, yTop + 40, GCText.translate("gui.message.target_meteors.name"), textColor);

        String listModeText = String.format("gui.button.edit_%s.name", this.laserTurret.blacklistMode ? "blacklist" : "whitelist");
        this.buttonEditList = new GuiButton(3, xTop + this.xSize / 2 - 41, yTop + 55, 82, 20, GCText.translate(listModeText));
        this.buttonEditPriority = new GuiButton(4, xTop + this.xSize / 2 - 41, yTop + 78, 82, 20, GCText.translate("gui.button.edit_priority.name"));

        this.buttonList.add(this.buttonEnable);
        this.buttonList.add(this.blacklistMode);
        this.buttonList.add(this.targetMeteors);
        this.buttonList.add(this.buttonEditList);
        this.buttonList.add(this.buttonEditPriority);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
        this.buttonEnable.enabled = this.laserTurret.disableCooldown == 0;
        int textColor = ColorUtil.to32BitColor(255, 75, 75, 75);

        String displayString = this.laserTurret.getName();
        this.fontRenderer.drawString(displayString, this.xSize / 2 - this.fontRenderer.getStringWidth(displayString) / 2, 7, textColor);

        displayString = GCText.translate("gui.message.status.name") + ": " + this.getStatus();
        this.fontRenderer.drawString(displayString, this.xSize / 2 - this.fontRenderer.getStringWidth(displayString) / 2, 18, textColor);
        this.fontRenderer.drawString(GCText.translate("container.inventory"), 8, this.ySize - 94, textColor);
    }

    private String getStatus() {
        if (this.laserTurret.getDisabled(0)) {
            return EnumColor.ORANGE + GCText.translate("gui.status.disabled.name");
        }

        if (this.laserTurret.getEnergyStoredGC() < 1000) {
            return EnumColor.DARK_RED + GCText.translate("gui.status.missingpower.name");
        }

        return this.laserTurret.getGUIstatus();
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(GuiLaserTurret.BACKGROUND_TEXTURE);

        final int xTop = (this.width - this.xSize) / 2;
        final int yTop = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(xTop, yTop, 0, 0, this.xSize, this.ySize);

        List<String> electricityDesc = new ArrayList<>();
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.laserTurret.getEnergyStoredGC(), this.laserTurret.getMaxEnergyStoredGC(), electricityDesc);
        this.electricInfoRegion.tooltipStrings = electricityDesc;

        this.drawTexturedModalRect(xTop + 101, yTop + 106, 176, 51, 67, 9);
        this.drawTexturedModalRect(xTop + 113, yTop + 107, 176, 0, Math.min(this.laserTurret.getScaledElecticalLevel(54), 54), 7);

        this.drawTexturedModalRect(xTop + 81, yTop + 102, 176, 33, 18, 18);
        if (this.laserTurret.getEnergyStoredGC() > 0) {
            this.drawTexturedModalRect(xTop + 100, yTop + 107, 230, 0, 11, 8);
        }

        if (this.cannotEditTimer > 0) {
            this.cannotEditTimer--;
            this.blacklistMode.enabled = false;
            this.targetMeteors.enabled = false;
        } else {
            this.blacklistMode.enabled = true;
            this.targetMeteors.enabled = true;
        }

        this.blacklistMode.isSelected = this.laserTurret.blacklistMode;
        this.targetMeteors.isSelected = this.laserTurret.targetMeteors;

        String listModeText = String.format("gui.button.edit_%s.name", this.laserTurret.blacklistMode ? "blacklist" : "whitelist");
        this.buttonEditList.displayString = GCText.translate(listModeText);

        if (!this.mc.player.getUniqueID().equals(this.laserTurret.getOwnerUUID())) {
            String displayString = this.laserTurret.getName();
            boolean off = (this.cannotEditTimer > 0) && (this.cannotEditTimer % 30 < 15);

            int xOffset = xTop + this.xSize / 2 + this.fontRenderer.getStringWidth(displayString) / 2 + (off ? -1 : 0) + 3;
            int yOffset = yTop + 5 + (off ? -1 : 0);
            int uOffset = 202 + (off ? 8 : 0);

            this.drawTexturedModalRect(xOffset, yOffset, uOffset, 7, off ? 10 : 8, off ? 12 : 10);
        }
    }

    @Override
    public void onSelectionChanged(GuiElementCheckbox checkbox, boolean newSelected) {
        this.cannotEditTimer = 40;
        int dimId = GCDimensionUtil.getDimensionID(this.mc.world);

        if (checkbox == this.blacklistMode) {
            this.laserTurret.blacklistMode = newSelected;
            Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                    PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI,
                    dimId,
                    new Object[]{0, this.laserTurret.getPos(), this.laserTurret.blacklistMode ? 1 : 0}
            ));
        } else if (checkbox == this.targetMeteors) {
            this.laserTurret.targetMeteors = newSelected;
            Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                    PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI,
                    dimId,
                    new Object[]{1, this.laserTurret.getPos(), this.laserTurret.targetMeteors ? 1 : 0}
            ));
        }
    }

    @Override
    public boolean canPlayerEdit(GuiElementCheckbox checkbox, EntityPlayer player) {
        return player.getUniqueID().equals(this.laserTurret.getOwnerUUID()) && this.cannotEditTimer <= 0;
    }

    @Override
    public boolean getInitiallySelected(GuiElementCheckbox checkbox) {
        if (checkbox == this.blacklistMode) {
            return this.laserTurret.blacklistMode;
        } else if (checkbox == this.targetMeteors) {
            return this.laserTurret.targetMeteors;
        }
        return false;
    }

    @Override
    public void onIntruderInteraction() {
        this.cannotEditTimer = 50;
    }
}
