/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.celestial;

import micdoodle8.mods.galacticraft.api.celestial.traits.*;
import micdoodle8.mods.galacticraft.api.event.celestial.RegisterEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class GalaxyRegistry {
    public static void refreshGalaxies() {
    }

    public static List<CelestialNode> getSolarSystems() {
        return UniversalRegistry.streamAll()
                .filter(n -> n.getUnlocalizedGalaxyName() != null)
                .collect(Collectors.toList());
    }

    public static List<CelestialNode> getStars() {
        return UniversalRegistry.streamAll()
                .filter(n -> n.hasTrait(SelfLuminousTrait.class) || n.hasTrait(EnergyEmitterTrait.class))
                .collect(Collectors.toList());
    }

    public static List<CelestialNode> getPlanets() {
        return UniversalRegistry.streamAll()
                .filter(n -> n.hasTrait(OrbitableTrait.class)
                        && !n.hasTrait(SelfLuminousTrait.class)
                        && !n.hasTrait(EnergyEmitterTrait.class)
                        && !isSpaceStation(n)
                        && n.getParent() != null
                        && n.getParent().getUnlocalizedGalaxyName() != null)
                .sorted(Comparator.comparingDouble(GalaxyRegistry::distanceUnscaled))
                .collect(Collectors.toList());
    }

    public static List<CelestialNode> getMoons() {
        return UniversalRegistry.streamAll()
                .filter(n -> n.hasTrait(LandableTrait.class)
                        && !n.hasTrait(SelfLuminousTrait.class)
                        && n.getParent() != null
                        && n.getParent().isReachable()
                        && !n.getParent().hasTrait(SelfLuminousTrait.class)
                        && !n.getParent().hasTrait(EnergyEmitterTrait.class)
                        && !isSpaceStation(n))
                .sorted(Comparator.comparingDouble(GalaxyRegistry::distanceUnscaled))
                .collect(Collectors.toList());
    }

    public static boolean isSpaceStation(CelestialNode n) {
        if (n == null) {
            return false;
        }
        if (n.getUnlocalizedGalaxyName() != null) {
            return false;
        }
        if (n.hasTrait(SpaceStationTrait.class)) {
            return true;
        }
        if (!n.hasTrait(OrbitableTrait.class)) {
            return false;
        }
        if (n.hasTrait(SelfLuminousTrait.class) || n.hasTrait(EnergyEmitterTrait.class)) {
            return false;
        }
        if (n.hasTrait(LandableTrait.class)
                && n.getParent() != null
                && n.getParent().getUnlocalizedGalaxyName() != null) {
            return false;
        }
        if (n.hasTrait(LandableTrait.class)
                && n.getParent() != null
                && n.getParent().isReachable()
                && n.getParent().getParent() != null
                && n.getParent().getParent().getUnlocalizedGalaxyName() != null) {
            return false;
        }
        if (n.getParent() != null && n.getParent().getUnlocalizedGalaxyName() != null) {
            return false;
        }
        return n.getParent() != null;
    }

    public static List<CelestialNode> getSpaceStations() {
        return UniversalRegistry.streamAll()
                .filter(GalaxyRegistry::isSpaceStation)
                .collect(Collectors.toList());
    }

    public static List<CelestialNode> getReachable() {
        return new ArrayList<>(UniversalRegistry.getAllReachableNodes());
    }

    public static CelestialNode getMainStar(CelestialNode solarSystem) {
        if (solarSystem == null) {
            return null;
        }
        if (solarSystem.hasTrait(SelfLuminousTrait.class) || solarSystem.hasTrait(EnergyEmitterTrait.class)) {
            return solarSystem;
        }
        for (CelestialNode child : solarSystem.getChildren()) {
            if (child.hasTrait(SelfLuminousTrait.class)) {
                return child;
            }
        }
        for (CelestialNode child : solarSystem.getChildren()) {
            if (child.hasTrait(EnergyEmitterTrait.class)) {
                return child;
            }
        }
        for (CelestialNode child : solarSystem.getChildren()) {
            String n = child.getName();
            if (n != null && (n.contains("sol") || n.contains("star") || n.contains("sun"))) {
                return child;
            }
        }
        return null;
    }

    public static List<CelestialNode> getPlanetsForSolarSystem(CelestialNode solarSystem) {
        if (solarSystem == null) {
            return new ArrayList<>();
        }
        List<CelestialNode> result = new ArrayList<>();
        for (CelestialNode planet : getPlanets()) {
            if (solarSystem.equals(planet.getParent())) {
                result.add(planet);
            }
        }
        return result;
    }

    public static List<CelestialNode> getMoonsForPlanet(CelestialNode planet) {
        if (planet == null) {
            return new ArrayList<>();
        }
        List<CelestialNode> result = new ArrayList<>();
        for (CelestialNode moon : getMoons()) {
            if (planet.equals(moon.getParent())) {
                result.add(moon);
            }
        }
        return result;
    }

    public static List<CelestialNode> getSpaceStationsForPlanet(CelestialNode planet) {
        if (planet == null) {
            return new ArrayList<>();
        }
        int homeDim = getDimensionId(planet);
        List<CelestialNode> result = new ArrayList<>();
        for (CelestialNode sat : getSpaceStations()) {
            CelestialNode parent = sat.getParent();
            if (parent == null) {
                continue;
            }
            if (planet.equals(parent)) {
                result.add(sat);
                continue;
            }
            if (getDimensionId(parent) == homeDim) {
                result.add(sat);
            }
        }
        return result;
    }

    public static CelestialNode getParentSolarSystem(CelestialNode body) {
        if (body == null) {
            return null;
        }
        if (body.getUnlocalizedGalaxyName() != null) {
            return body;
        }
        CelestialNode cur = body.getParent();
        while (cur != null) {
            if (cur.getUnlocalizedGalaxyName() != null) {
                return cur;
            }
            cur = cur.getParent();
        }
        return null;
    }

    public static CelestialNode getParentPlanet(CelestialNode child) {
        if (child == null) {
            return null;
        }
        CelestialNode p = child.getParent();
        if (p != null && p.isReachable() && p.getParent() != null && p.getParent().getUnlocalizedGalaxyName() != null) {
            return p;
        }
        return null;
    }

    public static int getDimensionId(CelestialNode node) {
        if (node == null) {
            return 0;
        }
        LandableTrait land = node.getTrait(LandableTrait.class);
        return land != null ? land.getDimensionId() : 0;
    }

    public static int getTierRequirement(CelestialNode node) {
        if (node == null) {
            return -1;
        }
        LandableTrait land = node.getTrait(LandableTrait.class);
        return land != null ? land.getTierRequired() : -1;
    }

    public static boolean isReachable(CelestialNode node) {
        if (node == null) {
            return false;
        }
        LandableTrait land = node.getTrait(LandableTrait.class);
        return land != null && land.isReachable();
    }

    public static CelestialNode getNodeFromDimensionId(int dimId) {
        return UniversalRegistry.getNodeFromDimensionID(dimId);
    }

    public static CelestialNode getNodeFromTranslationKey(String key) {
        if (key == null) {
            return null;
        }
        for (CelestialNode n : UniversalRegistry.streamAll().toList()) {
            if (key.equals(n.getTranslationKey())) {
                return n;
            }
        }
        return null;
    }

    private static double distanceUnscaled(CelestialNode n) {
        OrbitableTrait o = n.getTrait(OrbitableTrait.class);
        return o != null ? o.getRelativeDistanceUnscaled() : 0d;
    }

    public static CelestialNode getCelestialObjectFromTranslationKey(String translationkey) {
        return getNodeFromTranslationKey(translationkey);
    }

    public static CelestialNode getCelestialBodyFromDimensionID(int dimensionID) {
        return getNodeFromDimensionId(dimensionID);
    }

    public static CelestialNode getRegisteredBody(int dimID) {
        return UniversalRegistry.streamAll()
                .filter(n -> n.getDimensionID() == dimID)
                .findFirst()
                .orElse(null);
    }

    public static CelestialNode getRegisteredGalaxyObject(String name) {
        if (name == null) {
            return null;
        }
        for (CelestialNode n : UniversalRegistry.streamAll().toList()) {
            if (name.equals(n.getName()) || name.equals(n.getTranslationKey())) {
                return n;
            }
        }
        return null;
    }

    public static void register(Object object) {
        if (object instanceof CelestialNode) {
            RegisterEvent registerEvent = new RegisterEvent((CelestialNode) object, Loader.instance().activeModContainer());
            MinecraftForge.EVENT_BUS.post(registerEvent);
        }
    }

    public static String[] getAllTransltionKeys() {
        List<CelestialNode> all = UniversalRegistry.streamAll().toList();
        String[] arr = new String[all.size()];
        for (int i = 0; i < all.size(); i++) {
            arr[i] = all.get(i).getTranslationKey();
        }
        return arr;
    }
}
