/*
 *     Highly configurable PaperDoll mod. Forked from Extra Player Renderer.
 *     Copyright (C) 2024-2026  LucunJi(Original author), HappyRespawnanchor, LightgraycaAT
 *
 *     Adapted from Ayame-Paperdoll-EMF-compat (CC0-1.0) by LightgraycaAT.
 *
 *     This file is part of Ayame PaperDoll.
 *
 *     Ayame PaperDoll is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU Lesser General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Ayame PaperDoll is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public License
 *     along with Ayame PaperDoll.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.ayamemc.ayamepaperdoll.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Optional zero-dependency compatibility with Entity Model Features (EMF):
 * EMF marks GUI/PiP rendering with {@code isInGui = true}, which causes resource packs such as
 * Fresh Animations: Player Extension to suppress walking/sprinting/sneaking animations on the paper doll.
 * Temporarily clearing {@code isInGui} while rendering the paper doll restores those animations.
 */
public final class EmfCompat {
    @FunctionalInterface
    private interface BoolSetter {
        void set(boolean value);
    }

    @FunctionalInterface
    private interface BoolGetter {
        boolean get();
    }

    private static final BoolSetter SET_IS_IN_GUI;
    private static final BoolGetter GET_IS_IN_GUI;

    static {
        MethodHandle setter = null;
        MethodHandle getter = null;
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();

        // EMF >= 3.0.3 (MC 1.21.6+): EMFState.isInGui static field
        try {
            Class<?> clazz = Class.forName("traben.entity_model_features.models.animation.state.EMFState", false, loader);
            setter = lookup.findStaticSetter(clazz, "isInGui", boolean.class);
            getter = lookup.findStaticGetter(clazz, "isInGui", boolean.class);
        } catch (Throwable ignored) {
            // Older EMF: EMFAnimationEntityContext methods or static field
            try {
                Class<?> clazz = Class.forName("traben.entity_model_features.models.animation.EMFAnimationEntityContext", false, loader);
                try {
                    setter = lookup.findStatic(clazz, "setIsInGui", MethodType.methodType(void.class, boolean.class));
                    getter = lookup.findStatic(clazz, "isInGui", MethodType.methodType(boolean.class));
                } catch (Throwable ignoredMethods) {
                    setter = lookup.findStaticSetter(clazz, "isInGui", boolean.class);
                    getter = lookup.findStaticGetter(clazz, "isInGui", boolean.class);
                }
            } catch (Throwable ignoredLegacy) {
            }
        }

        if (setter != null && getter != null) {
            final MethodHandle mhSet = setter;
            final MethodHandle mhGet = getter;
            SET_IS_IN_GUI = v -> {
                try {
                    mhSet.invokeExact(v);
                } catch (Throwable ignored) {
                }
            };
            GET_IS_IN_GUI = () -> {
                try {
                    return (boolean) mhGet.invokeExact();
                } catch (Throwable ignored) {
                    return false;
                }
            };
        } else {
            SET_IS_IN_GUI = v -> {
            };
            GET_IS_IN_GUI = () -> false;
        }
    }

    private EmfCompat() {
    }

    public static boolean isInGui() {
        return GET_IS_IN_GUI.get();
    }

    public static void setInGui(boolean value) {
        SET_IS_IN_GUI.set(value);
    }
}
