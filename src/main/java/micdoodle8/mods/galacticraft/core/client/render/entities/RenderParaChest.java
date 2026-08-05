/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.client.model.ModelParaChest;
import micdoodle8.mods.galacticraft.core.entities.EntityParachest;
import micdoodle8.mods.galacticraft.core.items.ItemParachute;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderParaChest extends Render<EntityParachest> {
    public static final ResourceLocation parachestTexture = new ResourceLocation(Reference.MOD_ID, "textures/model/parachest.png");
    private static final ResourceLocation[] textures =
            {new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/plain.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/black.png"),
                    new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/blue.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/lime.png"),
                    new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/brown.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/darkblue.png"),
                    new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/darkgray.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/darkgreen.png"),
                    new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/gray.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/magenta.png"),
                    new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/orange.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/pink.png"),
                    new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/purple.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/red.png"),
                    new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/teal.png"), new ResourceLocation(Reference.MOD_ID, "textures/model/parachute/yellow.png")};
    private final ModelParaChest chestModel;

    public RenderParaChest(RenderManager manager) {
        super(manager);
        this.shadowSize = 1F;
        this.chestModel = new ModelParaChest();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityParachest entity) {
        return RenderParaChest.textures[ItemParachute.getParachuteDamageValueFromDyeEnum(entity.color)];
    }

    @Override
    public void doRender(EntityParachest entity, double x, double y, double z, float entityYaw, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x - 0.5F, (float) y, (float) z);

        this.bindEntityTexture(entity);

        if (!entity.isDead) {
            this.chestModel.renderAll();
        }

        GL11.glPopMatrix();
    }
}
