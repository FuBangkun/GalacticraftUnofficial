package micdoodle8.mods.galacticraft.api.celestial;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.api.celestial.traits.LandableTrait;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.relauncher.Side;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class UniversalRegistry {
    private static final CelestialNode UNIVERSE_ROOT = new CelestialNode(new ResourceLocation(Reference.MOD_ID, "universe"));
    private static final Map<ResourceLocation, CelestialNode> NODE_LOOKUP = new HashMap<>();

    static {
        NODE_LOOKUP.put(UNIVERSE_ROOT.getRegistryName(), UNIVERSE_ROOT);
    }

    private UniversalRegistry() {
    }

    public static CelestialNode getUniverseRoot() {
        return UNIVERSE_ROOT;
    }

    public static void register(CelestialNode node) {
        register(UNIVERSE_ROOT, node);
    }

    public static void register(CelestialNode parent, CelestialNode node) {
        if (NODE_LOOKUP.containsKey(node.getRegistryName())) {
            throw new IllegalArgumentException("CelestialNode already registered: " + node.getRegistryName());
        }
        ModContainer mc = Loader.instance().activeModContainer();
        if (mc != null) {
            node.setOwnerId(mc.getModId());
        }
        parent.addChild(node);
        NODE_LOOKUP.put(node.getRegistryName(), node);
        postRegisterEvent(node);
    }

    private static void postRegisterEvent(CelestialNode node) {
        try {
            Class<?> eventClass = Class.forName("micdoodle8.mods.galacticraft.api.event.celestial.RegisterEvent");
            Object event = eventClass.getConstructor(CelestialNode.class, ModContainer.class)
                    .newInstance(node, Loader.instance().activeModContainer());
            Class<?> forgeBus = Class.forName("net.minecraftforge.common.MinecraftForge");
            forgeBus.getField("EVENT_BUS").get(null).getClass()
                    .getMethod("post", Class.forName("net.minecraftforge.fml.common.eventhandler.Event"))
                    .invoke(forgeBus.getField("EVENT_BUS").get(null), event);
        } catch (Exception ignored) {
        }
    }

    public static CelestialNode getNode(ResourceLocation name) {
        return NODE_LOOKUP.get(name);
    }

    public static CelestialNode getNode(String domain, String path) {
        return NODE_LOOKUP.get(new ResourceLocation(domain, path));
    }

    public static List<CelestialNode> getAllReachableNodes() {
        return UNIVERSE_ROOT.streamAllDescendants()
                .filter(node -> node.hasTrait(LandableTrait.class))
                .collect(Collectors.toList());
    }

    public static List<CelestialNode> getNodesForTier(int tier) {
        return UNIVERSE_ROOT.streamAllDescendants()
                .filter(node -> {
                    LandableTrait trait = node.getTrait(LandableTrait.class);
                    return trait != null && trait.getTierRequired() > 0 && trait.getTierRequired() <= tier;
                })
                .collect(Collectors.toList());
    }

    public static CelestialNode getNodeFromDimensionID(int dimensionID) {
        return UNIVERSE_ROOT.streamAllDescendants()
                .filter(node -> {
                    LandableTrait trait = node.getTrait(LandableTrait.class);
                    return trait != null && (trait.getDimensionId() == dimensionID || trait.getDimensionIdStatic() == dimensionID);
                })
                .findFirst()
                .orElse(null);
    }

    public static List<CelestialNode> getChildrenOf(CelestialNode parent) {
        return parent.getChildren();
    }

    public static List<CelestialNode> getNodesFromMod(String modId) {
        return UNIVERSE_ROOT.streamAllDescendants()
                .filter(node -> modId.equals(node.getOwnerId()))
                .collect(Collectors.toList());
    }

    public static Stream<CelestialNode> streamAll() {
        return Stream.concat(Stream.of(UNIVERSE_ROOT), UNIVERSE_ROOT.streamAllDescendants());
    }

    public static NBTTagCompound serializeTree() {
        return UNIVERSE_ROOT.serializeNBT();
    }

    public static void deserializeTree(NBTTagCompound nbt) {
        CelestialNode root = CelestialNode.deserializeNBT(nbt);
        UNIVERSE_ROOT.getChildren().clear();
        NODE_LOOKUP.clear();
        NODE_LOOKUP.put(UNIVERSE_ROOT.getRegistryName(), UNIVERSE_ROOT);
        for (CelestialNode child : root.getChildren()) {
            UNIVERSE_ROOT.addChild(child);
            rebuildLookup(child);
        }
    }

    private static void rebuildLookup(CelestialNode node) {
        NODE_LOOKUP.put(node.getRegistryName(), node);
        for (CelestialNode child : node.getChildren()) {
            rebuildLookup(child);
        }
    }

    public static boolean isServer() {
        return FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER;
    }
}
