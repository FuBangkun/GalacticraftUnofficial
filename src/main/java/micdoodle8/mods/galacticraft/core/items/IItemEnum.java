package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.util.IStringSerializable;

/**
 * Unified interface for all item subtype enums.
 * Provides common access to the enum's name and metadata (ordinal),
 * plus generic utility methods to replace per-enum VALUES arrays.
 */
public interface IItemEnum extends IStringSerializable {
    /**
     * @return The ordinal index of this enum constant, used as item metadata.
     */
    default int getMetadata() {
        return ((Enum<?>) this).ordinal();
    }

    /**
     * @return The name used for translation keys and resource locations.
     *         Default implementation returns the enum constant name in lowercase.
     *         Override this if the name differs from the lowercase enum constant name
     *         (e.g. TIER1_ENGINE -> "tier1engine").
     */
    @Override
    default String getName() {
        return ((Enum<?>) this).name().toLowerCase();
    }

    /**
     * Generic helper to get all enum constants without a per-enum VALUES array.
     *
     * @param clazz the enum class
     * @param <T>   the enum type
     * @return array of all enum constants
     */
    static <T extends Enum<T> & IItemEnum> T[] all(Class<T> clazz) {
        return clazz.getEnumConstants();
    }

    /**
     * Generic helper to look up an enum constant by metadata (ordinal).
     *
     * @param clazz the enum class
     * @param meta  the metadata (ordinal) value
     * @param <T>   the enum type
     * @return the enum constant at the given ordinal, or the first one if out of bounds
     */
    static <T extends Enum<T> & IItemEnum> T byMetadata(Class<T> clazz, int meta) {
        T[] values = clazz.getEnumConstants();
        if (meta < 0 || meta >= values.length) {
            return values[0];
        }
        return values[meta];
    }
}
