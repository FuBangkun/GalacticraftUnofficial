/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util.list;

import jakarta.annotation.Nonnull;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ImmutableCelestialList<E extends CelestialNode> extends Immutable<E> {
    @Serial
    private static final long serialVersionUID = -186156409078238142L;

    public ImmutableCelestialList() {
        super();
    }

    public ImmutableCelestialList(Collection<E> collection) {
        super(collection);
    }

    @SafeVarargs
    public static <T extends CelestialNode> ImmutableCelestialList<T> from(CelestialList<T>... lists) {
        List<T> temp = new ArrayList<>();
        for (List<T> l : lists) {
            temp.addAll(l);
        }
        return new ImmutableCelestialList<>(temp);
    }

    public static <E extends CelestialNode> ImmutableCelestialList<E> of(Collection<E> collection) {
        return new ImmutableCelestialList<>(collection);
    }

    static <E extends CelestialNode> ImmutableCelestialList<E> unmodifiable(CelestialList<E> celestialList) {
        return new ImmutableCelestialList<>(celestialList);
    }

    @Nonnull
    @Override
    public Immutable.Iterator<E> iterator() {
        return listIterator();
    }

    @Nonnull
    @Override
    public Immutable.Iterator<E> listIterator() {
        return listIterator(0);
    }

    @Nonnull
    @Override
    public Immutable.Iterator<E> listIterator(int index) {
        return new Immutable.Iterator<>(size(), index) {

            @Override
            protected E get(int index) {
                return ImmutableCelestialList.this.get(index);
            }
        };
    }
}
