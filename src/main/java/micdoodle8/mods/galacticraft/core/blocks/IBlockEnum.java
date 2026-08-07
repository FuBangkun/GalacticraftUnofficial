package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.util.IStringSerializable;

/**
 * Unified interface for all block subtype enums.
 * Provides common access to the enum's name and metadata,
 * plus generic utility methods.
 * <p>
 * Default {@link #getMetadata()} returns the enum's ordinal.
 * Override only when block metadata intentionally differs from ordinal
 * (e.g., {@code BlockBasic.EnumBlockBasic} uses metadata starting at 3,
 * {@code BlockCargoLoader.EnumLoaderType} uses non-contiguous values).
 */
public interface IBlockEnum extends IStringSerializable {

    /**
     * @return The metadata value for this enum constant.
     *         Default returns ordinal(); override only when metadata differs from ordinal.
     */
    default int getMetadata() {
        return ((Enum<?>) this).ordinal();
    }

    /**
     * @return The name used for translation keys and resource locations.
     *         Default implementation returns the enum constant name in lowercase.
     *         Override if the name differs from the lowercase enum constant name.
     */
    @Override
    default String getName() {
        return ((Enum<?>) this).name().toLowerCase();
    }

    /**
     * Generic helper to get all enum constants.
     *
     * @param clazz the enum class
     * @param <T>   the enum type
     * @return array of all enum constants
     */
    static <T extends Enum<T> & IBlockEnum> T[] all(Class<T> clazz) {
        return clazz.getEnumConstants();
    }

    /**
     * Generic helper to look up an enum constant by metadata.
     * Uses linear search - suitable for enums with few constants.
     * For enums with many constants or frequent lookups, override with a cached array.
     *
     * @param clazz the enum class
     * @param meta  the metadata value
     * @param <T>   the enum type
     * @return the enum constant with matching metadata, or the first one if not found
     */
    static <T extends Enum<T> & IBlockEnum> T byMetadata(Class<T> clazz, int meta) {
        for (T constant : clazz.getEnumConstants()) {
            if (constant.getMetadata() == meta) {
                return constant;
            }
        }
        return clazz.getEnumConstants()[0];
    }
}
