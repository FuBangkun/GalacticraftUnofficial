/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.entity;

import lombok.Getter;
import net.minecraft.client.resources.I18n;

public interface IRocketType {
    EnumRocketType getType();

    int getRocketTier();

    enum EnumRocketType {
        DEFAULT(0, "", false, 2),
        INVENTORY27(1, I18n.format("gui.vehicle.storage.0"), false, 20),
        INVENTORY36(2, I18n.format("gui.vehicle.storage.1"), false, 38),
        INVENTORY54(3, I18n.format("gui.vehicle.storage.2"), false, 56),
        PREFUELED(4, "", true, 2),
        PREFUELED27(5, I18n.format("gui.vehicle.storage.0"), true, 20),
        PREFUELED36(6, I18n.format("gui.vehicle.storage.1"), true, 38),
        PREFUELED54(7, I18n.format("gui.vehicle.storage.2"), true, 56);

        @Getter
        private final int index;
        @Getter
        private final String tooltip;
        private final boolean preFueled;
        @Getter
        private final int inventorySpace;

        EnumRocketType(int index, String tooltip, boolean preFueled, int inventorySpace) {
            this.index = index;
            this.tooltip = tooltip;
            this.preFueled = preFueled;
            this.inventorySpace = inventorySpace;
        }

        public boolean getPreFueled() {
            return this.preFueled;
        }
    }
}
