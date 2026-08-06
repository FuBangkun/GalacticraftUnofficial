/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.entity;

import lombok.Getter;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IRocketType {
    EnumRocketType getType();

    int getRocketTier();

    enum EnumRocketType {
        DEFAULT(0, "", false, 2),
        INVENTORY27(1, "gui.vehicle.storage.0", false, 20),
        INVENTORY36(2, "gui.vehicle.storage.1", false, 38),
        INVENTORY54(3, "gui.vehicle.storage.2", false, 56),
        PREFUELED(4, "", true, 2),
        PREFUELED27(5, "gui.vehicle.storage.0", true, 20),
        PREFUELED36(6, "gui.vehicle.storage.1", true, 38),
        PREFUELED54(7, "gui.vehicle.storage.2", true, 56);

        @Getter
        private final int index;
        private final String translationKey;
        private final boolean preFueled;
        @Getter
        private final int inventorySpace;

        EnumRocketType(int index, String translationKey, boolean preFueled, int inventorySpace) {
            this.index = index;
            this.translationKey = translationKey;
            this.preFueled = preFueled;
            this.inventorySpace = inventorySpace;
        }

        /**
         * Localized tooltip string.
         * <p>
         * Client-side only: uses {@code net.minecraft.client.resources.I18n}.
         * The translation key is stored (not the resolved string) so this enum
         * can be loaded on the server without {@code NoClassDefFoundError}.
         */
        @SideOnly(Side.CLIENT)
        public String getTooltip() {
            return translationKey.isEmpty() ? "" : I18n.format(translationKey);
        }

        public boolean getPreFueled() {
            return this.preFueled;
        }
    }
}
