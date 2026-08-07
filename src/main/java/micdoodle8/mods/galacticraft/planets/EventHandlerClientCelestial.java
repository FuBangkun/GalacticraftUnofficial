package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.planets.PlanetsUtil.RendererFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Generic client-side event handler for a celestial body. Sets up the sky,
 * cloud and (optionally) weather renderers during {@link TickEvent.ClientTickEvent}.
 * <p>
 * Mars, Moon and Sol use this directly; Venus extends it to add lightning rendering.
 */
@SideOnly(Side.CLIENT)
public class EventHandlerClientCelestial {

    private final Class<? extends WorldProvider> providerClass;
    private final RendererFactory skyFactory;
    private final RendererFactory weatherFactory;

    public EventHandlerClientCelestial(Class<? extends WorldProvider> providerClass,
                                       RendererFactory skyFactory,
                                       RendererFactory weatherFactory) {
        this.providerClass = providerClass;
        this.skyFactory = skyFactory;
        this.weatherFactory = weatherFactory;
    }

    public EventHandlerClientCelestial(Class<? extends WorldProvider> providerClass,
                                       RendererFactory skyFactory) {
        this(providerClass, skyFactory, null);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        final WorldClient world = Minecraft.getMinecraft().world;
        if (world == null) {
            return;
        }

        if (weatherFactory != null) {
            PlanetsUtil.setupSkyAndWeatherRenderers(world.provider, providerClass, skyFactory, weatherFactory);
        } else {
            PlanetsUtil.setupSkyRenderers(world.provider, providerClass, skyFactory);
        }
    }
}
