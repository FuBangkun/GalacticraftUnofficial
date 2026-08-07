package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.Reference;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.CloudRenderer;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.util.GCItemRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class PlanetsUtil {
    private PlanetsUtil() {
    }

    public static void registerBlock(Block block, Class<? extends ItemBlock> itemClass) {
        GCBlocks.register(Reference.MOD_ID, block, itemClass);
    }

    public static void registerItem(Item item) {
        var translationKey = item.getTranslationKey();
        var name = translationKey.startsWith("item.") ? translationKey.substring(5) : translationKey;

        GCItemRegistry.registerGalacticraftItem(name, item);
        Galacticraft.itemListTrue.add(item);
        item.setRegistryName(name);
        GalacticraftPlanets.getProxy().postRegisterItem(item);
    }

    /**
     * Handles {@link GCPlayerHandler.ThermalArmorEvent} for a single thermal-padding item.
     * <p>
     * If the armor slot is empty the result is {@code REMOVE}; if the stack
     * matches {@code thermalPadding} and its metadata equals the slot index the
     * result is {@code ADD}; otherwise nothing is changed.
     */
    public static void handleThermalArmorEvent(GCPlayerHandler.ThermalArmorEvent event, Item thermalPadding) {
        if (event.armorStack.isEmpty()) {
            event.setArmorAddResult(GCPlayerHandler.ThermalArmorEvent.ArmorAddResult.REMOVE);
        } else if (event.armorStack.getItem() == thermalPadding && event.armorStack.getItemDamage() == event.armorIndex) {
            event.setArmorAddResult(GCPlayerHandler.ThermalArmorEvent.ArmorAddResult.ADD);
        }
    }

    /**
     * Initializes the sky and cloud renderers for a celestial body if the
     * world's provider is an instance of {@code providerClass} and the renderers
     * have not already been set.
     * <p>
     * The {@code skyProviderFactory} is only invoked when the sky renderer is
     * actually needed, so the potentially costly construction happens lazily.
     */
    @SideOnly(Side.CLIENT)
    public static void setupSkyRenderers(WorldProvider provider, Class<? extends WorldProvider> providerClass,
                                         RendererFactory skyProviderFactory) {
        if (providerClass.isInstance(provider)) {
            if (provider.getSkyRenderer() == null) {
                provider.setSkyRenderer(skyProviderFactory.create(provider));
            }
            if (provider.getCloudRenderer() == null) {
                provider.setCloudRenderer(new CloudRenderer());
            }
        }
    }

    /**
     * Same as {@link #setupSkyRenderers} but also sets up a weather renderer.
     */
    @SideOnly(Side.CLIENT)
    public static void setupSkyAndWeatherRenderers(WorldProvider provider, Class<? extends WorldProvider> providerClass,
                                                   RendererFactory skyProviderFactory,
                                                   RendererFactory weatherRendererFactory) {
        setupSkyRenderers(provider, providerClass, skyProviderFactory);
        if (providerClass.isInstance(provider) && provider.getWeatherRenderer() == null) {
            provider.setWeatherRenderer(weatherRendererFactory.create(provider));
        }
    }

    @SideOnly(Side.CLIENT)
    @FunctionalInterface
    public interface RendererFactory {
        IRenderHandler create(WorldProvider provider);
    }
}