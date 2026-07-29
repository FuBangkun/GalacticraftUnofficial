/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class EffectHandler {

    public static void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... otherInfo) {
        Minecraft mc = FMLClientHandler.instance().getClient();

        if (mc != null && mc.getRenderViewEntity() != null && mc.effectRenderer != null) {
            double dX = mc.getRenderViewEntity().posX - position.x;
            double dY = mc.getRenderViewEntity().posY - position.y;
            double dZ = mc.getRenderViewEntity().posZ - position.z;
            Particle particle = null;
            double viewDistance = 64.0D;

            if ("whiteSmokeIdle".equals(particleID)) {
                particle = new ParticleLaunchSmoke(mc.world, position, motion, 1.0F, false);
            } else if ("whiteSmokeLaunched".equals(particleID)) {
                particle = new ParticleLaunchSmoke(mc.world, position, motion, 1.0F, true);
            } else if ("whiteSmokeLargeIdle".equals(particleID)) {
                particle = new ParticleLaunchSmoke(mc.world, position, motion, 2.5F, false);
            } else if ("whiteSmokeLargeLaunched".equals(particleID)) {
                particle = new ParticleLaunchSmoke(mc.world, position, motion, 2.5F, true);
            } else if ("launchFlameIdle".equals(particleID)) {
                particle = new ParticleLaunchFlame(mc.world, position, motion, false, (EntityLivingBase) otherInfo[0]);
            } else if ("launchFlameLaunched".equals(particleID)) {
                particle = new ParticleLaunchFlame(mc.world, position, motion, true, (EntityLivingBase) otherInfo[0]);
            } else if ("whiteSmokeTiny".equals(particleID)) {
                particle = new ParticleSmokeSmall(mc.world, position, motion);
            } else if ("oilDrip".equals(particleID)) {
                particle = new ParticleOilDrip(mc.world, position.x, position.y, position.z);
            }

            if (dX * dX + dY * dY + dZ * dZ < viewDistance * viewDistance) {
                if ("oxygen".equals(particleID)) {
                    particle = new ParticleOxygen(mc.world, position, motion, (Vector3) otherInfo[0]);
                }
            }

            if (particle != null) {
                mc.effectRenderer.addEffect(particle);
            }
        }
    }
}
