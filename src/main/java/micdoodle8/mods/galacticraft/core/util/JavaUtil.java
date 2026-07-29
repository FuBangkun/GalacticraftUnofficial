/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.util.List;

public class JavaUtil {
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    public static JavaUtil instance = new JavaUtil();

    private List<Class<?>> getContext(int limit) {
        return WALKER.walk(stream -> stream
                .<Class<?>>map(StackWalker.StackFrame::getDeclaringClass)
                .limit(limit)
                .toList());
    }

    public boolean isCalledBy(Class<?> clazz) {
        List<Class<?>> context = getContext(6);
        int imax = Math.min(context.size(), 6);
        for (int i = 2; i < imax; i++) {
            if (clazz == context.get(i)) {
                return true;
            }
        }
        return false;
    }

    public boolean isCalledBy(Class<?> clazz1, Class<?> clazz2) {
        List<Class<?>> context = getContext(7);
        int imax = Math.min(context.size(), 7);
        for (int i = 2; i < imax; i++) {
            Class<?> test = context.get(i);
            if (test == clazz1 || test == clazz2) {
                return true;
            }
        }
        return false;
    }

    public boolean isCalledBy(Class<?> clazz1, Class<?> clazz2, Class<?> clazz3) {
        List<Class<?>> context = getContext(6);
        int imax = Math.min(context.size(), 6);
        for (int i = 2; i < imax; i++) {
            Class<?> test = context.get(i);
            if (test == clazz1 || test == clazz2 || test == clazz3) {
                return true;
            }
        }
        return false;
    }

    public boolean isCalledBy(String name) {
        List<Class<?>> context = getContext(6);
        int imax = Math.min(context.size(), 6);
        for (int i = 2; i < imax; i++) {
            if (context.get(i).getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    public boolean isCalledBySpecific(Class<?> clazz) {
        List<Class<?>> context = getContext(5);
        if (context.size() < 5) {
            return false;
        }
        return (clazz == context.get(3) && !clazz.isAssignableFrom(context.get(4)));
    }

    public int isCalledBySecond(Class<?> clazz1, Class<?> clazz2, Class<?> clazz3) {
        List<Class<?>> context = getContext(4);
        if (context.size() < 4) {
            return 0;
        }
        Class<?> test = context.get(3);
        if (test == clazz1) {
            return 1;
        }
        if (test == clazz2) {
            return 2;
        }
        if (test == clazz3) {
            return 3;
        }
        return 0;
    }

    public boolean isCalledByThird(Class<?> clazz) {
        List<Class<?>> context = getContext(5);
        if (context.size() < 5) {
            return false;
        }
        return (context.get(4) == clazz);
    }
}