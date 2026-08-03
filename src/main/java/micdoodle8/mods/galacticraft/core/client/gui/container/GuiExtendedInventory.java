/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.client.tabs.AbstractTab;
import micdoodle8.mods.galacticraft.api.client.tabs.TabRegistry;
import micdoodle8.mods.galacticraft.core.client.gui.screen.InventoryTabGalacticraft;
import micdoodle8.mods.galacticraft.core.inventory.ContainerExtendedInventory;
import micdoodle8.mods.galacticraft.core.inventory.InventoryExtended;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import java.lang.reflect.Method;
import java.util.Objects;

public class GuiExtendedInventory extends InventoryEffectRenderer {
    private static final ResourceLocation INVENTORY_TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/gui/inventory.png");

    private static final float ROTATION_STEP = 10.0F;
    private static float rotation = 0.0F;

    private int potionOffsetLast;
    private boolean initWithPotion;

    public GuiExtendedInventory(EntityPlayer player, InventoryExtended inventory) {
        super(new ContainerExtendedInventory(
                Objects.requireNonNull(player, "Player cannot be null"),
                Objects.requireNonNull(inventory, "Inventory cannot be null")
        ));
    }

    public static void drawPlayerOnGui(Minecraft mc, int x, int y, int scale) {
        if (mc.player == null) {
            return;
        }

        RenderManager renderManager = mc.getRenderManager();
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 50.0F);
        GlStateManager.scale(-scale, scale, scale);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);

        float originalYawOffset = mc.player.renderYawOffset;
        float originalYaw = mc.player.rotationYaw;
        float originalPitch = mc.player.rotationPitch;
        float originalYawHead = mc.player.rotationYawHead;

        GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);

        mc.player.renderYawOffset = GuiExtendedInventory.rotation;
        mc.player.rotationYaw = GuiExtendedInventory.rotation;
        mc.player.rotationYawHead = mc.player.rotationYaw;
        mc.player.rotationPitch = (float) Math.sin(Minecraft.getSystemTime() / 500.0F) * 3.0F;

        GlStateManager.translate(0.0F, (float) mc.player.getYOffset(), 0.0F);
        renderManager.setPlayerViewY(180.0F);
        renderManager.setRenderShadow(false);
        renderManager.renderEntity(mc.player, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, false);
        renderManager.setRenderShadow(true);

        mc.player.renderYawOffset = originalYawOffset;
        mc.player.rotationYaw = originalYaw;
        mc.player.rotationPitch = originalPitch;
        mc.player.rotationYawHead = originalYawHead;

        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        GuiExtendedInventory.drawPlayerOnGui(this.mc, 33, 60, 29);
    }

    @Override
    public void initGui() {
        super.initGui();

        this.guiLeft = (this.width - this.xSize) / 2 + this.getPotionOffset();
        this.potionOffsetLast = this.getPotionOffsetNEI();

        int cornerX = this.guiLeft;
        int cornerY = this.guiTop;

        TabRegistry.updateTabValues(cornerX, cornerY, InventoryTabGalacticraft.class);
        TabRegistry.addTabsToList(this.buttonList);

        this.buttonList.add(new GuiButton(0, this.guiLeft + 10, this.guiTop + 71, 7, 7, ""));
        this.buttonList.add(new GuiButton(1, this.guiLeft + 51, this.guiTop + 71, 7, 7, ""));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 0 -> GuiExtendedInventory.rotation += ROTATION_STEP;
            case 1 -> GuiExtendedInventory.rotation -= ROTATION_STEP;
            default -> {}
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(INVENTORY_TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int newPotionOffset = this.getPotionOffsetNEI();

        if (newPotionOffset < this.potionOffsetLast) {
            int diff = newPotionOffset - this.potionOffsetLast;
            this.potionOffsetLast = newPotionOffset;
            this.guiLeft += diff;

            for (GuiButton button : this.buttonList) {
                if (!(button instanceof AbstractTab)) {
                    button.x += diff;
                }
            }
        }

        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    public int getPotionOffset() {
        this.initWithPotion = false;
        return 0;
    }

    public int getPotionOffsetNEI() {
        if (!this.initWithPotion || TabRegistry.clazzNEIConfig == null) {
            return 0;
        }

        try {
            Method isHiddenMethod = TabRegistry.clazzNEIConfig.getMethod("isHidden");
            Method isEnabledMethod = TabRegistry.clazzNEIConfig.getMethod("isEnabled");

            if (isHiddenMethod.invoke(null) instanceof Boolean isHidden
                    && isEnabledMethod.invoke(null) instanceof Boolean isEnabled) {
                if (isHidden || !isEnabled) {
                    return 0;
                }
                return -60;
            }
        } catch (Exception _) {
        }

        return 0;
    }
}