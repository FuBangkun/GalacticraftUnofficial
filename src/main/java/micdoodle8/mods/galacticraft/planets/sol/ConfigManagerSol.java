package micdoodle8.mods.galacticraft.planets.sol;

import micdoodle8.mods.galacticraft.Reference;
import net.minecraftforge.common.config.Config;

@Config(modid = Reference.MOD_ID, name = "galacticraft/sol")
public class ConfigManagerSol {
    @Config.Name("dimensions")
    public static Dimensions dimensions = new Dimensions();

    public static class Dimensions {
        @Config.Comment("Dimension ID for Sol (The Sun)")
        @Config.LangKey("gc.configgui.id_dimension_sol")
        @Config.RequiresMcRestart
        public int idDimensionSol = -60000;

        @Config.Comment("Rocket Tier required to land on Sol")
        @Config.LangKey("gc.configgui.tier_sol")
        public int tierRequiredSol = 3;
    }
}