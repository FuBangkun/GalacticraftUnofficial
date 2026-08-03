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
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCText;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerSolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarArrayController;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

public class GuiSolarArrayController extends GuiContainerGC {

    private static final ResourceLocation solarGuiTexture = new ResourceLocation(Reference.MOD_ID, "textures/gui/solar_array_controller.png");

    private final TileEntitySolarArrayController solarController;
    private final GuiElementInfoRegion electricInfoRegion =
            new GuiElementInfoRegion((this.width - this.xSize) / 2 + 107, (this.height - this.ySize) / 2 + 101, 56, 9, new ArrayList<>(), this.width, this.height, this);
    private GuiButton buttonEnableSolar;

    public GuiSolarArrayController(InventoryPlayer par1InventoryPlayer, TileEntitySolarArrayController solarController) {
        super(new ContainerSolarArrayController(par1InventoryPlayer, solarController));
        this.solarController = solarController;
        this.ySize = 209;
        this.xSize = 176;
    }

    @Override
    protected void actionPerformed(GuiButton par1GuiButton) {
        if (par1GuiButton.id == 0) {
            Galacticraft.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_UPDATE_DISABLEABLE_BUTTON, GCDimensionUtil.getDimensionID(this.mc.world), new Object[]
                    {this.solarController.getPos(), 0}));
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        List<String> electricityDesc = new ArrayList<>();
        electricityDesc.add(GCText.translate("gui.energy_storage.desc.0"));
        electricityDesc.add(EnumColor.YELLOW + GCText.translate("gui.energy_storage.desc.1")
                + ((int) Math.floor(this.solarController.getEnergyStoredGC()) + " / " + (int) Math.floor(this.solarController.getMaxEnergyStoredGC())));
        this.electricInfoRegion.tooltipStrings = electricityDesc;
        this.electricInfoRegion.xPosition = (this.width - this.xSize) / 2 + 96;
        this.electricInfoRegion.yPosition = (this.height - this.ySize) / 2 + 24;
        this.electricInfoRegion.parentWidth = this.width;
        this.electricInfoRegion.parentHeight = this.height;
        this.infoRegions.add(this.electricInfoRegion);
        List<String> batterySlotDesc = new ArrayList<>();
        batterySlotDesc.add(GCText.translate("gui.battery_slot.desc.0"));
        batterySlotDesc.add(GCText.translate("gui.battery_slot.desc.1"));
        this.infoRegions.add(new GuiElementInfoRegion((this.width - this.xSize) / 2 + 151, (this.height - this.ySize) / 2 + 90, 18, 18, batterySlotDesc, this.width, this.height, this));
        List<String> sunGenDesc = new ArrayList<>();
        float sunVisible = Math.round((this.solarController.getActualArraySize() / (float) this.solarController.getPossibleArraySize()) * 1000) / 10.0F;
        sunGenDesc.add(sunVisible > 0 ? GCText.translate("gui.status.sun_visible.name") + ": " + sunVisible + "%" : GCText.translate("gui.status.blockedfully.name"));
        this.infoRegions.add(new GuiElementInfoRegion((this.width - this.xSize) / 2 + 47, (this.height - this.ySize) / 2 + 20, 18, 18, sunGenDesc, this.width, this.height, this));
        this.buttonList.add(this.buttonEnableSolar = new GuiButton(0, this.width / 2 - 36, this.height / 2 - 11, 72, 20, GCText.translate("gui.button.enable.name")));
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
        int offsetY = 35;
        this.buttonEnableSolar.enabled = this.solarController.disableCooldown == 0;
        this.buttonEnableSolar.displayString = !this.solarController.getDisabled(0) ? GCText.translate("gui.button.disable.name") : GCText.translate("gui.button.enable.name");
        String displayString = this.solarController.getName();
        this.fontRenderer.drawString(displayString, this.xSize / 2 - this.fontRenderer.getStringWidth(displayString) / 2, 7, 4210752);
        displayString = GCText.translate("gui.message.status.name") + ": " + this.getStatus();
        this.fontRenderer.drawString(displayString, this.xSize / 2 - this.fontRenderer.getStringWidth(displayString) / 2, 45 + 23 - 46 + offsetY, 4210752);
        displayString = GCText.translate("gui.message.generating.name") + ": "
                + (this.solarController.generateWatts > 0 ? EnergyDisplayHelper.getEnergyDisplayS(this.solarController.generateWatts) + "/t" : GCText.translate("gui.status.not_generating.name"));
        this.fontRenderer.drawString(displayString, this.xSize / 2 - this.fontRenderer.getStringWidth(displayString) / 2, 34 + 23 - 46 + offsetY, 4210752);
        float boost = Math.round((this.solarController.getSolarBoost() - 1) * 1000) / 10.0F;
        displayString = GCText.translate("gui.message.environment.name") + ": " + boost + "%";
        this.fontRenderer.drawString(displayString, this.xSize / 2 - this.fontRenderer.getStringWidth(displayString) / 2, 56 + 23 - 46 + offsetY, 4210752);
        displayString = GCText.translateWithFormat("gui.message.connected_solar_controller.name", this.solarController.getActualArraySize());
        this.fontRenderer.drawString(displayString, this.xSize / 2 - this.fontRenderer.getStringWidth(displayString) / 2, 67 + 23 - 46 + offsetY, 4210752);
        // displayString =
        // ElectricityDisplay.getDisplay(this.solarController.getVoltage(),
        // ElectricUnit.VOLTAGE);
        // this.fontRenderer.drawString(displayString, this.xSize / 2 -
        // this.fontRenderer.getStringWidth(displayString) / 2, 68 + 23 - 46 +
        // offsetY, 4210752);
        this.fontRenderer.drawString(GCText.translate("container.inventory"), 8, this.ySize - 94, 4210752);
    }

    private String getStatus() {
        if (this.solarController.getDisabled(0)) {
            return EnumColor.ORANGE + GCText.translate("gui.status.disabled.name");
        }

        if (!this.solarController.getWorld().isDaytime()) {
            return EnumColor.DARK_RED + GCText.translate("gui.status.blockedfully.name");
        }

        if (this.solarController.getWorld().isRaining() || this.solarController.getWorld().isThundering()) {
            return EnumColor.DARK_RED + GCText.translate("gui.status.raining.name");
        }

        float sunVisible = (float) Math.floor(this.solarController.getActualArraySize() / (float) this.solarController.getPossibleArraySize());

        if (sunVisible == 0) {
            return EnumColor.DARK_RED + GCText.translate("gui.status.blockedfully.name");
        }

        if (sunVisible < 1.0F) {
            return EnumColor.DARK_RED + GCText.translate("gui.status.blockedpartial.name");
        }

        if (this.solarController.generateWatts > 0) {
            return EnumColor.DARK_GREEN + GCText.translate("gui.status.collectingenergy.name");
        }

        return EnumColor.ORANGE + GCText.translate("gui.status.unknown.name");
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(GuiSolarArrayController.solarGuiTexture);
        final int var5 = (this.width - this.xSize) / 2;
        final int var6 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(var5, var6, 0, 0, this.xSize, this.ySize);

        List<String> electricityDesc = new ArrayList<>();
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.solarController.getEnergyStoredGC(), this.solarController.getMaxEnergyStoredGC(), electricityDesc);
//		electricityDesc.add(GCText.translate("gui.energy_storage.desc.0"));
//		electricityDesc.add(EnumColor.YELLOW + GCText.translate("gui.energy_storage.desc.1") + ((int) Math.floor(this.solarController.getEnergyStoredGC()) + " / " + (int) Math.floor(this.solarController.getMaxEnergyStoredGC())));
        this.electricInfoRegion.tooltipStrings = electricityDesc;

        if (this.solarController.getEnergyStoredGC() > 0) {
            this.drawTexturedModalRect(var5 + 83, var6 + 24, 176, 0, 11, 10);
        }

        float sunVisible = (float) Math.floor(this.solarController.getActualArraySize() / (float) this.solarController.getPossibleArraySize());

        if (sunVisible > 0.0F) {
            this.drawTexturedModalRect(var5 + 48, var6 + 21, 176, 10, 16, 16);
        }

        this.drawTexturedModalRect(var5 + 97, var6 + 25, 187, 0, Math.min(this.solarController.getScaledElecticalLevel(54), 54), 7);
    }
}
