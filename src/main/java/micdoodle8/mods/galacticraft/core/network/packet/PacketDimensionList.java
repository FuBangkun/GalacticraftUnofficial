package micdoodle8.mods.galacticraft.core.network.packet;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.celestial.CelestialNode;
import micdoodle8.mods.galacticraft.api.celestial.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.Galacticraft;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiCelestialSelection;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.network.PacketCodec;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.DimensionLookup;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Server → Client: update dimension list for celestial selection GUI.
 */
public class PacketDimensionList extends PacketBase implements IPacket.Clientbound {
    private static final PacketCodec<String> C_STR = PacketCodec.STRING;
    private static final PacketCodec<Boolean> C_BOOL = PacketCodec.BOOLEAN;
    // Prevent spam in debug log
    private static String spamCheckString;
    private String playerName;
    private String dimensionList;
    private boolean canCreateStations;

    public PacketDimensionList() {
        super();
    }

    public PacketDimensionList(World world, String playerName, String dimensionList, boolean canCreateStations) {
        super(world);
        this.playerName = playerName;
        this.dimensionList = dimensionList;
        this.canCreateStations = canCreateStations;
    }

    private static String spamCheck() {
        return spamCheckString != null ? spamCheckString : "";
    }

    public String playerName() {
        return playerName;
    }

    public String dimensionList() {
        return dimensionList;
    }

    public boolean canCreateStations() {
        return canCreateStations;
    }

    @Override
    public void encodeInto(ByteBuf buffer) {
        super.encodeInto(buffer);
        C_STR.encode(buffer, playerName);
        C_STR.encode(buffer, dimensionList);
        C_BOOL.encode(buffer, canCreateStations);
    }

    @Override
    public void decodeInto(ByteBuf buffer) {
        super.decodeInto(buffer);
        this.playerName = C_STR.decode(buffer);
        this.dimensionList = C_STR.decode(buffer);
        this.canCreateStations = C_BOOL.decode(buffer);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player) {
        if (!playerName.equals(PlayerUtil.getName(player))) {
            return;
        }

        if (ConfigManagerCore.general.enableDebug) {
            if (!dimensionList.equals(spamCheck())) {
                Galacticraft.LOGGER.info("DEBUG info: {}", dimensionList);
                spamCheckString = dimensionList;
            }
        }

        final String[] destinations = dimensionList.split("\\?");
        List<CelestialNode> possibleCelestialBodies = Lists.newArrayList();
        Map<Integer, Map<String, GuiCelestialSelection.StationDataGUI>> spaceStationData = Maps.newHashMap();

        for (String str : destinations) {
            CelestialNode celestialBody = DimensionLookup.getReachableCelestialBodiesForName(str);

            if (celestialBody == null && str.contains("$")) {
                String[] values = str.split("\\$");
                int homePlanetID = Integer.parseInt(values[4]);

                for (CelestialNode spaceStation : GalaxyRegistry.getSpaceStations()) {
                    CelestialNode parent = spaceStation.getParent();
                    if (parent != null && parent.getDimensionID() == homePlanetID) {
                        celestialBody = spaceStation;
                        break;
                    }
                }

                if (!spaceStationData.containsKey(homePlanetID)) {
                    spaceStationData.put(homePlanetID, new HashMap<>());
                }

                spaceStationData.get(homePlanetID).put(values[1],
                        new GuiCelestialSelection.StationDataGUI(values[2], Integer.parseInt(values[3])));
            }

            if (celestialBody != null) {
                possibleCelestialBodies.add(celestialBody);
            }
        }

        if (FMLClientHandler.instance().getClient().world != null) {
            if (!(FMLClientHandler.instance().getClient().currentScreen instanceof GuiCelestialSelection)) {
                GuiCelestialSelection gui = new GuiCelestialSelection(false, possibleCelestialBodies, canCreateStations);
                gui.spaceStationMap = spaceStationData;
                FMLClientHandler.instance().getClient().displayGuiScreen(gui);
            } else {
                ((GuiCelestialSelection) FMLClientHandler.instance().getClient().currentScreen).possibleBodies = possibleCelestialBodies;
                ((GuiCelestialSelection) FMLClientHandler.instance().getClient().currentScreen).spaceStationMap = spaceStationData;
            }
        }
    }
}
