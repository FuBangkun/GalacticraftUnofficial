/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.gui;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementCheckbox;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientList;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementTextBox;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.GCText;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import micdoodle8.mods.galacticraft.core.util.GCDimensionUtil;

public class GuiLaserTurretEditList extends GuiScreen implements GuiElementTextBox.ITextBoxCallback, GuiElementCheckbox.ICheckBoxCallback {
    private static final ResourceLocation BACKGROUND_TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/gui/laser_turret_edit.png");

    private final TileEntityLaserTurret laserTurret;
    private GuiElementGradientList entityListElement;

    private int ySize;
    private int xSize;
    private EnumMode mode = EnumMode.MAIN;
    private GuiElementTextBox name;
    private GuiElementCheckbox neverAttackSpaceRace;

    public GuiLaserTurretEditList(TileEntityLaserTurret turret) {
        this.laserTurret = turret;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 0 -> {
                this.mode = EnumMode.ADD_PLAYER;
                this.initGui();
            }
            case 1 -> {
                this.mode = EnumMode.ADD_ENTITY;
                this.initGui();
            }
            case 2 -> {
                GuiElementGradientList.ListElement selected = this.entityListElement.getSelectedElement();
                if (selected != null) {
                    String prefix = GCText.translate("gui.message.player.name") + ": ";
                    boolean isPlayer = selected.value.contains(prefix);
                    String toSend = isPlayer ? selected.value.substring(prefix.length()) : selected.value;

                    Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                            PacketSimpleVenus.EnumSimplePacketVenus.S_MODIFY_LASER_TARGET,
                            GCDimensionUtil.getDimensionID(this.laserTurret.getWorld()),
                            new Object[]{isPlayer ? 2 : 3, this.laserTurret.getPos(), toSend}
                    ));

                    if (isPlayer) {
                        this.laserTurret.removePlayer(toSend);
                    } else {
                        this.laserTurret.removeEntity(new ResourceLocation(toSend));
                    }
                    this.initGui();
                }
            }
            case 4 -> {
                if (this.mode == EnumMode.ADD_ENTITY) {
                    EntityEntry entry = this.getEntityEntry();
                    if (entry != null && entry.getRegistryName() != null) {
                        Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                                PacketSimpleVenus.EnumSimplePacketVenus.S_MODIFY_LASER_TARGET,
                                GCDimensionUtil.getDimensionID(this.laserTurret.getWorld()),
                                new Object[]{1, this.laserTurret.getPos(), entry.getRegistryName().toString()}
                        ));
                        this.laserTurret.addEntity(entry.getRegistryName());
                    }
                } else if (this.mode == EnumMode.ADD_PLAYER) {
                    if (this.name.text != null && !this.name.text.isEmpty()) {
                        Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                                PacketSimpleVenus.EnumSimplePacketVenus.S_MODIFY_LASER_TARGET,
                                GCDimensionUtil.getDimensionID(this.laserTurret.getWorld()),
                                new Object[]{0, this.laserTurret.getPos(), this.name.text}
                        ));
                        this.laserTurret.addPlayer(this.name.text);
                    }
                }
                this.name.text = null;
                this.mode = EnumMode.MAIN;
                this.initGui();
            }
            default -> {}
        }
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        super.initGui();

        switch (this.mode) {
            case MAIN -> {
                this.ySize = 144;
                this.xSize = 222;
                int yTop = (this.height - this.ySize) / 2;
                int xTop = (this.width - this.xSize) / 2;

                this.buttonList.add(new GuiButton(0, xTop + 4, yTop + 5, 62, 20, GCText.translate("gui.button.add_player.name")));
                this.buttonList.add(new GuiButton(1, xTop + 66, yTop + 5, 62, 20, GCText.translate("gui.button.add_entity.name")));
                this.buttonList.add(new GuiButton(2, xTop + 128, yTop + 5, 90, 20, GCText.translate("gui.button.remove_selected.name")));

                this.entityListElement = new GuiElementGradientList(xTop + 4, yTop + 26, this.xSize - 8, this.ySize - 45);

                String playerPrefix = GCText.translate("gui.message.player.name") + ": ";
                int itemColor = ColorUtil.to32BitColor(255, 240, 240, 240);

                List<GuiElementGradientList.ListElement> elements = Stream.concat(
                                this.laserTurret.getPlayers().stream().map(player -> playerPrefix + player),
                                this.laserTurret.getEntities().stream().map(ResourceLocation::toString)
                        )
                        .sorted()
                        .map(entry -> new GuiElementGradientList.ListElement(entry, itemColor))
                        .toList();

                this.entityListElement.updateListContents(elements);
                this.neverAttackSpaceRace = new GuiElementCheckbox(5, this, this.width / 2 - 106, yTop + 126, GCText.translate("gui.button.never_fire_team.name"), 0x404040);
                this.buttonList.add(this.neverAttackSpaceRace);
            }
            case ADD_PLAYER, ADD_ENTITY -> {
                this.ySize = 70;
                this.xSize = 148;
                int yTop = (this.height - this.ySize) / 2;
                int xTop = (this.width - this.xSize) / 2;

                this.name = new GuiElementTextBox(3, this, xTop + 4, yTop + 16, 140, 20, "", false, 64, false);
                this.name.resetOnClick = false;
                this.addButton(this.name);

                String addButtonKey = this.laserTurret.blacklistMode ? "gui.button.add_blacklist.name" : "gui.button.add_whitelist.name";
                this.buttonList.add(new GuiButton(4, xTop + this.xSize / 2 - 31, yTop + 40, 62, 20, GCText.translate(addButtonKey)));
            }
        }
    }

    @Override
    protected void keyTyped(char keyChar, int keyID) throws IOException {
        if (this.mode != EnumMode.MAIN && keyID != Keyboard.KEY_ESCAPE && this.name.keyTyped(keyChar, keyID)) {
            return;
        }

        if (keyID == Keyboard.KEY_ESCAPE) {
            if (this.mode == EnumMode.MAIN) {
                Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                        PacketSimpleVenus.EnumSimplePacketVenus.S_OPEN_LASER_TURRET_GUI,
                        GCDimensionUtil.getDimensionID(this.laserTurret.getWorld()),
                        new Object[]{this.laserTurret.getPos()}
                ));
            } else {
                this.mode = EnumMode.MAIN;
                this.initGui();
            }
        } else {
            super.keyTyped(keyChar, keyID);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void updateScreen() {
        if (this.mode == EnumMode.MAIN) {
            this.entityListElement.update();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(GuiLaserTurretEditList.BACKGROUND_TEXTURE);

        final int xTop = (this.width - this.xSize) / 2;
        final int yTop = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(xTop, yTop, 0, this.mode == EnumMode.MAIN ? 0 : 144, this.xSize, this.ySize);

        super.drawScreen(mouseX, mouseY, partialTicks);

        switch (this.mode) {
            case MAIN -> this.entityListElement.draw(mouseX, mouseY);
            case ADD_PLAYER -> drawCenteredText(xTop, yTop, "gui.message.enter_player.name");
            case ADD_ENTITY -> drawCenteredText(xTop, yTop, "gui.message.enter_entity.name");
        }
    }

    private void drawCenteredText(int xTop, int yTop, String langKey) {
        String text = GCText.translate(langKey);
        this.fontRenderer.drawString(text, xTop + this.xSize / 2 - this.fontRenderer.getStringWidth(text) / 2, yTop + 5, 0x404040);
    }

    private EntityEntry getEntityEntry() {
        if (this.name.text == null || this.name.text.isEmpty()) {
            return null;
        }

        String query = this.name.text;

        for (Map.Entry<ResourceLocation, EntityEntry> entry : ForgeRegistries.ENTITIES.getEntries()) {
            ResourceLocation loc = entry.getKey();
            if (query.equalsIgnoreCase(loc.toString()) || query.equalsIgnoreCase(loc.getPath())) {
                return entry.getValue();
            }
        }

        for (EntityEntry entry : ForgeRegistries.ENTITIES.getValuesCollection()) {
            if (query.equalsIgnoreCase(entry.getName()) || query.equalsIgnoreCase(I18n.format("entity." + entry.getName() + ".name"))) {
                return entry;
            }
        }

        return null;
    }

    @Override
    public boolean canPlayerEdit(GuiElementTextBox textBox, EntityPlayer player) {
        return player.getUniqueID().equals(this.laserTurret.getOwnerUUID());
    }

    @Override
    public void onTextChanged(GuiElementTextBox textBox, String newText) {
    }

    @Override
    public String getInitialText(GuiElementTextBox textBox) {
        return "";
    }

    @Override
    public int getTextColor(GuiElementTextBox textBox) {
        if (this.mode == EnumMode.ADD_ENTITY) {
            return getEntityEntry() != null
                    ? ColorUtil.to32BitColor(255, 80, 200, 80)
                    : ColorUtil.to32BitColor(255, 200, 80, 80);
        }
        return ColorUtil.to32BitColor(255, 200, 200, 200);
    }

    @Override
    public void onIntruderInteraction(GuiElementTextBox textBox) {
    }

    @Override
    public void onSelectionChanged(GuiElementCheckbox checkbox, boolean newSelected) {
        this.laserTurret.alwaysIgnoreSpaceRace = newSelected;
        Galacticraft.packetPipeline.sendToServer(new PacketSimpleVenus(
                PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI,
                GCDimensionUtil.getDimensionID(this.mc.world),
                new Object[]{2, this.laserTurret.getPos(), this.laserTurret.alwaysIgnoreSpaceRace ? 1 : 0}
        ));
    }

    @Override
    public boolean canPlayerEdit(GuiElementCheckbox checkbox, EntityPlayer player) {
        return player.getUniqueID().equals(this.laserTurret.getOwnerUUID());
    }

    @Override
    public boolean getInitiallySelected(GuiElementCheckbox checkbox) {
        return this.laserTurret.alwaysIgnoreSpaceRace;
    }

    @Override
    public void onIntruderInteraction() {
    }

    private enum EnumMode {
        MAIN, ADD_PLAYER, ADD_ENTITY
    }
}
