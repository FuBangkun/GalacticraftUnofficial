package micdoodle8.mods.galacticraft.api.celestial;

import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.api.celestial.traits.AtmosphereTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.BiomeSpawnTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import micdoodle8.mods.galacticraft.api.celestial.traits.OrbitableTrait;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.AtmosphereInfo;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CelestialNode implements Comparable<CelestialNode> {
    @Getter
    private final ResourceLocation registryName;
    @Getter
    private final List<CelestialNode> children = new ArrayList<>();
    private final TraitMap traits = new TraitMap();
    public LinkedList<Biome> biomesToGenerate;
    @Getter
    private String unlocalizedName;
    private ResourceLocation bodyIcon;
    @Setter
    @Getter
    private String ownerId;
    @Getter
    private String unlocalizedGalaxyName;
    @Getter
    private CelestialNode parent;

    public CelestialNode(ResourceLocation registryName) {
        this.registryName = registryName;
        this.unlocalizedName = "node." + registryName.getPath();
    }

    public static CelestialNode deserializeNBT(NBTTagCompound nbt) {
        ResourceLocation registryName = new ResourceLocation(nbt.getString("registryDomain"), nbt.getString("registryPath"));
        CelestialNode node = new CelestialNode(registryName);
        node.unlocalizedName = nbt.getString("unlocalizedName");
        if (nbt.hasKey("bodyIconDomain")) {
            node.bodyIcon = new ResourceLocation(nbt.getString("bodyIconDomain"), nbt.getString("bodyIconPath"));
        }
        node.ownerId = nbt.hasKey("ownerId") ? nbt.getString("ownerId") : null;
        node.unlocalizedGalaxyName = nbt.hasKey("unlocalizedGalaxyName") ? nbt.getString("unlocalizedGalaxyName") : null;
        node.traits.deserializeNBT(nbt.getCompoundTag("traits"));
        NBTTagList childrenList = nbt.getTagList("children", 10);
        for (int i = 0; i < childrenList.tagCount(); i++) {
            CelestialNode child = deserializeNBT(childrenList.getCompoundTagAt(i));
            node.addChild(child);
        }
        return node;
    }

    public ResourceLocation getBodyIcon() {
        ResourceLocation fromTrait = null;
        if (this.bodyIcon != null) {
            fromTrait = this.bodyIcon;
        }
        return fromTrait;
    }

    public CelestialNode setBodyIcon(ResourceLocation bodyIcon) {
        this.bodyIcon = bodyIcon;
        return this;
    }

    public CelestialNode setOwnerIdChain(String ownerId) {
        this.ownerId = ownerId;
        return this;
    }

    public CelestialNode setUnlocalizedGalaxyName(String unlocalizedGalaxyName) {
        this.unlocalizedGalaxyName = unlocalizedGalaxyName;
        return this;
    }

    public CelestialNode addChild(CelestialNode child) {
        child.parent = this;
        this.children.add(child);
        return this;
    }

    public <T extends ITrait> CelestialNode addTrait(T trait) {
        this.traits.addTrait(trait);
        return this;
    }

    public <T extends ITrait> T getTrait(Class<T> type) {
        return this.traits.getTrait(type);
    }

    public boolean hasTrait(Class<? extends ITrait> type) {
        return this.traits.hasTrait(type);
    }

    public Stream<CelestialNode> streamAllDescendants() {
        Stream<CelestialNode> direct = this.children.stream();
        Stream<CelestialNode> recursive = this.children.stream().flatMap(CelestialNode::streamAllDescendants);
        return Stream.concat(direct, recursive);
    }

    public List<CelestialNode> getAllDescendants() {
        List<CelestialNode> result = new ArrayList<>();
        collectDescendants(result);
        return result;
    }

    private void collectDescendants(List<CelestialNode> result) {
        for (CelestialNode child : this.children) {
            result.add(child);
            child.collectDescendants(result);
        }
    }

    public CelestialNode getRoot() {
        CelestialNode cur = this;
        while (cur.parent != null) {
            cur = cur.parent;
        }
        return cur;
    }

    public int getGeneration() {
        int gen = 0;
        CelestialNode cur = this.parent;
        while (cur != null) {
            gen++;
            cur = cur.parent;
        }
        return gen;
    }

    public CelestialNode getAncestorAtLevel(int level) {
        CelestialNode cur = this;
        int remaining = level;
        while (remaining > 0 && cur != null) {
            cur = cur.parent;
            remaining--;
        }
        return cur;
    }

    public boolean hasAncestor(CelestialNode ancestor) {
        if (ancestor == null) {
            return false;
        }
        CelestialNode cur = this.parent;
        while (cur != null) {
            if (cur.equals(ancestor)) {
                return true;
            }
            cur = cur.parent;
        }
        return false;
    }

    public boolean hasAncestorWithTrait(Class<? extends ITrait> traitType) {
        CelestialNode cur = this.parent;
        while (cur != null) {
            if (cur.hasTrait(traitType)) {
                return true;
            }
            cur = cur.parent;
        }
        return false;
    }

    public <T extends ITrait> T findFirstAncestorTrait(Class<T> traitType) {
        CelestialNode cur = this.parent;
        while (cur != null) {
            T t = cur.getTrait(traitType);
            if (t != null) {
                return t;
            }
            cur = cur.parent;
        }
        return null;
    }

    public <T extends ITrait> CelestialNode findFirstAncestorWithTrait(Class<T> traitType) {
        CelestialNode cur = this.parent;
        while (cur != null) {
            if (cur.hasTrait(traitType)) {
                return cur;
            }
            cur = cur.parent;
        }
        return null;
    }

    public <T extends ITrait> List<CelestialNode> findChildrenWithTrait(Class<T> traitType) {
        return this.children.stream()
                .filter(c -> c.hasTrait(traitType))
                .collect(Collectors.toList());
    }

    public List<CelestialNode> findChildrenMatching(Predicate<CelestialNode> predicate) {
        return this.children.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    public <T extends ITrait> List<CelestialNode> findDescendantsWithTrait(Class<T> traitType) {
        return streamAllDescendants()
                .filter(c -> c.hasTrait(traitType))
                .collect(Collectors.toList());
    }

    public List<CelestialNode> findDescendantsMatching(Predicate<CelestialNode> predicate) {
        return streamAllDescendants()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    public boolean hasOrbitableAncestor() {
        return hasAncestorWithTrait(OrbitableTrait.class);
    }

    public boolean hasLandableAncestor() {
        return hasAncestorWithTrait(LandableTrait.class);
    }

    public String getName() {
        return this.unlocalizedName;
    }

    public String getTranslationKey() {
        return this.unlocalizedName;
    }

    /**
     * Returns the localized name on the client, or the raw translation key on the
     * server. <p>
     * {@code I18n} is a client-only class and cannot be loaded on the server.
     * The server sends raw keys to the client; the client translates them when
     * displaying.
     */
    public String getTranslatedName() {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
            return I18n.format(getTranslationKey());
        }
        return getTranslationKey();
    }

    public float getRelativeSize() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        return o != null ? o.getRelativeSize() : 1.0F;
    }

    public ScalableDistance getRelativeDistanceFromCenter() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        return o != null
                ? new ScalableDistance(o.getRelativeDistanceUnscaled(), o.getRelativeDistanceScaled())
                : new ScalableDistance(1.0F);
    }

    public float getRelativeOrbitTime() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        return o != null ? o.getRelativeOrbitTime() : 1.0F;
    }

    public float getPhaseShift() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        return o != null ? o.getPhaseShift() : 0.0F;
    }

    public int getDimensionID() {
        LandableTrait land = this.getTrait(LandableTrait.class);
        if (land != null) {
            return land.getDimensionId();
        }
        return -1;
    }

    public boolean isReachable() {
        LandableTrait landable = this.getTrait(LandableTrait.class);
        return landable != null && landable.isReachable();
    }

    public int getTierRequirement() {
        LandableTrait land = this.getTrait(LandableTrait.class);
        return land != null ? land.getTierRequired() : 0;
    }

    public AtmosphereInfo getAtmosphere() {
        AtmosphereTrait at = this.getTrait(AtmosphereTrait.class);
        if (at == null) {
            return new AtmosphereInfo(false, false, false, 0.0F, 0.0F, 1.0F);
        }
        Boolean overrideBreathable = null;
        try {
            java.lang.reflect.Field f = AtmosphereTrait.class.getDeclaredField("breathable");
            f.setAccessible(true);
            overrideBreathable = (Boolean) f.get(at);
        } catch (Exception ignore) {
        }
        AtmosphereInfo info = new AtmosphereInfo(
                overrideBreathable != null && overrideBreathable,
                at.hasPrecipitation(),
                at.isCorrosive(),
                at.getThermalLevel(),
                at.getWindLevel(),
                at.getDensity()
        );
        List<EnumAtmosphericGas> comp = at.getComposition();
        if (comp != null) {
            info.composition.addAll(comp);
        }
        return info;
    }

    public LinkedList<Biome> getBiomesToGenerate() {
        if (this.biomesToGenerate != null) {
            return this.biomesToGenerate;
        }
        BiomeSpawnTrait b = this.getTrait(BiomeSpawnTrait.class);
        if (b != null && b.getBiomesToGenerate() != null) {
            return b.getBiomesToGenerate();
        }
        return new LinkedList<>();
    }

    public LinkedList<Biome.SpawnListEntry> getMobInfo() {
        BiomeSpawnTrait b = this.getTrait(BiomeSpawnTrait.class);
        if (b != null && b.getMobInfo() != null) {
            return b.getMobInfo();
        }
        return new LinkedList<>();
    }

    public float getRingColorR() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        return o != null ? o.getRingColorR() : 1.0F;
    }

    public float getRingColorG() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        return o != null ? o.getRingColorG() : 1.0F;
    }

    public float getRingColorB() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        return o != null ? o.getRingColorB() : 1.0F;
    }

    public List<String> getChecklistKeys() {
        LandableTrait l = this.getTrait(LandableTrait.class);
        if (l != null && l.getChecklistKeys() != null) {
            return l.getChecklistKeys();
        }
        return new ArrayList<>();
    }

    public void initialiseMobSpawns() {
        BiomeSpawnTrait biomeTrait = this.getTrait(BiomeSpawnTrait.class);
        if (biomeTrait != null && biomeTrait.getBiomes() != null && biomeTrait.getMobInfo() != null) {
            for (Biome biome : biomeTrait.getBiomes()) {
                if (biome instanceof micdoodle8.mods.galacticraft.api.world.IMobSpawnBiome) {
                    ((micdoodle8.mods.galacticraft.api.world.IMobSpawnBiome) biome).initialiseMobLists(biomeTrait.getMobInfo());
                }
            }
        }
    }

    public void setBiomeInfo(Biome biome) {
        BiomeSpawnTrait biomeTrait = this.getTrait(BiomeSpawnTrait.class);
        if (biomeTrait == null) {
            biomeTrait = new BiomeSpawnTrait();
            this.addTrait(biomeTrait);
        }
        biomeTrait.setSingleBiome(true);
        biomeTrait.setBiomeInfo(biome);
        this.biomesToGenerate = biomeTrait.getBiomesToGenerate() != null ? new LinkedList<>(biomeTrait.getBiomesToGenerate()) : null;
    }

    public Class<? extends net.minecraft.world.WorldProvider> getWorldProvider() {
        LandableTrait l = this.getTrait(LandableTrait.class);
        return l != null ? l.getProviderClass() : null;
    }

    public String getDimensionSuffix() {
        LandableTrait l = this.getTrait(LandableTrait.class);
        return l != null ? l.getDimensionSuffix() : null;
    }

    public boolean shouldAutoRegister() {
        LandableTrait l = this.getTrait(LandableTrait.class);
        return l != null && l.shouldAutoRegisterDimension();
    }

    public boolean getForceStaticLoad() {
        LandableTrait l = this.getTrait(LandableTrait.class);
        return l == null || l.shouldForceStaticLoad();
    }

    public List<Biome> getBiomes() {
        BiomeSpawnTrait b = this.getTrait(BiomeSpawnTrait.class);
        return b != null ? b.getBiomes() : new ArrayList<>();
    }

    public String getTranslatedParentGalaxyName() {
        if (this.unlocalizedGalaxyName != null) {
            return I18n.format("node." + this.unlocalizedGalaxyName);
        }
        return "";
    }

    public Vector3 getMapPosition() {
        OrbitableTrait o = this.getTrait(OrbitableTrait.class);
        if (o != null && o.getMapPosition() != null) {
            return o.getMapPosition();
        }
        return new Vector3(0, 0, 0);
    }

    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("registryDomain", this.registryName.getNamespace());
        nbt.setString("registryPath", this.registryName.getPath());
        nbt.setString("unlocalizedName", this.unlocalizedName);
        if (this.bodyIcon != null) {
            nbt.setString("bodyIconDomain", this.bodyIcon.getNamespace());
            nbt.setString("bodyIconPath", this.bodyIcon.getPath());
        }
        if (this.ownerId != null) {
            nbt.setString("ownerId", this.ownerId);
        }
        if (this.unlocalizedGalaxyName != null) {
            nbt.setString("unlocalizedGalaxyName", this.unlocalizedGalaxyName);
        }
        nbt.setTag("traits", this.traits.serializeNBT());
        NBTTagList childrenList = new NBTTagList();
        for (CelestialNode child : this.children) {
            childrenList.appendTag(child.serializeNBT());
        }
        nbt.setTag("children", childrenList);
        return nbt;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof CelestialNode) {
            return this.registryName.equals(((CelestialNode) obj).registryName);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.registryName.hashCode();
    }

    @Override
    public int compareTo(CelestialNode other) {
        ScalableDistance thisDistance = this.getRelativeDistanceFromCenter();
        ScalableDistance otherDistance = other.getRelativeDistanceFromCenter();
        return Float.compare(thisDistance.unScaledDistance, otherDistance.unScaledDistance);
    }

    @Override
    public String toString() {
        return "CelestialNode{" + this.registryName + "}";
    }

    public record ScalableDistance(float unScaledDistance, float scaledDistance) {

        public ScalableDistance(float distance) {
            this(distance, distance);
        }
    }
}
