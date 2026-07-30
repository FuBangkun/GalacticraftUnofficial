/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.tile.IMachineSides.Face;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.util.IStringSerializable;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Used to create the blockState property corresponding to the machine sides,
 * and to correspondingly constrain the allowable faces.
 * <p>
 * It's not compulsory to use this, a block could create its blockState model
 * from the machine sides in some different way.
 */
public class IMachineSidesProperties {
    public static final IMachineSidesProperties NOT_CONFIGURABLE = new IMachineSidesProperties(MachineSidesModel.noneConfigurable(), Face.HORIZONTALS);
    public static final IMachineSidesProperties ONEFACE_HORIZ = new IMachineSidesProperties(MachineSidesModel.oneFacedHoriz(), Face.HORIZONTALS);
    public static final IMachineSidesProperties ONEFACE = new IMachineSidesProperties(MachineSidesModel.oneFacedAll(), Face.ALL_AVAILABLE);
    public static final IMachineSidesProperties TWOFACES_HORIZ = new IMachineSidesProperties(MachineSidesModel.twoFacedHoriz(), Face.HORIZONTALS);
    public static final IMachineSidesProperties TWOFACES_ALL = new IMachineSidesProperties(MachineSidesModel.twoFacedAll(), Face.ALL_AVAILABLE);

    private final Predicate<MachineSidesModel> filter;
    private final Face[] toFaces;
    public final PropertyEnum<MachineSidesModel> asProperty;

    public IMachineSidesProperties(Predicate<MachineSidesModel> theFilter, Face[] faces) {
        // Guava Predicate to standard java.util.function.Predicate bridge
        this.asProperty = PropertyEnum.create("msm", MachineSidesModel.class, theFilter::test);
        this.filter = theFilter;
        this.toFaces = faces;
    }

    /**
     * O(1) Lookup for face combination models
     */
    public static MachineSidesModel getModelForTwoFaces(Face faceA, Face faceB) {
        String key = faceA.getName() + faceB.getName();
        return MachineSidesModel.NAME_LOOKUP.getOrDefault(key, MachineSidesModel.RIGHT1);
    }

    /**
     * The return results will all be allowed by the oneFacedAll predicate
     */
    public static MachineSidesModel getModelForOneFace(Face allowedSide) {
        return switch (allowedSide) {
            case RIGHT -> MachineSidesModel.RIGHT1;
            case REAR -> MachineSidesModel.REAR1;
            case TOP -> MachineSidesModel.TOP1;
            case BOTTOM -> MachineSidesModel.BOTTOM1;
            default -> MachineSidesModel.LEFT1;
        };
    }

    /**
     * Default blockState model to use if the tile can't be read
     */
    public MachineSidesModel getDefault() {
        return MachineSidesModel.LEFT1;
    }

    /**
     * Allowable faces for the configurable sides, consistent with the
     * blockState variants
     */
    public Face[] allowableFaces() {
        return this.toFaces;
    }

    public boolean isValidFor(MachineSidesModel machineSidesModel) {
        return filter.test(machineSidesModel);
    }

    /**
     * The strings match the blockState model implementation for rendering
     */
    public enum MachineSidesModel implements IStringSerializable {

        // Don't change the order, the ordinal is important for the predicate definitions
        LEFT1("lr"),
        LEFT2("lb"),
        LEFT3("lu"),
        LEFT4("ld"),
        RIGHT1("rl"),
        RIGHT2("rb"),
        RIGHT3("ru"),
        RIGHT4("rd"),
        REAR1("bl"),
        REAR2("br"),
        REAR3("bu"),
        REAR4("bd"),
        TOP1("ul"),
        TOP2("ur"),
        TOP3("ub"),
        TOP4("ud"),
        BOTTOM1("dl"),
        BOTTOM2("dr"),
        BOTTOM3("db"),
        BOTTOM4("du");

        public static final MachineSidesModel[] VALUES = values();

        // Cached HashMap for fast string-to-enum mapping
        private static final Map<String, MachineSidesModel> NAME_LOOKUP = Arrays.stream(VALUES).collect(Collectors.toUnmodifiableMap(MachineSidesModel::getName, Function.identity()));

        private final String name;

        MachineSidesModel(String newname) {
            this.name = newname;
        }

        private static Predicate<MachineSidesModel> oneFacedAll() {
            return msm -> (msm.ordinal() % 4) == 0;
        }

        private static Predicate<MachineSidesModel> twoFacedAll() {
            return msm -> true; // Standard Java Predicate replacement for Predicates.alwaysTrue()
        }

        private static Predicate<MachineSidesModel> oneFacedHoriz() {
            return msm -> msm.ordinal() < 12 && (msm.ordinal() % 4) == 0;
        }

        private static Predicate<MachineSidesModel> twoFacedHoriz() {
            return msm -> msm.ordinal() < 12 && (msm.ordinal() % 4) < 2;
        }

        private static Predicate<MachineSidesModel> noneConfigurable() {
            return msm -> msm == LEFT1;
        }

        @Override
        public String getName() {
            return this.name;
        }

        public MachineSidesModel validFor(IMachineSidesProperties configurationType) {
            return configurationType.isValidFor(this) ? this : configurationType.getDefault();
        }
    }
}