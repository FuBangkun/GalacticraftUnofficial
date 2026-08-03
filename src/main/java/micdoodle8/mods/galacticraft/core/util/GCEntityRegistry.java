package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.registries.GameData;

/**
 * Entity-registration helpers extracted from the monolithic
 * {@code GCCoreUtil}; see the decoupling plan.
 * <p>
 * Encapsulates the {@code nextID} counter (previously a public mutable field
 * on {@code GCCoreUtil}) as a private synchronized value.
 */
public class GCEntityRegistry {

    private static int nextID = 0;

    public static synchronized int nextInternalID() {
        return nextID++;
    }

    public static synchronized void resetNextID() {
        nextID = 0;
    }

    public static void registerGalacticraftCreature(Class<? extends Entity> clazz, String name, int back, int fore) {
        registerGalacticraftNonMobEntity(clazz, name, 80, 3, true);
        int nextEggID = getNextValidID();
        if (nextEggID < 65536) {
            ResourceLocation resourcelocation = new ResourceLocation(Reference.MOD_ID, name);
            EntityList.ENTITY_EGGS.put(resourcelocation, new EntityList.EntityEggInfo(resourcelocation, back, fore));
        }
    }

    public static int getNextValidID() {
        int eggID = 255;

        // Non-global entity IDs - for egg ID purposes - can be greater than 255
        // The spawn egg will have this metadata. Metadata up to 65535 is
        // acceptable (see potions).

        do {
            eggID++;
        } while (GameData.getEntityRegistry().getValue(eggID) != null);

        return eggID;
    }

    public static void registerGalacticraftNonMobEntity(Class<? extends Entity> var0, String var1, int trackingDistance, int updateFreq, boolean sendVel) {
        ResourceLocation registryName = new ResourceLocation(Reference.MOD_ID, var1);
        EntityRegistry.registerModEntity(registryName, var0, var1, nextInternalID(), Galacticraft.instance, trackingDistance, updateFreq, sendVel);
    }
}
