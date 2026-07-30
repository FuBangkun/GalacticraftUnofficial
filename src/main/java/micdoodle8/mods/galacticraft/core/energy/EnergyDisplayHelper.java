/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

import java.util.List;

public class EnergyDisplayHelper {
    public static void getEnergyDisplayTooltip(float energyVal, float maxEnergy, List<String> strList) {
        strList.add(TextFormatting.GREEN + GCCoreUtil.translate("gui.message.energy") + ": " + getEnergyDisplayS(energyVal));
        strList.add(TextFormatting.RED + GCCoreUtil.translate("gui.message.max_energy") + ": " + getEnergyDisplayS(maxEnergy));
    }

    public static String getEnergyDisplayS(float energyVal) {
        String val = String.valueOf(getEnergyDisplayI(energyVal));
        StringBuilder newVal = new StringBuilder();

        for (int i = val.length() - 1; i >= 0; i--) {
            newVal.append(val.charAt(val.length() - 1 - i));
            if (i % 3 == 0 && i != 0) {
                newVal.append(',');
            }
        }

        return newVal + " FE";
    }

    public static int getEnergyDisplayI(float energyVal) {
        return MathHelper.floor(energyVal);
    }
}
